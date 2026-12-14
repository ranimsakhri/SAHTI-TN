
package tn.sahti.backend.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaiementResponse {

    private Long id;
    private BigDecimal montant;
    private String devise;
    private String statut;
    private String methode;
    private String reference;
    private String plan;
    private LocalDateTime datePaiement;
}
