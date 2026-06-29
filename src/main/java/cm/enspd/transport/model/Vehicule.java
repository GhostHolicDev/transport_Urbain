package cm.enspd.transport.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "vehicule")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "L'immatriculation est obligatoire")
    @Column(nullable = false, unique = true)
    private String immatriculation;

    @NotBlank(message = "La marque est obligatoire")
    @Column(nullable = false)
    private String marque;

    @NotBlank(message = "Le modèle est obligatoire")
    @Column(nullable = false)
    private String modele;

    @NotNull
    @Min(value = 1990, message = "Année invalide")
    @Column(nullable = false)
    private Integer annee;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Le type de véhicule est obligatoire")
    @Column(name = "type_vehicule", nullable = false)
    private TypeVehicule typeVehicule;

    @NotNull
    @Min(value = 1)
    @Column(nullable = false)
    private Integer capacite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutVehicule statut = StatutVehicule.DISPONIBLE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chauffeur_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Chauffeur chauffeur;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum TypeVehicule {
        TAXI, MOTOTAXI, MINIBUS, BUS
    }

    public enum StatutVehicule {
        DISPONIBLE, EN_SERVICE, EN_MAINTENANCE
    }
}
