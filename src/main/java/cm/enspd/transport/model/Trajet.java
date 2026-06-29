package cm.enspd.transport.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trajet")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trajet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chauffeur_id", nullable = false)
    @NotNull(message = "Le chauffeur est obligatoire")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Chauffeur chauffeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicule_id", nullable = false)
    @NotNull(message = "Le véhicule est obligatoire")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Vehicule vehicule;

    @NotBlank(message = "Le lieu de départ est obligatoire")
    @Column(name = "lieu_depart", nullable = false)
    private String lieuDepart;

    @NotBlank(message = "Le lieu d'arrivée est obligatoire")
    @Column(name = "lieu_arrivee", nullable = false)
    private String lieuArrivee;

    @NotNull(message = "L'heure de départ est obligatoire")
    @Column(name = "heure_depart", nullable = false)
    private LocalDateTime heureDepart;

    @Column(name = "heure_arrivee")
    private LocalDateTime heureArrivee;

    @NotNull
    @Min(value = 1, message = "Nombre de passagers minimum : 1")
    @Column(name = "nombre_passagers", nullable = false)
    private Integer nombrePassagers;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false, message = "Le tarif doit être positif")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tarif;

    @Column(name = "distance_km", precision = 8, scale = 2)
    private BigDecimal distanceKm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutTrajet statut = StatutTrajet.EN_COURS;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum StatutTrajet {
        EN_COURS, TERMINE, ANNULE
    }
}
