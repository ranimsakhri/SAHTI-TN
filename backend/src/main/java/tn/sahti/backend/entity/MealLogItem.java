package tn.sahti.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/** Un ingrédient d'un repas : aliment de la base + quantité + calories calculées. */
@Entity
@Table(name = "meal_log_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealLogItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meal_id", nullable = false)
    private MealLog meal;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "food_id", nullable = false)
    private Food food;

    @Column(nullable = false, precision = 7, scale = 2)
    private BigDecimal quantityGrams;

    @Column(nullable = false, precision = 8, scale = 1)
    private BigDecimal calories;
}
