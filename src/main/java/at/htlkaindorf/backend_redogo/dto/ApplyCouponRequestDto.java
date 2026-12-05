package at.htlkaindorf.backend_redogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Anfrage "Gutscheincode im Warenkorb einlösen".
 */
public record ApplyCouponRequestDto(
        @NotBlank(message = "Bitte gib einen Gutscheincode ein")
        @Size(max = 40, message = "Der Gutscheincode darf höchstens 40 Zeichen lang sein")
        String code
) {}
