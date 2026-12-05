package at.htlkaindorf.backend_redogo.dto;

import at.htlkaindorf.backend_redogo.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Aufgegebene Bestellung (US5). totalPrice = subtotal - discountAmount; couponCode ist null ohne Gutschein.
 */
public record OrderDto(
        Long id,
        Long userId,
        Long restaurantId,
        String restaurantName,
        OrderStatus status,
        LocalDateTime orderedAt,
        String note,
        List<OrderItemDto> items,
        BigDecimal subtotal,
        String couponCode,
        BigDecimal discountAmount,
        BigDecimal totalPrice
) {}
