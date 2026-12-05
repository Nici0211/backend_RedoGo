package at.htlkaindorf.backend_redogo.dto;

import java.math.BigDecimal;

public record OrderItemDto(
        Long id,
        CartItemType type,
        String name,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal
) {}
