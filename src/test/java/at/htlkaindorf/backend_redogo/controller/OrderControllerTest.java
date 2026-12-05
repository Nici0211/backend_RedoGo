package at.htlkaindorf.backend_redogo.controller;

import at.htlkaindorf.backend_redogo.entity.Coupon;
import at.htlkaindorf.backend_redogo.entity.DiscountType;
import at.htlkaindorf.backend_redogo.entity.Dish;
import at.htlkaindorf.backend_redogo.entity.Menu;
import at.htlkaindorf.backend_redogo.entity.Restaurant;
import at.htlkaindorf.backend_redogo.entity.User;
import at.htlkaindorf.backend_redogo.repository.CouponRepository;
import at.htlkaindorf.backend_redogo.repository.DishRepository;
import at.htlkaindorf.backend_redogo.repository.MenuRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * US5: Als Kunde will ich einen Warenkorb bestellen können.
 * Black-Box-Tests: geprüft werden nur die HTTP-Aufrufe
 * POST /api/users/{id}/orders (bestellen), GET /api/users/{id}/orders (Liste),
 * GET /api/users/{id}/orders/{orderId} (Detail) sowie GET /api/users/{id}/cart und
 * POST /api/users/{id}/cart/items zum Vorbereiten bzw. Prüfen des Warenkorbs.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private RestaurantRepository restaurantRepo;

    @Autowired
    private DishRepository dishRepo;

    @Autowired
    private MenuRepository menuRepo;

    @Autowired
    private CouponRepository couponRepo;

    private User anna;
    private User max;

    private Restaurant linz;
    private Restaurant graz;

    private Dish cheeseburger;   // 8.90
    private Dish pommes;         // 3.50
    private Menu burgerMenue;    // 11.90
    private Dish kernoelBurger;  // 9.50 (anderes Restaurant)

    @BeforeEach
    void setUpMockData() {
        anna = saveUser("Anna", "anna@muster.at");
        max = saveUser("Max", "max@mustermann.at");

        linz = saveRestaurant("RedoGo Linz Landstraße");
        graz = saveRestaurant("RedoGo Graz Hauptplatz");

        cheeseburger = saveDish(linz, "Classic Cheeseburger", "8.90");
        pommes = saveDish(linz, "Pommes Frites", "3.50");
        burgerMenue = saveMenu(linz, "Burger-Menü", "11.90");
        kernoelBurger = saveDish(graz, "Kürbiskernöl-Burger", "9.50");

        saveCoupon("WILLKOMMEN10", DiscountType.PERCENT, "10.00");
        saveCoupon("REDOGO5", DiscountType.FIXED_AMOUNT, "5.00");
    }

    // ═════════════════════════════ A) Bestellung wird aufgegeben ═════════════════════════════

    // Ein Warenkorb mit Gericht und Menü wird bestellt: 201 und die Bestellung in der Antwort
    @Test
    void placeOrder_returnsCreatedOrderWithItems() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 2);   // 17.80
        addItem(anna, "MENU", burgerMenue.getId(), 1);    // 11.90

        placeOrder(anna.getId())
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.userId").value(anna.getId()))
                .andExpect(jsonPath("$.restaurantId").value(linz.getId()))
                .andExpect(jsonPath("$.restaurantName").value("RedoGo Linz Landstraße"))
                .andExpect(jsonPath("$.status").value("RECEIVED"))
                .andExpect(jsonPath("$.orderedAt").isNotEmpty())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].type").value("DISH"))
                .andExpect(jsonPath("$.items[0].name").value("Classic Cheeseburger"))
                .andExpect(jsonPath("$.items[0].unitPrice").value(8.9))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].lineTotal").value(17.8))
                .andExpect(jsonPath("$.items[1].type").value("MENU"))
                .andExpect(jsonPath("$.items[1].name").value("Burger-Menü"))
                .andExpect(jsonPath("$.items[1].quantity").value(1));
    }

    // Der Gesamtpreis wird serverseitig berechnet (ohne Gutschein: Zwischensumme = Gesamtpreis)
    @Test
    void placeOrder_calculatesTotalPrice() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 2);   // 17.80
        addItem(anna, "DISH", pommes.getId(), 1);         //  3.50

        placeOrder(anna.getId())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(21.3))
                .andExpect(jsonPath("$.discountAmount").value(0.0))
                .andExpect(jsonPath("$.totalPrice").value(21.3))
                .andExpect(jsonPath("$.couponCode").doesNotExist());
    }

    // Nach der Bestellung ist der Warenkorb leer
    @Test
    void placeOrder_emptiesTheCart() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);
        addItem(anna, "MENU", burgerMenue.getId(), 1);

        placeOrder(anna.getId()).andExpect(status().isCreated());

        mockMvc.perform(get("/api/users/{id}/cart", anna.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.totalPrice").value(0.0));
    }

    // Nach der Bestellung kann wieder ein neuer Warenkorb gefüllt und bestellt werden
    @Test
    void afterOrder_newCartCanBeOrderedAgain() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);
        placeOrder(anna.getId()).andExpect(status().isCreated());

        addItem(anna, "DISH", pommes.getId(), 3);
        placeOrder(anna.getId())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Pommes Frites"))
                .andExpect(jsonPath("$.totalPrice").value(10.5));
    }

    // Die Bestellung eines Kunden verändert den Warenkorb eines anderen Kunden nicht
    @Test
    void placeOrder_doesNotTouchOtherUsersCart() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);
        addItem(max, "DISH", pommes.getId(), 2);

        placeOrder(anna.getId()).andExpect(status().isCreated());

        mockMvc.perform(get("/api/users/{id}/cart", max.getId()))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Pommes Frites"))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    // ═════════════════════════════ B) Gutschein (US3) fließt in die Bestellung ein ═════════════════════════════

    // Prozent-Gutschein: Rabatt und Endpreis stehen in der Bestellung, der Gutschein ist danach verbraucht
    @Test
    void placeOrder_withPercentCoupon_appliesDiscount() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 2);   // 17.80
        addItem(anna, "DISH", pommes.getId(), 1);         //  3.50  -> 21.30
        applyCoupon(anna.getId(), "WILLKOMMEN10");

        placeOrder(anna.getId())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.couponCode").value("WILLKOMMEN10"))
                .andExpect(jsonPath("$.subtotal").value(21.3))
                .andExpect(jsonPath("$.discountAmount").value(2.13))
                .andExpect(jsonPath("$.totalPrice").value(19.17));

        mockMvc.perform(get("/api/users/{id}/cart", anna.getId()))
                .andExpect(jsonPath("$.couponCode").doesNotExist())
                .andExpect(jsonPath("$.discountAmount").value(0.0));
    }

    // Fixbetrag-Gutschein wird abgezogen
    @Test
    void placeOrder_withFixedCoupon_appliesDiscount() throws Exception {
        addItem(anna, "MENU", burgerMenue.getId(), 1);    // 11.90
        applyCoupon(anna.getId(), "REDOGO5");

        placeOrder(anna.getId())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.couponCode").value("REDOGO5"))
                .andExpect(jsonPath("$.discountAmount").value(5.0))
                .andExpect(jsonPath("$.totalPrice").value(6.9));
    }

    // Die nächste Bestellung bekommt den Rabatt nicht erneut
    @Test
    void couponIsNotAppliedToNextOrder() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);
        applyCoupon(anna.getId(), "REDOGO5");
        placeOrder(anna.getId()).andExpect(status().isCreated());

        addItem(anna, "DISH", cheeseburger.getId(), 1);
        placeOrder(anna.getId())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.couponCode").doesNotExist())
                .andExpect(jsonPath("$.discountAmount").value(0.0))
                .andExpect(jsonPath("$.totalPrice").value(8.9));
    }

    // ═════════════════════════════ C) Anmerkung ═════════════════════════════

    // Eine Anmerkung wird gespeichert (ohne Leerzeichen am Rand)
    @Test
    void placeOrder_withNote_isStoredTrimmed() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);

        placeOrder(anna.getId(), "{\"note\":\"  ohne Zwiebeln, bitte  \"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.note").value("ohne Zwiebeln, bitte"));
    }

    // Ohne Request-Body wird trotzdem bestellt, die Anmerkung ist dann leer
    @Test
    void placeOrder_withoutBody_works() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);

        mockMvc.perform(post("/api/users/{id}/orders", anna.getId()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.note").doesNotExist());
    }

    // Eine nur aus Leerzeichen bestehende Anmerkung zählt als keine Anmerkung
    @Test
    void placeOrder_withBlankNote_hasNoNote() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);

        placeOrder(anna.getId(), "{\"note\":\"   \"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.note").doesNotExist());
    }

    // Eine zu lange Anmerkung (über 300 Zeichen) wird mit 400 abgelehnt - der Warenkorb bleibt erhalten
    @Test
    void placeOrder_withTooLongNote_returns400() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);

        placeOrder(anna.getId(), "{\"note\":\"" + "x".repeat(301) + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Die Anmerkung darf höchstens 300 Zeichen lang sein"));

        mockMvc.perform(get("/api/users/{id}/cart", anna.getId()))
                .andExpect(jsonPath("$.items.length()").value(1));
    }

    // ═════════════════════════════ D) Fehlerfälle ═════════════════════════════

    // Ein Benutzer ohne Warenkorb kann nicht bestellen: 409 mit Meldung
    @Test
    void placeOrder_withoutCart_returns409() throws Exception {
        placeOrder(max.getId())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst"));
    }

    // Ein leer geräumter Warenkorb kann nicht bestellt werden
    @Test
    void placeOrder_withEmptiedCart_returns409() throws Exception {
        long position = addAndGetCartItemId(anna, "DISH", cheeseburger.getId(), 1);
        mockMvc.perform(put("/api/users/{id}/cart/items/{itemId}", anna.getId(), position)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"quantity\":0}")).andExpect(status().isOk());

        placeOrder(anna.getId()).andExpect(status().isConflict());
    }

    // Zweimal direkt hintereinander bestellen: die zweite Bestellung scheitert, es entsteht nur eine Bestellung
    @Test
    void placeOrderTwice_secondOneFails() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);

        placeOrder(anna.getId()).andExpect(status().isCreated());
        placeOrder(anna.getId()).andExpect(status().isConflict());

        mockMvc.perform(get("/api/users/{id}/orders", anna.getId()))
                .andExpect(jsonPath("$.length()").value(1));
    }

    // Unbekannter Benutzer: 404
    @Test
    void placeOrder_unknownUser_returns404() throws Exception {
        placeOrder(999999L)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    // Wird ein Artikel nach dem Hineinlegen nicht mehr angeboten, wird die Bestellung mit 409 abgelehnt
    @Test
    void placeOrder_withUnavailableItem_returns409() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);
        addItem(anna, "DISH", pommes.getId(), 1);

        pommes.setAvailable(false);
        dishRepo.saveAndFlush(pommes);

        placeOrder(anna.getId())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "'Pommes Frites' ist derzeit nicht verfügbar. Bitte entferne den Artikel aus dem Warenkorb"));

        // der Warenkorb bleibt unverändert erhalten und es gibt keine Bestellung
        mockMvc.perform(get("/api/users/{id}/cart", anna.getId()))
                .andExpect(jsonPath("$.items.length()").value(2));
        mockMvc.perform(get("/api/users/{id}/orders", anna.getId()))
                .andExpect(jsonPath("$.length()").value(0));
    }

    // Artikel aus zwei verschiedenen Restaurants können nicht gemeinsam bestellt werden
    @Test
    void placeOrder_withItemsFromTwoRestaurants_returns409() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);
        addItem(anna, "DISH", kernoelBurger.getId(), 1);

        placeOrder(anna.getId())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(get("/api/users/{id}/cart", anna.getId()))
                .andExpect(jsonPath("$.items.length()").value(2));
    }

    // ═════════════════════════════ E) Bestellungen ansehen ═════════════════════════════

    // Ein Benutzer ohne Bestellungen bekommt eine leere Liste (kein Fehler)
    @Test
    void getOrders_withoutOrders_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/users/{id}/orders", anna.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // Die Liste enthält nur eigene Bestellungen, die neueste steht oben
    @Test
    void getOrders_returnsOwnOrdersNewestFirst() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);
        placeOrder(anna.getId()).andExpect(status().isCreated());
        addItem(anna, "DISH", pommes.getId(), 1);
        placeOrder(anna.getId()).andExpect(status().isCreated());

        addItem(max, "DISH", pommes.getId(), 5);
        placeOrder(max.getId()).andExpect(status().isCreated());

        mockMvc.perform(get("/api/users/{id}/orders", anna.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].items[0].name").value("Pommes Frites"))
                .andExpect(jsonPath("$[1].items[0].name").value("Classic Cheeseburger"));
    }

    // Eine einzelne Bestellung kann über ihre ID abgerufen werden
    @Test
    void getOrder_returnsOrderById() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 2);
        long orderId = placeOrderAndGetId(anna.getId());

        mockMvc.perform(get("/api/users/{id}/orders/{orderId}", anna.getId(), orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId))
                .andExpect(jsonPath("$.status").value("RECEIVED"))
                .andExpect(jsonPath("$.items[0].name").value("Classic Cheeseburger"))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.totalPrice").value(17.8));
    }

    // Die Bestellung eines anderen Kunden ist nicht abrufbar: 404
    @Test
    void getOrder_ofOtherUser_returns404() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);
        long orderId = placeOrderAndGetId(anna.getId());

        mockMvc.perform(get("/api/users/{id}/orders/{orderId}", max.getId(), orderId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    // Unbekannte Bestellung bzw. unbekannter Benutzer: 404
    @Test
    void getOrder_unknownOrderOrUser_returns404() throws Exception {
        mockMvc.perform(get("/api/users/{id}/orders/{orderId}", anna.getId(), 999999L))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/users/{id}/orders/{orderId}", 999999L, 1L))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/users/{id}/orders", 999999L))
                .andExpect(status().isNotFound());
    }

    // ═════════════════════════════ F) Bestellung bleibt unverändert ═════════════════════════════

    // Ändert sich der Preis eines Gerichts nach der Bestellung, bleibt die Bestellung beim alten Preis
    @Test
    void order_keepsPriceAtOrderTime() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);
        long orderId = placeOrderAndGetId(anna.getId());

        cheeseburger.setPrice(new BigDecimal("12.00"));
        dishRepo.saveAndFlush(cheeseburger);

        mockMvc.perform(get("/api/users/{id}/orders/{orderId}", anna.getId(), orderId))
                .andExpect(jsonPath("$.items[0].unitPrice").value(8.9))
                .andExpect(jsonPath("$.totalPrice").value(8.9));
    }

    // Wird das Gericht danach von der Speisekarte gelöscht, bleibt die Bestellung vollständig erhalten
    @Test
    void order_survivesDeletingTheDish() throws Exception {
        addItem(anna, "DISH", cheeseburger.getId(), 1);
        long orderId = placeOrderAndGetId(anna.getId());

        dishRepo.deleteById(cheeseburger.getId());
        dishRepo.flush();

        mockMvc.perform(get("/api/users/{id}/orders/{orderId}", anna.getId(), orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Classic Cheeseburger"));
    }

    // ═════════════════════════════ Hilfsmethoden ═════════════════════════════

    private ResultActions placeOrder(Long userId) throws Exception {
        return placeOrder(userId, "{}");
    }

    private ResultActions placeOrder(Long userId, String body) throws Exception {
        return mockMvc.perform(post("/api/users/{id}/orders", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private long placeOrderAndGetId(Long userId) throws Exception {
        String json = placeOrder(userId)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    private ResultActions addItem(User user, String type, Long itemId, int quantity) throws Exception {
        return mockMvc.perform(post("/api/users/{id}/cart/items", user.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"" + type + "\",\"itemId\":" + itemId + ",\"quantity\":" + quantity + "}"));
    }

    private long addAndGetCartItemId(User user, String type, Long itemId, int quantity) throws Exception {
        String json = addItem(user, type, itemId, quantity)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.items[0].id")).longValue();
    }

    private ResultActions applyCoupon(Long userId, String code) throws Exception {
        return mockMvc.perform(put("/api/users/{id}/cart/coupon", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"" + code + "\"}"))
                .andExpect(status().isOk());
    }

    private User saveUser(String vorname, String email) {
        return userRepo.save(User.builder()
                .vorname(vorname).nachname("Test").email(email)
                .strasse("Hauptstraße").hausnummer("1").plz("4020").ort("Linz")
                .passwort("Passwort123").build());
    }

    private Restaurant saveRestaurant(String name) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(name);
        return restaurantRepo.save(restaurant);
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

    private Menu saveMenu(Restaurant restaurant, String name, String price) {
        Menu menu = new Menu();
        menu.setName(name);
        menu.setDescription(name + " (Test)");
        menu.setPrice(new BigDecimal(price));
        menu.setAvailable(true);
        menu.setRestaurant(restaurant);
        return menuRepo.save(menu);
    }

    private Coupon saveCoupon(String code, DiscountType type, String value) {
        Coupon coupon = new Coupon();
        coupon.setCode(code);
        coupon.setDiscountType(type);
        coupon.setDiscountValue(new BigDecimal(value));
        coupon.setActive(true);
        return couponRepo.save(coupon);
    }
}
