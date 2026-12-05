package at.htlkaindorf.backend_redogo.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Warenkorb mit Preisen.
 * subtotal = Summe der Positionen, discountAmount = Rabatt durch den Gutschein (US3, 0 ohne Gutschein),
 * totalPrice = zu zahlender Betrag (subtotal - discountAmount). couponCode ist null ohne gültigen Gutschein.
 */
public record CartDto(
        Long id,
        Long userId,
        List<CartItemDto> items,
        BigDecimal totalPrice,
        BigDecimal subtotal,
        String couponCode,
        BigDecimal discountAmount
) {

    /** Warenkorb ohne Gutschein: Zwischensumme = Gesamtpreis, kein Rabatt. */
    public CartDto(Long id, Long userId, List<CartItemDto> items, BigDecimal totalPrice) {
        this(id, userId, items, totalPrice, totalPrice, null, BigDecimal.ZERO.setScale(2));
    }
}
