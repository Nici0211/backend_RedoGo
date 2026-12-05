package at.htlkaindorf.backend_redogo.service;

import at.htlkaindorf.backend_redogo.dto.CartItemType;
import at.htlkaindorf.backend_redogo.dto.OrderDto;
import at.htlkaindorf.backend_redogo.entity.CartItem;
import at.htlkaindorf.backend_redogo.entity.Coupon;
import at.htlkaindorf.backend_redogo.entity.CustomerOrder;
import at.htlkaindorf.backend_redogo.entity.CustomerOrderItem;
import at.htlkaindorf.backend_redogo.entity.Restaurant;
import at.htlkaindorf.backend_redogo.entity.ShoppingCart;
import at.htlkaindorf.backend_redogo.entity.User;
import at.htlkaindorf.backend_redogo.mapper.OrderMapper;
import at.htlkaindorf.backend_redogo.repository.CustomerOrderRepository;
import at.htlkaindorf.backend_redogo.repository.ShoppingCartRepository;
import at.htlkaindorf.backend_redogo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

/**
 * US5: Als Kunde will ich meinen Warenkorb bestellen können.
 * Beim Bestellen wird der Warenkorb in eine Bestellung umgewandelt (Preise inkl. Gutschein werden serverseitig
 * berechnet und festgehalten) und anschließend geleert.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrderService {

    private final CustomerOrderRepository orderRepo;
    private final ShoppingCartRepository cartRepo;
    private final UserRepository userRepo;
    private final OrderMapper mapper;

    @Transactional
    public OrderDto placeOrder(Long userId, String rawNote) {
        User user = findUser(userId);

        ShoppingCart cart = cartRepo.findByUserId(userId)
                .filter(c -> !c.getItems().isEmpty())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst"));

        Restaurant restaurant = checkItemsAndFindRestaurant(cart);

        CustomerOrder order = new CustomerOrder(user);
        order.setRestaurant(restaurant);
        order.setRestaurantName(restaurant.getName());
        order.setNote(blankToNull(rawNote));

        for (CartItem cartItem : cart.getItems()) {
            CustomerOrderItem item = new CustomerOrderItem();
            item.setOrder(order);
            item.setItemType(cartItem.getDish() != null ? CartItemType.DISH.name() : CartItemType.MENU.name());
            item.setName(cartItem.getName());
            item.setUnitPrice(cartItem.getUnitPrice());
            item.setQuantity(cartItem.getQuantity());
            order.getItems().add(item);
        }

        Coupon coupon = cart.getActiveCoupon();
        order.setSubtotal(cart.getTotalPrice());
        order.setCouponCode(coupon != null ? coupon.getCode() : null);
        order.setDiscountAmount(cart.getDiscountAmount());
        order.setTotalPrice(cart.getPayablePrice());

        CustomerOrder saved = orderRepo.saveAndFlush(order);

        // Warenkorb nach erfolgreicher Bestellung leeren (inkl. Gutschein).
        // Der Warenkorb ist bereits "managed": Änderungen werden per Dirty-Checking geschrieben, die entfernten
        // Positionen löscht orphanRemoval. Kein save() hier - das würde ein merge() auslösen und die Orphans durcheinanderbringen.
        cart.getItems().clear();
        cart.setCoupon(null);
        cartRepo.flush();

        log.info("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)",
                userId, saved.getId(), saved.getRestaurantName(), saved.getItems().size(), saved.getTotalPrice());
        return mapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> getOrders(Long userId) {
        findUser(userId);
        return orderRepo.findByUserIdOrderByOrderedAtDescIdDesc(userId).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderDto getOrder(Long userId, Long orderId) {
        findUser(userId);
        return orderRepo.findByIdAndUserId(orderId, userId)
                .map(mapper::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Bestellung mit der ID " + orderId + " wurde nicht gefunden"));
    }

    /**
     * Prüft, dass alle Artikel noch verfügbar sind und aus genau einem Restaurant stammen,
     * und liefert dieses Restaurant.
     */
    private Restaurant checkItemsAndFindRestaurant(ShoppingCart cart) {
        Restaurant restaurant = null;
        for (CartItem item : cart.getItems()) {
            boolean isDish = item.getDish() != null;
            boolean available = isDish ? item.getDish().isAvailable() : item.getMenu().isAvailable();
            if (!available) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "'" + item.getName() + "' ist derzeit nicht verfügbar. Bitte entferne den Artikel aus dem Warenkorb");
            }
            Restaurant itemRestaurant = isDish ? item.getDish().getRestaurant() : item.getMenu().getRestaurant();
            if (restaurant == null) {
                restaurant = itemRestaurant;
            } else if (!Objects.equals(restaurant.getId(), itemRestaurant.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Dein Warenkorb enthält Artikel aus mehreren Restaurants. Bitte bestelle pro Restaurant einzeln");
            }
        }
        return restaurant;
    }

    private User findUser(Long userId) {
        return userRepo.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Benutzer mit der ID " + userId + " wurde nicht gefunden"));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
