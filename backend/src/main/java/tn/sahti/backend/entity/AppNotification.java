package tn.sahti.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name="notifications") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AppNotification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="user_id", nullable=false) private User user;
    @Column(nullable=false, length=80) private String title;
    @Column(nullable=false, length=500) private String body;
    @Column(name="is_read",nullable=false) private boolean read;
    @Column(nullable=false) private LocalDateTime createdAt;
}
