
package tn.sahti.backend.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AbonnementResponse {

    private Long id;
    private String plan;
    private String statut;
    private String typeAccompagnement;
    private BigDecimal montant;
    private String devise;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Boolean renouvellementAuto;
}
