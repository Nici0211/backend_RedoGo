package at.htlkaindorf.backend_redogo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Bestellung eines Kunden (US5), entstanden aus seinem Warenkorb.
 * Namen und Preise der Positionen werden zum Bestellzeitpunkt kopiert: Spätere Preisänderungen oder das
 * Löschen eines Gerichts verändern eine bereits aufgegebene Bestellung nicht.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "customer_order")
public class CustomerOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private User user;

    /** Restaurant, bei dem bestellt wurde (alle Positionen stammen aus demselben Restaurant). */
    @ManyToOne(fetch = FetchType.LAZY)
    private Restaurant restaurant;

    /** Name des Restaurants zum Bestellzeitpunkt. */
    @Column(nullable = false)
    private String restaurantName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.RECEIVED;

    @Column(nullable = false)
    private LocalDateTime orderedAt = LocalDateTime.now();

    /** Optionale Anmerkung des Kunden, z. B. "ohne Zwiebeln". */
    @Column(length = 300)
    private String note;

    /** Warenwert vor Gutschein. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    /** Code des eingelösten Gutscheins, sonst null. */
    @Column(length = 40)
    private String couponCode;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal discountAmount;

    /** Zu zahlender Betrag (Warenwert minus Rabatt). */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<CustomerOrderItem> items = new ArrayList<>();

    public CustomerOrder(User user) {
        this.user = user;
    }
}
