package at.htlkaindorf.backend_redogo.controller;

import at.htlkaindorf.backend_redogo.entity.Coupon;
import at.htlkaindorf.backend_redogo.entity.Dish;
import at.htlkaindorf.backend_redogo.entity.DiscountType;
import at.htlkaindorf.backend_redogo.entity.Restaurant;
import at.htlkaindorf.backend_redogo.entity.User;
import at.htlkaindorf.backend_redogo.repository.CouponRepository;
import at.htlkaindorf.backend_redogo.repository.DishRepository;
import at.htlkaindorf.backend_redogo.repository.RestaurantRepository;
import at.htlkaindorf.backend_redogo.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * US3: Als Kunde will ich beim Warenkorb einen Gutscheincode eingeben können.
 * Black-Box-Tests: geprüft werden nur die HTTP-Aufrufe
 * PUT /api/users/{id}/cart/coupon (einlösen), DELETE /api/users/{id}/cart/coupon (entfernen)
 * und GET /api/users/{id}/cart.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ShoppingCartCouponControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private RestaurantRepository restaurantRepo;

    @Autowired
    private DishRepository dishRepo;

    @Autowired
    private CouponRepository couponRepo;

    private User anna;
    private User max;

    private Dish cheeseburger;   // 8.90
    private Dish pommes;         // 3.50

    @BeforeEach
    void setUpMockData() {
        anna = saveUser("Anna", "anna@muster.at");
        max = saveUser("Max", "max@mustermann.at");

        Restaurant linz = new Restaurant();
        linz.setName("RedoGo Linz Landstraße");
        linz = restaurantRepo.save(linz);

        cheeseburger = saveDish(linz, "Classic Cheeseburger", "8.90");
        pommes = saveDish(linz, "Pommes Frites", "3.50");

        saveCoupon("WILLKOMMEN10", DiscountType.PERCENT, "10.00", true, null);
        saveCoupon("REDOGO5", DiscountType.FIXED_AMOUNT, "5.00", true, null);
        saveCoupon("GRATISESSEN", DiscountType.FIXED_AMOUNT, "100.00", true, null);
        saveCoupon("ABGELAUFEN", DiscountType.PERCENT, "20.00", true, LocalDate.now().minusDays(1));
        saveCoupon("LETZTERTAG", DiscountType.PERCENT, "10.00", true, LocalDate.now());
        saveCoupon("DEAKTIVIERT", DiscountType.PERCENT, "15.00", false, null);
    }

    // ═════════════════════════════ A) Gültiger Code wird eingelöst und der Rabatt abgezogen ═════════════════════════════

    // Prozent-Gutschein: 10 % von 21.30 = 2.13
    @Test
    void applyPercentCoupon_reducesTotalPrice() throws Exception {
        fillCart(anna);   // 2 x 8.90 + 1 x 3.50 = 21.30

        applyCoupon(anna.getId(), "WILLKOMMEN10")
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.userId").value(anna.getId()))
                .andExpect(jsonPath("$.couponCode").value("WILLKOMMEN10"))
                .andExpect(jsonPath("$.subtotal").value(21.3))
                .andExpect(jsonPath("$.discountAmount").value(2.13))
                .andExpect(jsonPath("$.totalPrice").value(19.17))
                .andExpect(jsonPath("$.items.length()").value(2));
    }

    // Betrags-Gutschein: 5.00 EUR von 21.30
    @Test
    void applyFixedAmountCoupon_reducesTotalPrice() throws Exception {
        fillCart(anna);

        applyCoupon(anna.getId(), "REDOGO5")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.couponCode").value("REDOGO5"))
                .andExpect(jsonPath("$.subtotal").value(21.3))
                .andExpect(jsonPath("$.discountAmount").value(5.0))
                .andExpect(jsonPath("$.totalPrice").value(16.3));
    }

    // Groß-/Kleinschreibung und Leerzeichen um den Code spielen keine Rolle
    @Test
    void code_isCaseInsensitiveAndTrimmed() throws Exception {
        fillCart(anna);

        applyCoupon(anna.getId(), "  willkommen10 ")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.couponCode").value("WILLKOMMEN10"))
                .andExpect(jsonPath("$.totalPrice").value(19.17));
    }

    // Der Rabatt bleibt erhalten, wenn der Warenkorb erneut abgerufen wird
    @Test
    void appliedCoupon_isStillThereWhenFetchingCart() throws Exception {
        fillCart(anna);
        applyCoupon(anna.getId(), "WILLKOMMEN10").andExpect(status().isOk());

        mockMvc.perform(get("/api/users/{id}/cart", anna.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.couponCode").value("WILLKOMMEN10"))
                .andExpect(jsonPath("$.discountAmount").value(2.13))
                .andExpect(jsonPath("$.totalPrice").value(19.17));
    }

    // Ohne Gutschein ist der Gesamtpreis unverändert und es gibt keinen Rabatt
    @Test
    void cartWithoutCoupon_hasNoDiscount() throws Exception {
        fillCart(anna);

        mockMvc.perform(get("/api/users/{id}/cart", anna.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.couponCode").doesNotExist())
                .andExpect(jsonPath("$.discountAmount").value(0.0))
                .andExpect(jsonPath("$.subtotal").value(21.3))
                .andExpect(jsonPath("$.totalPrice").value(21.3));
    }

    // Ein Gutschein, der heute noch gilt (letzter Gültigkeitstag), wird akzeptiert
    @Test
    void couponValidUntilToday_isAccepted() throws Exception {
        fillCart(anna);

        applyCoupon(anna.getId(), "LETZTERTAG")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.couponCode").value("LETZTERTAG"));
    }

    // ═════════════════════════════ B) Rabatt folgt dem Warenkorb ═════════════════════════════

    // Wird danach ein Artikel hinzugefügt, wird der Rabatt neu berechnet
    @Test
    void discount_isRecalculatedWhenItemsChange() throws Exception {
        addItem(anna, cheeseburger, 1);   // 8.90
        applyCoupon(anna.getId(), "WILLKOMMEN10")
                .andExpect(jsonPath("$.discountAmount").value(0.89))
                .andExpect(jsonPath("$.totalPrice").value(8.01));

        addItem(anna, pommes, 1)          // 12.40
                .andExpect(jsonPath("$.couponCode").value("WILLKOMMEN10"))
                .andExpect(jsonPath("$.discountAmount").value(1.24))
                .andExpect(jsonPath("$.totalPrice").value(11.16));
    }

    // Der Rabatt ist nie höher als der Warenwert: der Warenkorb wird nicht negativ
    @Test
    void discount_neverExceedsSubtotal() throws Exception {
        addItem(anna, cheeseburger, 1);

        applyCoupon(anna.getId(), "GRATISESSEN")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.discountAmount").value(8.9))
                .andExpect(jsonPath("$.totalPrice").value(0.0));
    }

    // Ein neuer Code ersetzt den bisherigen Gutschein (es gilt immer nur einer)
    @Test
    void secondCoupon_replacesFirstOne() throws Exception {
        fillCart(anna);
        applyCoupon(anna.getId(), "WILLKOMMEN10").andExpect(status().isOk());

        applyCoupon(anna.getId(), "REDOGO5")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.couponCode").value("REDOGO5"))
                .andExpect(jsonPath("$.discountAmount").value(5.0))
                .andExpect(jsonPath("$.totalPrice").value(16.3));
    }

    // Denselben Code zweimal einzulösen ändert nichts (der Rabatt wird nicht doppelt abgezogen)
    @Test
    void sameCouponTwice_isNotAppliedTwice() throws Exception {
        fillCart(anna);
        applyCoupon(anna.getId(), "WILLKOMMEN10").andExpect(status().isOk());

        applyCoupon(anna.getId(), "WILLKOMMEN10")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.discountAmount").value(2.13))
                .andExpect(jsonPath("$.totalPrice").value(19.17));
    }

    // Der Gutschein gilt nur für den Warenkorb des Benutzers, der ihn eingelöst hat
    @Test
    void coupon_onlyAffectsOwnCart() throws Exception {
        fillCart(anna);
        addItem(max, pommes, 1);
        applyCoupon(anna.getId(), "WILLKOMMEN10").andExpect(status().isOk());

        mockMvc.perform(get("/api/users/{id}/cart", max.getId()))
                .andExpect(jsonPath("$.couponCode").doesNotExist())
                .andExpect(jsonPath("$.discountAmount").value(0.0))
                .andExpect(jsonPath("$.totalPrice").value(3.5));
    }

    // Wird der letzte Artikel entfernt, gibt es nichts mehr zu bezahlen und keinen Rabatt
    @Test
    void emptyingTheCart_leavesNothingToPayAndNoDiscount() throws Exception {
        String json = addItem(anna, cheeseburger, 1).andReturn().getResponse().getContentAsString();
        long positionId = ((Number) JsonPath.read(json, "$.items[0].id")).longValue();
        applyCoupon(anna.getId(), "REDOGO5").andExpect(status().isOk());

        mockMvc.perform(delete("/api/users/{id}/cart/items/{itemId}", anna.getId(), positionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.discountAmount").value(0.0))
                .andExpect(jsonPath("$.totalPrice").value(0.0));
    }

    // ═════════════════════════════ C) Gutschein wieder entfernen ═════════════════════════════

    // Nach dem Entfernen zahlt der Kunde wieder den vollen Preis
    @Test
    void removeCoupon_restoresFullPrice() throws Exception {
        fillCart(anna);
        applyCoupon(anna.getId(), "WILLKOMMEN10").andExpect(status().isOk());

        removeCoupon(anna.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.couponCode").doesNotExist())
                .andExpect(jsonPath("$.discountAmount").value(0.0))
                .andExpect(jsonPath("$.totalPrice").value(21.3))
                .andExpect(jsonPath("$.items.length()").value(2));

        // auch beim erneuten Abrufen
        mockMvc.perform(get("/api/users/{id}/cart", anna.getId()))
                .andExpect(jsonPath("$.couponCode").doesNotExist())
                .andExpect(jsonPath("$.totalPrice").value(21.3));
    }

    // Entfernen ohne eingelösten Gutschein ist kein Fehler
    @Test
    void removeCoupon_withoutCoupon_isHarmless() throws Exception {
        fillCart(anna);

        removeCoupon(anna.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.couponCode").doesNotExist())
                .andExpect(jsonPath("$.totalPrice").value(21.3));
    }

    // Auch ein Benutzer ohne Warenkorb bekommt beim Entfernen einen leeren Warenkorb statt eines Fehlers
    @Test
    void removeCoupon_userWithoutCart_returnsEmptyCart() throws Exception {
        removeCoupon(max.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(max.getId()))
                .andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.totalPrice").value(0.0));
    }

    // Nach dem Entfernen kann derselbe Gutschein erneut eingelöst werden
    @Test
    void couponCanBeAppliedAgainAfterRemoving() throws Exception {
        fillCart(anna);
        applyCoupon(anna.getId(), "WILLKOMMEN10").andExpect(status().isOk());
        removeCoupon(anna.getId()).andExpect(status().isOk());

        applyCoupon(anna.getId(), "WILLKOMMEN10")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPrice").value(19.17));
    }

    // ═════════════════════════════ D) Ungültige Codes werden mit Fehlermeldung abgelehnt ═════════════════════════════

    // Unbekannter Code: 404 mit Fehlermeldung, der Warenkorb bleibt unverändert
    @Test
    void unknownCode_returns404_andKeepsCartUnchanged() throws Exception {
        fillCart(anna);

        applyCoupon(anna.getId(), "GIBTSNICHT")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Der Gutscheincode 'GIBTSNICHT' existiert nicht"));

        mockMvc.perform(get("/api/users/{id}/cart", anna.getId()))
                .andExpect(jsonPath("$.couponCode").doesNotExist())
                .andExpect(jsonPath("$.totalPrice").value(21.3));
    }

    // Abgelaufener Code: 409 mit Fehlermeldung
    @Test
    void expiredCoupon_isRejected() throws Exception {
        fillCart(anna);

        applyCoupon(anna.getId(), "ABGELAUFEN")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Der Gutscheincode 'ABGELAUFEN' ist abgelaufen"));

        mockMvc.perform(get("/api/users/{id}/cart", anna.getId()))
                .andExpect(jsonPath("$.couponCode").doesNotExist())
                .andExpect(jsonPath("$.totalPrice").value(21.3));
    }

    // Deaktivierter Code: 409 mit Fehlermeldung
    @Test
    void deactivatedCoupon_isRejected() throws Exception {
        fillCart(anna);

        applyCoupon(anna.getId(), "DEAKTIVIERT")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Der Gutscheincode 'DEAKTIVIERT' ist nicht mehr gültig"));
    }

    // Ein abgelehnter neuer Code ändert den bereits eingelösten Gutschein nicht
    @Test
    void rejectedCode_keepsPreviouslyAppliedCoupon() throws Exception {
        fillCart(anna);
        applyCoupon(anna.getId(), "WILLKOMMEN10").andExpect(status().isOk());

        applyCoupon(anna.getId(), "ABGELAUFEN").andExpect(status().isConflict());

        mockMvc.perform(get("/api/users/{id}/cart", anna.getId()))
                .andExpect(jsonPath("$.couponCode").value("WILLKOMMEN10"))
                .andExpect(jsonPath("$.totalPrice").value(19.17));
    }

    // Leerer oder nur aus Leerzeichen bestehender Code: 400 mit Fehlermeldung
    @Test
    void blankCode_returns400() throws Exception {
        fillCart(anna);

        applyCoupon(anna.getId(), "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Bitte gib einen Gutscheincode ein"));
        applyCoupon(anna.getId(), "   ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Bitte gib einen Gutscheincode ein"));
    }

    // Fehlendes Code-Feld: 400 mit Fehlermeldung
    @Test
    void missingCodeField_returns400() throws Exception {
        fillCart(anna);

        mockMvc.perform(put("/api/users/{id}/cart/coupon", anna.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Bitte gib einen Gutscheincode ein"));
    }

    // Ein unrealistisch langer Code wird abgelehnt
    @Test
    void tooLongCode_returns400() throws Exception {
        fillCart(anna);

        applyCoupon(anna.getId(), "A".repeat(41))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Der Gutscheincode darf höchstens 40 Zeichen lang sein"));
    }

    // Bei leerem Warenkorb kann kein Gutschein eingelöst werden
    @Test
    void emptyCart_rejectsCoupon() throws Exception {
        // max hat noch nie etwas in den Warenkorb gelegt
        applyCoupon(max.getId(), "WILLKOMMEN10")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isNotEmpty());

        // auch ein Warenkorb, aus dem alles wieder entfernt wurde
        String json = addItem(max, pommes, 1).andReturn().getResponse().getContentAsString();
        long positionId = ((Number) JsonPath.read(json, "$.items[0].id")).longValue();
        mockMvc.perform(delete("/api/users/{id}/cart/items/{itemId}", max.getId(), positionId))
                .andExpect(status().isOk());

        applyCoupon(max.getId(), "WILLKOMMEN10").andExpect(status().isConflict());
    }

    // Unbekannter Benutzer: 404 beim Einlösen und beim Entfernen
    @Test
    void unknownUser_returns404() throws Exception {
        applyCoupon(999999L, "WILLKOMMEN10").andExpect(status().isNotFound());
        removeCoupon(999999L).andExpect(status().isNotFound());
    }

    // ───────────────────────── Hilfsmethoden ─────────────────────────

    /** Legt 2 x Cheeseburger (17.80) und 1 x Pommes (3.50) in den Warenkorb: Warenwert 21.30. */
    private void fillCart(User user) throws Exception {
        addItem(user, cheeseburger, 2).andExpect(status().isCreated());
        addItem(user, pommes, 1).andExpect(status().isCreated());
    }

    private ResultActions addItem(User user, Dish dish, int quantity) throws Exception {
        String body = String.format("{\"type\":\"DISH\",\"itemId\":%d,\"quantity\":%d}", dish.getId(), quantity);
        return mockMvc.perform(post("/api/users/{id}/cart/items", user.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions applyCoupon(Long userId, String code) throws Exception {
        return mockMvc.perform(put("/api/users/{id}/cart/coupon", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"" + code + "\"}"));
    }

    private ResultActions removeCoupon(Long userId) throws Exception {
        return mockMvc.perform(delete("/api/users/{id}/cart/coupon", userId));
    }

    private User saveUser(String vorname, String email) {
        return userRepo.save(User.builder()
                .vorname(vorname).nachname("Test").email(email)
                .strasse("Hauptstraße").hausnummer("1").plz("4020").ort("Linz")
                .passwort("Passwort123").build());
    }

    private Dish saveDish(Restaurant restaurant, String name, String price) {
        Dish dish = new Dish();
        dish.setName(name);
        dish.setDescription(name + " (Test)");
        dish.setPrice(new BigDecimal(price));
        dish.setAvailable(true);
        dish.setRestaurant(restaurant);
        return dishRepo.save(dish);
    }

    private void saveCoupon(String code, DiscountType type, String value, boolean active, LocalDate validUntil) {
        Coupon coupon = new Coupon();
        coupon.setCode(code);
        coupon.setDiscountType(type);
        coupon.setDiscountValue(new BigDecimal(value));
        coupon.setActive(active);
        coupon.setValidUntil(validUntil);
        couponRepo.save(coupon);
    }
}
