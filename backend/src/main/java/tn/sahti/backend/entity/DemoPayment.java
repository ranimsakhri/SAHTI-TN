package tn.sahti.backend.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="demo_payments") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DemoPayment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private User user;
    @Column(nullable=false,unique=true) private String reference;
    @Column(nullable=false,length=24) private String service;
    @Column(nullable=false,length=16) private String period;
    @Column(nullable=false) private int amountTnd;
    @Column(nullable=false,length=16) private String status;
    @Column(nullable=false) private LocalDateTime createdAt;
    private LocalDateTime usedAt;
}
