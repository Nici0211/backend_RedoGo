package at.htlkaindorf.backend_redogo.entity;

/**
 * Bearbeitungsstand einer Bestellung (US5). Neue Bestellungen starten mit RECEIVED.
 */
public enum OrderStatus {
    /** Bestellung ist beim Restaurant eingegangen. */
    RECEIVED,
    /** Das Restaurant bereitet die Bestellung zu. */
    PREPARING,
    /** Bestellung ist fertig zur Abholung. */
    READY,
    /** Bestellung wurde abgeholt. */
    COMPLETED,
    /** Bestellung wurde storniert. */
    CANCELLED
}
