
package tn.sahti.backend.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SouscriptionResponse {

    private AbonnementResponse abonnement;
    private PaiementResponse paiement;
    private String message;
}
