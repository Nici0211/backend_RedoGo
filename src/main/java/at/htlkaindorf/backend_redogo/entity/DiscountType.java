package at.htlkaindorf.backend_redogo.entity;

/**
 * Art des Rabatts eines Gutscheins (US3).
 */
public enum DiscountType {
    /** Prozent vom Warenwert, z. B. 10 = 10 %. */
    PERCENT,
    /** Fester Betrag in Euro, z. B. 5 = 5,00 EUR. */
    FIXED_AMOUNT
}
