package tn.sahti.backend.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tn.sahti.backend.entity.Role;
import tn.sahti.backend.entity.Food;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.entity.UserStatus;
import tn.sahti.backend.repository.FoodRepository;
import tn.sahti.backend.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@Order(1)
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FoodRepository foodRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${sahti.admin.email}")
    private String adminEmail;

    @Value("${sahti.admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail(adminEmail)) {
            userRepository.save(User.builder()
                    .nom("Admin")
                    .prenom("SA7TI")
                    .email(adminEmail)
                    .passwordHash(passwordEncoder.encode(adminPassword))
                    .role(Role.ADMIN)
                    .status(UserStatus.ACTIF)
                    .build());
        }
        seedFoods();
    }

    private void seedFoods() {
        List<FoodSeed> foods = List.of(
                new FoodSeed("Couscous aux légumes", "Plat", 145, 5.0, 25.0, 2.5),
                new FoodSeed("Lablabi", "Plat", 125, 6.5, 18.0, 3.0),
                new FoodSeed("Ojja aux œufs", "Plat", 118, 7.0, 8.0, 6.0),
                new FoodSeed("Brik au thon", "Entrée", 225, 11.0, 22.0, 10.0),
                new FoodSeed("Slata mechouia", "Entrée", 75, 2.0, 8.0, 4.0),
                new FoodSeed("Chorba frik", "Entrée", 82, 4.0, 12.0, 2.0),
                new FoodSeed("Salade tunisienne", "Entrée", 95, 2.0, 9.0, 6.0),
                new FoodSeed("Poulet grillé", "Protéine", 165, 31.0, 0.0, 3.6),
                new FoodSeed("Œuf", "Protéine", 143, 13.0, 1.0, 10.0),
                new FoodSeed("Pois chiches cuits", "Légumineuse", 164, 8.9, 27.0, 2.6),
                new FoodSeed("Lentilles cuites", "Légumineuse", 116, 9.0, 20.0, 0.4),
                new FoodSeed("Semoule cuite", "Céréale", 112, 3.8, 23.0, 0.2),
                new FoodSeed("Pain complet", "Céréale", 247, 13.0, 41.0, 4.2),
                new FoodSeed("Dattes", "Fruit", 282, 2.5, 75.0, 0.4),
                new FoodSeed("Yaourt nature", "Laitier", 61, 3.5, 4.7, 3.3),

                // --- Ingrédients (valeurs indicatives pour 100 g) ---
                new FoodSeed("Pâtes cuites", "Féculent", 131, 5.0, 25.0, 1.1),
                new FoodSeed("Riz cuit", "Féculent", 130, 2.7, 28.0, 0.3),
                new FoodSeed("Pomme de terre bouillie", "Féculent", 87, 1.9, 20.0, 0.1),
                new FoodSeed("Pain blanc", "Féculent", 265, 9.0, 49.0, 3.2),
                new FoodSeed("Feuille de malsouka", "Féculent", 300, 8.0, 60.0, 2.0),
                new FoodSeed("Tomate", "Légume", 18, 0.9, 3.9, 0.2),
                new FoodSeed("Oignon", "Légume", 40, 1.1, 9.3, 0.1),
                new FoodSeed("Ail", "Légume", 149, 6.4, 33.0, 0.5),
                new FoodSeed("Poivron", "Légume", 31, 1.0, 6.0, 0.3),
                new FoodSeed("Carotte", "Légume", 41, 0.9, 9.6, 0.2),
                new FoodSeed("Courgette", "Légume", 17, 1.2, 3.1, 0.3),
                new FoodSeed("Aubergine", "Légume", 25, 1.0, 6.0, 0.2),
                new FoodSeed("Concombre", "Légume", 15, 0.7, 3.6, 0.1),
                new FoodSeed("Épinards", "Légume", 23, 2.9, 3.6, 0.4),
                new FoodSeed("Navet", "Légume", 28, 0.9, 6.4, 0.1),
                new FoodSeed("Citrouille", "Légume", 26, 1.0, 6.5, 0.1),
                new FoodSeed("Sauce tomate", "Légume", 29, 1.3, 5.6, 0.2),
                new FoodSeed("Concentré de tomate", "Légume", 82, 4.3, 19.0, 0.5),
                new FoodSeed("Olives", "Légume", 115, 0.8, 6.0, 11.0),
                new FoodSeed("Thon en conserve", "Protéine", 116, 26.0, 0.0, 1.0),
                new FoodSeed("Sardines grillées", "Protéine", 208, 25.0, 0.0, 11.0),
                new FoodSeed("Viande d'agneau cuite", "Protéine", 294, 25.0, 0.0, 21.0),
                new FoodSeed("Bœuf haché cuit", "Protéine", 250, 26.0, 0.0, 15.0),
                new FoodSeed("Merguez", "Protéine", 320, 14.0, 2.0, 29.0),
                new FoodSeed("Fèves cuites", "Légumineuse", 110, 7.6, 19.0, 0.4),
                new FoodSeed("Huile d'olive", "Matière grasse", 884, 0.0, 0.0, 100.0),
                new FoodSeed("Beurre", "Matière grasse", 717, 0.9, 0.1, 81.0),
                new FoodSeed("Harissa", "Épice", 60, 3.0, 9.0, 2.5),
                new FoodSeed("Cumin", "Épice", 375, 18.0, 44.0, 22.0),
                new FoodSeed("Carvi", "Épice", 333, 20.0, 50.0, 15.0),
                new FoodSeed("Coriandre en poudre", "Épice", 298, 12.0, 55.0, 18.0),
                new FoodSeed("Paprika", "Épice", 282, 14.0, 54.0, 13.0),
                new FoodSeed("Curcuma", "Épice", 312, 9.7, 67.0, 3.3),
                new FoodSeed("Cannelle", "Épice", 247, 4.0, 81.0, 1.2),
                new FoodSeed("Poivre noir", "Épice", 251, 10.0, 64.0, 3.3),
                new FoodSeed("Tabil", "Épice", 300, 12.0, 50.0, 10.0),
                new FoodSeed("Sel", "Épice", 0, 0.0, 0.0, 0.0),
                new FoodSeed("Persil", "Herbe", 36, 3.0, 6.3, 0.8),
                new FoodSeed("Menthe", "Herbe", 44, 3.3, 8.4, 0.7),
                new FoodSeed("Lait", "Laitier", 61, 3.2, 4.8, 3.3),
                new FoodSeed("Fromage", "Laitier", 350, 25.0, 1.3, 27.0),
                new FoodSeed("Sucre", "Sucre", 387, 0.0, 100.0, 0.0),
                new FoodSeed("Miel", "Sucre", 304, 0.3, 82.0, 0.0),
                new FoodSeed("Citron", "Fruit", 29, 1.1, 9.3, 0.3),
                new FoodSeed("Banane", "Fruit", 89, 1.1, 23.0, 0.3),
                new FoodSeed("Pomme", "Fruit", 52, 0.3, 14.0, 0.2),
                new FoodSeed("Orange", "Fruit", 47, 0.9, 12.0, 0.1),
                new FoodSeed("Figues", "Fruit", 74, 0.8, 19.0, 0.3),
                new FoodSeed("Amandes", "Fruit sec", 579, 21.0, 22.0, 50.0),
                new FoodSeed("Noix", "Fruit sec", 654, 15.0, 14.0, 65.0)
        );
        for (FoodSeed seed : foods) {
            if (!foodRepository.existsByName(seed.name())) {
                foodRepository.save(Food.builder()
                        .name(seed.name())
                        .category(seed.category())
                        .origin("Tunisie")
                        .serving("100 g")
                        .caloriesPer100g(BigDecimal.valueOf(seed.calories()))
                        .proteinPer100g(BigDecimal.valueOf(seed.protein()))
                        .carbohydratesPer100g(BigDecimal.valueOf(seed.carbohydrates()))
                        .fatPer100g(BigDecimal.valueOf(seed.fat()))
                        .build());
            }
        }
    }

    private record FoodSeed(String name, String category, double calories, double protein,
                            double carbohydrates, double fat) {}
}