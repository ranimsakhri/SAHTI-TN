package tn.sahti.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.sahti.backend.dto.CreateMealLogRequest;
import tn.sahti.backend.dto.MealLogDto;
import tn.sahti.backend.entity.Food;
import tn.sahti.backend.entity.MealLog;
import tn.sahti.backend.entity.MealLogItem;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.repository.AiAnalysisRepository;
import tn.sahti.backend.repository.FoodRepository;
import tn.sahti.backend.repository.MealLogRepository;
import tn.sahti.backend.repository.UserRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Journal alimentaire : un repas = un plat composé d'ingrédients.
 * Les calories du repas sont la somme des calories de chaque ingrédient (calculées côté serveur).
 */
@Service
@RequiredArgsConstructor
public class MealLogService {

    private final UserRepository userRepository;
    private final FoodRepository foodRepository;
    private final MealLogRepository mealLogRepository;
    private final PremiumService premiumService;
    private final AiAnalysisRepository aiAnalysisRepository;

    @Transactional(readOnly = true)
    public List<MealLogDto> list(Authentication authentication, LocalDate date) {
        User user = currentUser(authentication);
        return mealLogRepository.findAllByUserIdAndDateOrderByIdAsc(user.getId(), date)
                .stream().map(MealLogDto::from).toList();
    }

    @Transactional
    public MealLogDto create(Authentication authentication, CreateMealLogRequest request) {
        User user = currentUser(authentication);

        // Règle : on n'enregistre que pour aujourd'hui
        JournalRules.exigerAujourdhui(request.date());

        boolean viaIa = "IA".equalsIgnoreCase(request.source());
        if (viaIa) {
            premiumService.exigerPremium(user);
        }

        if (viaIa && request.analysisId() != null) {
            // BF12 : l'utilisateur a validé (éventuellement après correction) l'estimation de l'IA
            aiAnalysisRepository.findById(request.analysisId())
                    .filter(a -> a.getUser().getId().equals(user.getId()))
                    .ifPresent(a -> a.setValidated(true));
        }

        List<Long> ids = request.items().stream().map(CreateMealLogRequest.Item::foodId).distinct().toList();
        Map<Long, Food> foods = foodRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Food::getId, Function.identity()));
        if (foods.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Un des aliments est introuvable");
        }

        MealLog meal = MealLog.builder()
                .user(user)
                .name(request.name().trim())
                .type(request.type())
                .date(request.date())
                .source(viaIa ? "IA" : "MANUAL")
                .aiAnalysisId(viaIa ? request.analysisId() : null)
                .build();

        for (CreateMealLogRequest.Item item : request.items()) {
            Food food = foods.get(item.foodId());
            BigDecimal calories = food.getCaloriesPer100g()
                    .multiply(item.quantityGrams())
                    .divide(BigDecimal.valueOf(100), 1, RoundingMode.HALF_UP);
            meal.getItems().add(MealLogItem.builder()
                    .meal(meal)
                    .food(food)
                    .quantityGrams(item.quantityGrams())
                    .calories(calories)
                    .build());
        }
        return MealLogDto.from(mealLogRepository.save(meal));
    }

    @Transactional
    public MealLogDto update(Authentication authentication, Long id, CreateMealLogRequest request) {
        User user = currentUser(authentication);

        // Récupérer le repas appartenant à l'utilisateur connecté
        MealLog meal = mealLogRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Repas introuvable"
                ));

        // On autorise la modification uniquement aujourd'hui
        JournalRules.exigerAujourdhui(meal.getDate());

        // La date ne doit pas être modifiée
        if (!meal.getDate().equals(request.date())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La date du repas ne peut pas être modifiée"
            );
        }

        // Vérifier que tous les aliments existent
        List<Long> ids = request.items().stream()
                .map(CreateMealLogRequest.Item::foodId)
                .distinct()
                .toList();

        Map<Long, Food> foods = foodRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Food::getId, Function.identity()));

        if (foods.size() != ids.size()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Un des aliments est introuvable"
            );
        }

        // Modifier les informations du repas
        meal.setName(request.name().trim());
        meal.setType(request.type());

        // Remplacer les anciens ingrédients par les nouveaux
        meal.getItems().clear();

        for (CreateMealLogRequest.Item item : request.items()) {
            Food food = foods.get(item.foodId());

            BigDecimal calories = food.getCaloriesPer100g()
                    .multiply(item.quantityGrams())
                    .divide(BigDecimal.valueOf(100), 1, RoundingMode.HALF_UP);

            meal.getItems().add(MealLogItem.builder()
                    .meal(meal)
                    .food(food)
                    .quantityGrams(item.quantityGrams())
                    .calories(calories)
                    .build());
        }

        return MealLogDto.from(mealLogRepository.save(meal));
    }


    @Transactional
    public void delete(Authentication authentication, Long id) {
        User user = currentUser(authentication);
        MealLog meal = mealLogRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Repas introuvable"));
        JournalRules.exigerAujourdhui(meal.getDate());
        mealLogRepository.delete(meal);
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable"));
    }
}
