package tn.sahti.backend.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="reports") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Report {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="reporter_id",nullable=false) private User reporter;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="reported_user_id") private User reportedUser;
    @Column(nullable=false,length=80) private String category;
    @Column(nullable=false,length=1000) private String details;
    @Column(nullable=false,length=16) private String status;
    @Column(nullable=false) private LocalDateTime createdAt;
}
