package at.htlkaindorf.backend_redogo.repository;

import at.htlkaindorf.backend_redogo.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    /** Alle Bestellungen eines Kunden, die neueste zuerst. */
    List<CustomerOrder> findByUserIdOrderByOrderedAtDescIdDesc(Long userId);

    /** Eine Bestellung - nur, wenn sie dem angegebenen Kunden gehört. */
    Optional<CustomerOrder> findByIdAndUserId(Long id, Long userId);
}
