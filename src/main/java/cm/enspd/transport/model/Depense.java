package cm.enspd.transport.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "depense")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Depense {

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
    @JoinColumn(name = "vehicule_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Vehicule vehicule;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Le type de dépense est obligatoire")
    @Column(name = "type_depense", nullable = false)
    private TypeDepense typeDepense;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false, message = "Le montant doit être positif")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @NotNull(message = "La date est obligatoire")
    @Column(name = "date_depense", nullable = false)
    private LocalDate dateDepense;

    @Size(max = 255)
    private String description;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum TypeDepense {
        CARBURANT, ENTRETIEN, ASSURANCE, VIGNETTE, AUTRE
    }
}
