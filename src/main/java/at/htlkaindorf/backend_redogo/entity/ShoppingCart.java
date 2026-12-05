package at.htlkaindorf.backend_redogo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Warenkorb eines Benutzers (US1). Jeder Benutzer hat genau einen Warenkorb.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class ShoppingCart {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, unique = true)
    private User user;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<CartItem> items = new ArrayList<>();

    /** Eingelöster Gutschein (US3), höchstens einer pro Warenkorb. */
    @ManyToOne(fetch = FetchType.LAZY)
    private Coupon coupon;

    public ShoppingCart(User user) {
        this.user = user;
    }

    /** Warenwert über alle Positionen (Einzelpreis x Menge), noch ohne Gutschein. */
    public BigDecimal getTotalPrice() {
        return items.stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /** Der eingelöste Gutschein, solange er noch gültig ist - sonst null. */
    public Coupon getActiveCoupon() {
        return coupon != null && coupon.isValidOn(LocalDate.now()) ? coupon : null;
    }

    /** Rabatt durch den Gutschein, 0 ohne (gültigen) Gutschein. */
    public BigDecimal getDiscountAmount() {
        Coupon active = getActiveCoupon();
        if (active == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return active.discountFor(getTotalPrice());
    }

    /** Zu zahlender Betrag: Warenwert minus Rabatt. */
    public BigDecimal getPayablePrice() {
        return getTotalPrice().subtract(getDiscountAmount()).setScale(2, RoundingMode.HALF_UP);
    }
}
