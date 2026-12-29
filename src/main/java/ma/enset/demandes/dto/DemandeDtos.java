package ma.enset.demandes.dto;

import jakarta.validation.constraints.NotBlank;

public class DemandeDtos {

    public static class CreateRequest {
        @NotBlank public String objet;
        public String description;
    }

    public static class StatutRequest {
        @NotBlank public String statut;
    }
}
