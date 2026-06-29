package cm.enspd.transport.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

// =========================================================
// DTO : Tableau de bord principal
// =========================================================
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class DashboardDTO {
    private long totalChauffeurs;
    private long chauffeursActifs;
    private long totalVehicules;
    private long vehiculesEnService;
    private long trajetsEnCours;
    private BigDecimal recettesJournalieres;
    private BigDecimal recettesMensuelles;
    private BigDecimal depensesMenusuelles;
    private BigDecimal beneficeNet;
    private List<RecettesJourDTO> recettes7Jours;
    private List<TopChauffeurDTO> topChauffeurs;
}

// =========================================================
// DTO : Recettes par jour (graphique)
// =========================================================
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class RecettesJourDTO {
    private String date;
    private long nbTrajets;
    private BigDecimal recettes;
}

// =========================================================
// DTO : Top chauffeur
// =========================================================
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class TopChauffeurDTO {
    private Long chauffeurId;
    private String nomComplet;
    private long nbTrajets;
    private BigDecimal recettes;
}

// =========================================================
// DTO : Rapport exportable
// =========================================================
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class RapportPeriodeDTO {
    private String periode;
    private BigDecimal totalRecettes;
    private BigDecimal totalDepenses;
    private BigDecimal beneficeNet;
    private long totalTrajets;
    private long totalPassagers;
    private List<LigneBilanChauffeurDTO> bilanParChauffeur;
    private List<DepenseParTypeDTO> depensesParType;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class LigneBilanChauffeurDTO {
    private Long chauffeurId;
    private String nomComplet;
    private long nbTrajets;
    private BigDecimal recettes;
    private BigDecimal depenses;
    private BigDecimal benefice;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class DepenseParTypeDTO {
    private String type;
    private BigDecimal montant;
}

// =========================================================
// DTO : Réponse authentification JWT
// =========================================================
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class AuthResponseDTO {
    private String token;
    private String username;
    private String role;
    private String message;
}

// =========================================================
// DTO : Requête connexion
// =========================================================
@Data
@NoArgsConstructor
@AllArgsConstructor
class LoginRequestDTO {
    private String username;
    private String password;
}
