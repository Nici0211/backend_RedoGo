package at.htlkaindorf.backend_redogo.controller;

import at.htlkaindorf.backend_redogo.entity.Dish;
import at.htlkaindorf.backend_redogo.entity.Restaurant;
import at.htlkaindorf.backend_redogo.entity.User;
import at.htlkaindorf.backend_redogo.repository.DishRepository;
import at.htlkaindorf.backend_redogo.repository.RestaurantRepository;
import at.htlkaindorf.backend_redogo.repository.UserRepository;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * US12: Als Kunde möchte ich meine Kontodaten und Bestellungen einsehen können.
 * Black-Box-Tests: geprüft werden nur die HTTP-Aufrufe
 * GET /api/users/{id} (Kontodaten) und GET /api/users/{id}/orders (Bestellungen).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private RestaurantRepository restaurantRepo;

    @Autowired
    private DishRepository dishRepo;

    private User anna;
    private User max;

    private Dish cheeseburger;   // 8.90
    private Dish pommes;         // 3.50

    @BeforeEach
    void setUpMockData() {
        anna = userRepo.save(User.builder()
                .vorname("Anna").nachname("Muster").email("anna@muster.at").telefon("+43 664 1234567")
                .strasse("Hauptstraße").hausnummer("12").plz("4020").ort("Linz")
                .passwort("Sicher123").build());
        max = userRepo.save(User.builder()
                .vorname("Max").nachname("Mustermann").email("max@mustermann.at")
                .strasse("Bahnhofstraße").hausnummer("5").plz("1010").ort("Wien")
                .passwort("Passwort8").build());

        Restaurant linz = new Restaurant();
        linz.setName("RedoGo Linz Landstraße");
        linz = restaurantRepo.save(linz);

        cheeseburger = saveDish(linz, "Classic Cheeseburger", "8.90");
        pommes = saveDish(linz, "Pommes Frites", "3.50");
    }

    // ═════════════════════════════ A) Kontodaten ═════════════════════════════

    // Die eigenen Kontodaten werden vollständig geliefert
    @Test
    void getAccount_returnsOwnData() throws Exception {
        mockMvc.perform(get("/api/users/{id}", anna.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(anna.getId()))
                .andExpect(jsonPath("$.vorname").value("Anna"))
                .andExpect(jsonPath("$.nachname").value("Muster"))
                .andExpect(jsonPath("$.email").value("anna@muster.at"))
                .andExpect(jsonPath("$.telefon").value("+43 664 1234567"))
                .andExpect(jsonPath("$.strasse").value("Hauptstraße"))
                .andExpect(jsonPath("$.hausnummer").value("12"))
                .andExpect(jsonPath("$.plz").value("4020"))
                .andExpect(jsonPath("$.ort").value("Linz"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    // Das Passwort wird nie ausgeliefert
    @Test
    void getAccount_neverReturnsPassword() throws Exception {
        mockMvc.perform(get("/api/users/{id}", anna.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passwort").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    // Ein Benutzer ohne Telefonnummer wird ohne Fehler geliefert
    @Test
    void getAccount_withoutPhone_works() throws Exception {
        mockMvc.perform(get("/api/users/{id}", max.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vorname").value("Max"))
                .andExpect(jsonPath("$.telefon").doesNotExist());
    }

    // Jeder Benutzer sieht nur seine eigenen Daten
    @Test
    void getAccount_returnsDataOfRequestedUserOnly() throws Exception {
        mockMvc.perform(get("/api/users/{id}", max.getId()))
                .andExpect(jsonPath("$.email").value("max@mustermann.at"))
                .andExpect(jsonPath("$.ort").value("Wien"));
    }

    // Unbekannter Benutzer: 404 mit Fehlermeldung
    @Test
    void getAccount_unknownUser_returns404() throws Exception {
        mockMvc.perform(get("/api/users/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    // ═════════════════════════════ B) Bestellungen ═════════════════════════════

    // Ohne Bestellungen kommt eine leere Liste (kein Fehler)
    @Test
    void getOrders_withoutOrders_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/users/{id}/orders", anna.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // Eine aufgegebene Bestellung erscheint in der Liste - mit Restaurant, Status, Positionen und Preis
    @Test
    void getOrders_showsPlacedOrderWithDetails() throws Exception {
        addItem(anna, cheeseburger.getId(), 2);   // 17.80
        addItem(anna, pommes.getId(), 1);         //  3.50
        placeOrder(anna);

        mockMvc.perform(get("/api/users/{id}/orders", anna.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").isNotEmpty())
                .andExpect(jsonPath("$[0].restaurantName").value("RedoGo Linz Landstraße"))
                .andExpect(jsonPath("$[0].status").value("RECEIVED"))
                .andExpect(jsonPath("$[0].orderedAt").isNotEmpty())
                .andExpect(jsonPath("$[0].items.length()").value(2))
                .andExpect(jsonPath("$[0].items[0].name").value("Classic Cheeseburger"))
                .andExpect(jsonPath("$[0].items[0].quantity").value(2))
                .andExpect(jsonPath("$[0].items[1].name").value("Pommes Frites"))
                .andExpect(jsonPath("$[0].totalPrice").value(21.3));
    }

    // Mehrere Bestellungen: die neueste steht oben
    @Test
    void getOrders_newestFirst() throws Exception {
        addItem(anna, cheeseburger.getId(), 1);
        placeOrder(anna);
        addItem(anna, pommes.getId(), 1);
        placeOrder(anna);

        mockMvc.perform(get("/api/users/{id}/orders", anna.getId()))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].items[0].name").value("Pommes Frites"))
                .andExpect(jsonPath("$[1].items[0].name").value("Classic Cheeseburger"));
    }

    // Bestellungen anderer Kunden sind nicht in der eigenen Liste
    @Test
    void getOrders_containsOwnOrdersOnly() throws Exception {
        addItem(anna, cheeseburger.getId(), 1);
        placeOrder(anna);
        addItem(max, pommes.getId(), 4);
        placeOrder(max);

        mockMvc.perform(get("/api/users/{id}/orders", max.getId()))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(max.getId()))
                .andExpect(jsonPath("$[0].items[0].name").value("Pommes Frites"));
    }

    // Unbekannter Benutzer: 404
    @Test
    void getOrders_unknownUser_returns404() throws Exception {
        mockMvc.perform(get("/api/users/{id}/orders", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    // ═════════════════════════════ Hilfsmethoden ═════════════════════════════

    private ResultActions addItem(User user, Long dishId, int quantity) throws Exception {
        return mockMvc.perform(post("/api/users/{id}/cart/items", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"DISH\",\"itemId\":" + dishId + ",\"quantity\":" + quantity + "}"))
                .andExpect(status().isCreated());
    }

    private void placeOrder(User user) throws Exception {
        mockMvc.perform(post("/api/users/{id}/orders", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated());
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
}
