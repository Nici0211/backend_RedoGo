package at.htlkaindorf.backend_redogo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Eine Position einer Bestellung (US5). Enthält bewusst keinen Fremdschlüssel auf Gericht oder Menü,
 * sondern eine Kopie von Art, Name und Einzelpreis zum Bestellzeitpunkt.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "customer_order_item")
public class CustomerOrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private CustomerOrder order;

    /** "DISH" oder "MENU". */
    @Column(nullable = false, length = 10)
    private String itemType;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int quantity;

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
