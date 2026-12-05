package at.htlkaindorf.backend_redogo.dto;

import jakarta.validation.constraints.Size;

/**
 * Anfrage "Warenkorb bestellen". Die Anmerkung ist optional; der Body darf auch ganz fehlen.
 */
public record PlaceOrderRequestDto(
        @Size(max = 300, message = "Die Anmerkung darf höchstens 300 Zeichen lang sein")
        String note
) {}
