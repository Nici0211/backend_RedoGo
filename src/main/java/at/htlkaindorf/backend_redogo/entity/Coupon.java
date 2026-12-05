package at.htlkaindorf.backend_redogo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Gutschein, den ein Kunde im Warenkorb einlösen kann (US3).
 * Der Code ist eindeutig und wird in Großbuchstaben gespeichert; bei der Eingabe ist die Schreibweise egal.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DiscountType discountType;

    /** Bei PERCENT die Prozente (10 = 10 %), bei FIXED_AMOUNT der Betrag in Euro. */
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal discountValue;

    /** Deaktivierte Gutscheine können nicht mehr eingelöst werden. */
    @Column(nullable = false)
    private boolean active = true;

    /** Letzter Tag, an dem der Gutschein gilt (einschließlich). Leer = unbegrenzt gültig. */
    private LocalDate validUntil;

    public boolean isExpiredOn(LocalDate day) {
        return validUntil != null && day.isAfter(validUntil);
    }

    public boolean isValidOn(LocalDate day) {
        return active && !isExpiredOn(day);
    }

    /** Rabatt auf den Warenwert: nie negativ und nie höher als der Warenwert selbst. */
    public BigDecimal discountFor(BigDecimal subtotal) {
        BigDecimal raw = discountType == DiscountType.PERCENT
                ? subtotal.multiply(discountValue).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                : discountValue;
        return raw.min(subtotal).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }
}
