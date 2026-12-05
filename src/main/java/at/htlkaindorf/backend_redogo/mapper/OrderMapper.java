package at.htlkaindorf.backend_redogo.mapper;

import at.htlkaindorf.backend_redogo.dto.CartItemType;
import at.htlkaindorf.backend_redogo.dto.OrderDto;
import at.htlkaindorf.backend_redogo.dto.OrderItemDto;
import at.htlkaindorf.backend_redogo.entity.CustomerOrder;
import at.htlkaindorf.backend_redogo.entity.CustomerOrderItem;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    default OrderDto toDto(CustomerOrder order) {
        List<OrderItemDto> items = order.getItems().stream().map(this::toDto).toList();
        return new OrderDto(
                order.getId(),
                order.getUser().getId(),
                order.getRestaurant() != null ? order.getRestaurant().getId() : null,
                order.getRestaurantName(),
                order.getStatus(),
                order.getOrderedAt(),
                order.getNote(),
                items,
                order.getSubtotal(),
                order.getCouponCode(),
                order.getDiscountAmount(),
                order.getTotalPrice());
    }

    default OrderItemDto toDto(CustomerOrderItem item) {
        return new OrderItemDto(
                item.getId(),
                CartItemType.valueOf(item.getItemType()),
                item.getName(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getLineTotal());
    }
}
