package at.htlkaindorf.backend_redogo.service;

import at.htlkaindorf.backend_redogo.dto.CartDto;
import at.htlkaindorf.backend_redogo.entity.Coupon;
import at.htlkaindorf.backend_redogo.entity.ShoppingCart;
import at.htlkaindorf.backend_redogo.mapper.ShoppingCartMapper;
import at.htlkaindorf.backend_redogo.repository.CouponRepository;
import at.htlkaindorf.backend_redogo.repository.ShoppingCartRepository;
import at.htlkaindorf.backend_redogo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

/**
 * US3: Gutscheincode im Warenkorb einlösen und wieder entfernen.
 * Pro Warenkorb gilt höchstens ein Gutschein; ein neuer Code ersetzt den alten.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepo;
    private final ShoppingCartRepository cartRepo;
    private final UserRepository userRepo;
    private final ShoppingCartMapper mapper;

    @Transactional
    public CartDto applyCoupon(Long userId, String rawCode) {
        checkUserExists(userId);

        String code = rawCode == null ? "" : rawCode.trim();
        ShoppingCart cart = cartRepo.findByUserId(userId)
                .filter(c -> !c.getItems().isEmpty())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst"));

        Coupon coupon = couponRepo.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Der Gutscheincode '" + code + "' existiert nicht"));

        if (coupon.isExpiredOn(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Der Gutscheincode '" + coupon.getCode() + "' ist abgelaufen");
        }
        if (!coupon.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Der Gutscheincode '" + coupon.getCode() + "' ist nicht mehr gültig");
        }

        cart.setCoupon(coupon);
        ShoppingCart saved = cartRepo.saveAndFlush(cart);
        log.info("User {}: Gutschein {} eingelöst", userId, coupon.getCode());
        return mapper.toDto(saved);
    }

    @Transactional
    public CartDto removeCoupon(Long userId) {
        checkUserExists(userId);

        ShoppingCart cart = cartRepo.findByUserId(userId).orElse(null);
        if (cart == null) {
            return mapper.emptyCart(userId);
        }
        if (cart.getCoupon() != null) {
            cart.setCoupon(null);
            cart = cartRepo.saveAndFlush(cart);
            log.info("User {}: Gutschein entfernt", userId);
        }
        return mapper.toDto(cart);
    }

    private void checkUserExists(Long userId) {
        if (!userRepo.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Benutzer mit der ID " + userId + " wurde nicht gefunden");
        }
    }
}
