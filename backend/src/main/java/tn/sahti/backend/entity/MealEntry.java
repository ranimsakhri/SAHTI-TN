package tn.sahti.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "meals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "food_id")
    private Food food;

    @Column(length = 120)
    private String customFoodName;

    @Column(precision = 7, scale = 2)
    private BigDecimal customCaloriesPer100g;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MealType type;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, precision = 7, scale = 2)
    private BigDecimal quantityGrams;
}
