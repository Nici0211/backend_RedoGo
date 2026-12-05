package at.htlkaindorf.backend_redogo.controller;

import at.htlkaindorf.backend_redogo.dto.AddToCartRequestDto;
import at.htlkaindorf.backend_redogo.dto.ApplyCouponRequestDto;
import at.htlkaindorf.backend_redogo.dto.CartDto;
import at.htlkaindorf.backend_redogo.dto.UpdateCartItemRequestDto;
import at.htlkaindorf.backend_redogo.service.CouponService;
import at.htlkaindorf.backend_redogo.service.ShoppingCartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/{userId}/cart")
@RequiredArgsConstructor
public class ShoppingCartController {

    private final ShoppingCartService service;
    private final CouponService couponService;

    @GetMapping
    public CartDto getCart(@PathVariable Long userId) {
        return service.getCart(userId);
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CartDto addItem(@PathVariable Long userId, @Valid @RequestBody AddToCartRequestDto request) {
        return service.addItem(userId, request);
    }

    @PutMapping("/items/{cartItemId}")
    public CartDto updateItemQuantity(@PathVariable Long userId,
                                      @PathVariable Long cartItemId,
                                      @Valid @RequestBody UpdateCartItemRequestDto request) {
        return service.updateItemQuantity(userId, cartItemId, request.quantity());
    }

    @DeleteMapping("/items/{cartItemId}")
    public CartDto removeItem(@PathVariable Long userId, @PathVariable Long cartItemId) {
        return service.removeItem(userId, cartItemId);
    }

    /** US3: Gutscheincode einlösen. Ein bereits eingelöster Gutschein wird ersetzt. */
    @PutMapping("/coupon")
    public CartDto applyCoupon(@PathVariable Long userId, @Valid @RequestBody ApplyCouponRequestDto request) {
        return couponService.applyCoupon(userId, request.code());
    }

    /** US3: Eingelösten Gutschein wieder entfernen. */
    @DeleteMapping("/coupon")
    public CartDto removeCoupon(@PathVariable Long userId) {
        return couponService.removeCoupon(userId);
    }
}