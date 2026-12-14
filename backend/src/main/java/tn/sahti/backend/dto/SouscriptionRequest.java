
package tn.sahti.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SouscriptionRequest {

    @NotBlank(message = "Le plan est obligatoire")
    @Pattern(
            regexp = "MENSUEL|ANNUEL",
            message = "Le plan doit être MENSUEL ou ANNUEL"
    )
    private String plan;

    @Pattern(
            regexp = "^(NUTRITIONNISTE|COACH|NUTRITIONNISTE_ET_COACH)$",
            message = "Type d'accompagnement invalide"
    )
    private String typeAccompagnement;


    private Boolean simulerEchec = false;
}
