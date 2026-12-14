package tn.sahti.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "recipes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Recipe {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=120,unique=true) private String name;
    @Column(nullable=false,length=60) private String category;
    @Column(nullable=false,length=700) private String description;
    @Column(nullable=false,length=1500) private String ingredients;
    @Column(nullable=false,length=5000) private String instructions;
    @Column(nullable=false) private int prepMinutes;
    @Column(nullable=false) private boolean published;
    @Column(length=255) private String photoPath;
}
