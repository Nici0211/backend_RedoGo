package at.htlkaindorf.backend_redogo.controller;

import at.htlkaindorf.backend_redogo.dto.OrderDto;
import at.htlkaindorf.backend_redogo.dto.PlaceOrderRequestDto;
import at.htlkaindorf.backend_redogo.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * US5: Warenkorb bestellen und Bestellungen ansehen.
 */
@RestController
@RequestMapping("/api/users/{userId}/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService service;

    /** Bestellt den aktuellen Warenkorb. Der Body (mit optionaler Anmerkung) darf auch fehlen. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto placeOrder(@PathVariable Long userId,
                               @Valid @RequestBody(required = false) PlaceOrderRequestDto request) {
        return service.placeOrder(userId, request != null ? request.note() : null);
    }

    /** Alle Bestellungen des Kunden, die neueste zuerst. */
    @GetMapping
    public List<OrderDto> getOrders(@PathVariable Long userId) {
        return service.getOrders(userId);
    }

    @GetMapping("/{orderId}")
    public OrderDto getOrder(@PathVariable Long userId, @PathVariable Long orderId) {
        return service.getOrder(userId, orderId);
    }
}
