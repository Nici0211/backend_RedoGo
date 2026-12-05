package at.htlkaindorf.backend_redogo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import at.htlkaindorf.backend_redogo.dto.OrderDto;
import at.htlkaindorf.backend_redogo.dto.OrderItemDto;
import at.htlkaindorf.backend_redogo.entity.CartItem;
import at.htlkaindorf.backend_redogo.entity.Coupon;
import at.htlkaindorf.backend_redogo.entity.CustomerOrder;
import at.htlkaindorf.backend_redogo.entity.DiscountType;
import at.htlkaindorf.backend_redogo.entity.Dish;
import at.htlkaindorf.backend_redogo.entity.Location;
import at.htlkaindorf.backend_redogo.entity.Menu;
import at.htlkaindorf.backend_redogo.entity.OrderStatus;
import at.htlkaindorf.backend_redogo.entity.Restaurant;
import at.htlkaindorf.backend_redogo.entity.Role;
import at.htlkaindorf.backend_redogo.entity.ShoppingCart;
import at.htlkaindorf.backend_redogo.entity.User;
import at.htlkaindorf.backend_redogo.mapper.OrderMapper;
import at.htlkaindorf.backend_redogo.mapper.OrderMapperImpl;
import at.htlkaindorf.backend_redogo.repository.CustomerOrderRepository;
import at.htlkaindorf.backend_redogo.repository.ShoppingCartRepository;
import at.htlkaindorf.backend_redogo.repository.UserRepository;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.server.ResponseStatusException;

@ContextConfiguration(classes = {OrderService.class})
@DisabledInAotMode
@ExtendWith(SpringExtension.class)
class OrderServiceDiffblueTest {
    @MockitoBean
    private CustomerOrderRepository customerOrderRepository;

    @MockitoBean
    private OrderMapper orderMapper;

    @Autowired
    private OrderService orderService;

    @MockitoBean
    private ShoppingCartRepository shoppingCartRepository;

    @MockitoBean
    private UserRepository userRepository;

    /**
     * Test {@link OrderService#placeOrder(Long, String)}.
     *
     * <p>Method under test: {@link OrderService#placeOrder(Long, String)}
     */
    @Test
    @DisplayName("Test placeOrder(Long, String)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.placeOrder(Long, String)"})
    void testPlaceOrder() {
        // Arrange
        when(customerOrderRepository.saveAndFlush(Mockito.<CustomerOrder>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setRole(Role.USER);
        user.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon2);
        cart.setId(1L);
        cart.setItems(new ArrayList<>());
        cart.setUser(user);

        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(new Restaurant());
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setRole(Role.USER);
        owner.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setVorname("Bella");

        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(location);
        restaurant.setName("Bella");
        restaurant.setOwner(owner);

        Dish dish = new Dish();
        dish.setAvailable(true);
        dish.setDescription("The characteristics of someone or something");
        dish.setId(1L);
        dish.setName("Bella");
        dish.setPrice(new BigDecimal("2.3"));
        dish.setRestaurant(restaurant);

        Location location2 = new Location();
        location2.setDescription("The characteristics of someone or something");
        location2.setId(1L);
        location2.setPostalCode(1L);
        location2.setRestaurant(new Restaurant());
        location2.setStreetName("Bella");

        User owner2 = new User();
        owner2.setEmail("jane.doe@example.org");
        owner2.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setRole(Role.USER);
        owner2.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location2);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner2);

        Menu menu = new Menu();
        menu.setAvailable(true);
        menu.setDescription("The characteristics of someone or something");
        menu.setId(1L);
        menu.setName("Bella");
        menu.setPrice(new BigDecimal("2.3"));
        menu.setRestaurant(restaurant2);

        CartItem cartItem = new CartItem();
        cartItem.setCart(cart);
        cartItem.setDish(dish);
        cartItem.setId(1L);
        cartItem.setMenu(menu);
        cartItem.setQuantity(1);

        ArrayList<CartItem> items = new ArrayList<>();
        items.add(cartItem);

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("Hausnummer");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("Ort");
        user2.setPasswort("Passwort");
        user2.setPlz("Plz");
        user2.setRole(Role.USER);
        user2.setStrasse("Strasse");
        user2.setTelefon("Telefon");
        user2.setVorname("Bella");

        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setCoupon(coupon);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user2);
        Optional<ShoppingCart> ofResult = Optional.of(shoppingCart);
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        User user3 = new User();
        user3.setEmail("jane.doe@example.org");
        user3.setHausnummer("Hausnummer");
        user3.setId(1L);
        user3.setNachname("Bella");
        user3.setOrt("Ort");
        user3.setPasswort("Passwort");
        user3.setPlz("Plz");
        user3.setRole(Role.USER);
        user3.setStrasse("Strasse");
        user3.setTelefon("Telefon");
        user3.setVorname("Bella");
        Optional<User> ofResult2 = Optional.of(user3);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult2);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.placeOrder(1L, "Raw Note"));
        verify(shoppingCartRepository).findByUserId(1L);
        verify(customerOrderRepository).saveAndFlush(isA(CustomerOrder.class));
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#placeOrder(Long, String)}.
     *
     * <p>Method under test: {@link OrderService#placeOrder(Long, String)}
     */
    @Test
    @DisplayName("Test placeOrder(Long, String)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.placeOrder(Long, String)"})
    void testPlaceOrder2() {
        // Arrange
        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(new Restaurant());
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Hausnummer");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Ort");
        owner.setPasswort("Passwort");
        owner.setPlz("Plz");
        owner.setRole(Role.USER);
        owner.setStrasse("Strasse");
        owner.setTelefon("Telefon");
        owner.setVorname("Bella");

        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(location);
        restaurant.setName("Bella");
        restaurant.setOwner(owner);

        Location location2 = new Location();
        location2.setDescription("The characteristics of someone or something");
        location2.setId(1L);
        location2.setPostalCode(1L);
        location2.setRestaurant(restaurant);
        location2.setStreetName("Bella");

        User owner2 = new User();
        owner2.setEmail("jane.doe@example.org");
        owner2.setHausnummer("Hausnummer");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt("Ort");
        owner2.setPasswort("Passwort");
        owner2.setPlz("Plz");
        owner2.setRole(Role.USER);
        owner2.setStrasse("Strasse");
        owner2.setTelefon("Telefon");
        owner2.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location2);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner2);

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");

        CustomerOrder customerOrder = new CustomerOrder();
        customerOrder.setCouponCode("Coupon Code");
        customerOrder.setDiscountAmount(new BigDecimal("2.3"));
        customerOrder.setId(1L);
        customerOrder.setItems(new ArrayList<>());
        customerOrder.setNote("Note");
        customerOrder.setOrderedAt(LocalDate.of(1970, 1, 1).atStartOfDay());
        customerOrder.setRestaurant(restaurant2);
        customerOrder.setRestaurantName("Bella");
        customerOrder.setStatus(OrderStatus.RECEIVED);
        customerOrder.setSubtotal(new BigDecimal("2.3"));
        customerOrder.setTotalPrice(new BigDecimal("2.3"));
        customerOrder.setUser(user);
        when(customerOrderRepository.saveAndFlush(Mockito.<CustomerOrder>any()))
                .thenReturn(customerOrder);

        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setRole(Role.USER);
        user2.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon2);
        cart.setId(1L);
        cart.setItems(new ArrayList<>());
        cart.setUser(user2);

        Location location3 = new Location();
        location3.setDescription("The characteristics of someone or something");
        location3.setId(1L);
        location3.setPostalCode(1L);
        location3.setRestaurant(new Restaurant());
        location3.setStreetName("Bella");

        User owner3 = new User();
        owner3.setEmail("jane.doe@example.org");
        owner3.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setId(1L);
        owner3.setNachname("Bella");
        owner3.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setRole(Role.USER);
        owner3.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setVorname("Bella");

        Restaurant restaurant3 = new Restaurant();
        restaurant3.setId(1L);
        restaurant3.setLocation(location3);
        restaurant3.setName("Bella");
        restaurant3.setOwner(owner3);

        Dish dish = new Dish();
        dish.setAvailable(true);
        dish.setDescription("The characteristics of someone or something");
        dish.setId(1L);
        dish.setName("Bella");
        dish.setPrice(new BigDecimal("2.3"));
        dish.setRestaurant(restaurant3);

        Location location4 = new Location();
        location4.setDescription("The characteristics of someone or something");
        location4.setId(1L);
        location4.setPostalCode(1L);
        location4.setRestaurant(new Restaurant());
        location4.setStreetName("Bella");

        User owner4 = new User();
        owner4.setEmail("jane.doe@example.org");
        owner4.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setId(1L);
        owner4.setNachname("Bella");
        owner4.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setRole(Role.USER);
        owner4.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setVorname("Bella");

        Restaurant restaurant4 = new Restaurant();
        restaurant4.setId(1L);
        restaurant4.setLocation(location4);
        restaurant4.setName("Bella");
        restaurant4.setOwner(owner4);

        Menu menu = new Menu();
        menu.setAvailable(true);
        menu.setDescription("The characteristics of someone or something");
        menu.setId(1L);
        menu.setName("Bella");
        menu.setPrice(new BigDecimal("2.3"));
        menu.setRestaurant(restaurant4);

        CartItem cartItem = new CartItem();
        cartItem.setCart(cart);
        cartItem.setDish(dish);
        cartItem.setId(1L);
        cartItem.setMenu(menu);
        cartItem.setQuantity(1);

        ArrayList<CartItem> items = new ArrayList<>();
        items.add(cartItem);

        User user3 = new User();
        user3.setEmail("jane.doe@example.org");
        user3.setHausnummer("Hausnummer");
        user3.setId(1L);
        user3.setNachname("Bella");
        user3.setOrt("Ort");
        user3.setPasswort("Passwort");
        user3.setPlz("Plz");
        user3.setRole(Role.USER);
        user3.setStrasse("Strasse");
        user3.setTelefon("Telefon");
        user3.setVorname("Bella");

        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setCoupon(coupon);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user3);
        Optional<ShoppingCart> ofResult = Optional.of(shoppingCart);
        doThrow(new ResponseStatusException(HttpStatus.OK)).when(shoppingCartRepository).flush();
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        User user4 = new User();
        user4.setEmail("jane.doe@example.org");
        user4.setHausnummer("Hausnummer");
        user4.setId(1L);
        user4.setNachname("Bella");
        user4.setOrt("Ort");
        user4.setPasswort("Passwort");
        user4.setPlz("Plz");
        user4.setRole(Role.USER);
        user4.setStrasse("Strasse");
        user4.setTelefon("Telefon");
        user4.setVorname("Bella");
        Optional<User> ofResult2 = Optional.of(user4);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult2);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.placeOrder(1L, "Raw Note"));
        verify(shoppingCartRepository).findByUserId(1L);
        verify(shoppingCartRepository).flush();
        verify(customerOrderRepository).saveAndFlush(isA(CustomerOrder.class));
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#placeOrder(Long, String)}.
     *
     * <p>Method under test: {@link OrderService#placeOrder(Long, String)}
     */
    @Test
    @DisplayName("Test placeOrder(Long, String)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.placeOrder(Long, String)"})
    void testPlaceOrder3() {
        // Arrange
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");
        Optional<User> ofResult = Optional.of(user);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.placeOrder(1L, "Raw Note"));
        verify(shoppingCartRepository).findByUserId(1L);
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#placeOrder(Long, String)}.
     *
     * <p>Method under test: {@link OrderService#placeOrder(Long, String)}
     */
    @Test
    @DisplayName("Test placeOrder(Long, String)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.placeOrder(Long, String)"})
    void testPlaceOrder4() {
        // Arrange
        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(new Restaurant());
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Hausnummer");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Ort");
        owner.setPasswort("Passwort");
        owner.setPlz("Plz");
        owner.setRole(Role.USER);
        owner.setStrasse("Strasse");
        owner.setTelefon("Telefon");
        owner.setVorname("Bella");

        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(location);
        restaurant.setName("Bella");
        restaurant.setOwner(owner);

        Location location2 = new Location();
        location2.setDescription("The characteristics of someone or something");
        location2.setId(1L);
        location2.setPostalCode(1L);
        location2.setRestaurant(restaurant);
        location2.setStreetName("Bella");

        User owner2 = new User();
        owner2.setEmail("jane.doe@example.org");
        owner2.setHausnummer("Hausnummer");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt("Ort");
        owner2.setPasswort("Passwort");
        owner2.setPlz("Plz");
        owner2.setRole(Role.USER);
        owner2.setStrasse("Strasse");
        owner2.setTelefon("Telefon");
        owner2.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location2);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner2);

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");

        CustomerOrder customerOrder = new CustomerOrder();
        customerOrder.setCouponCode("Coupon Code");
        customerOrder.setDiscountAmount(new BigDecimal("2.3"));
        customerOrder.setId(1L);
        customerOrder.setItems(new ArrayList<>());
        customerOrder.setNote("Note");
        customerOrder.setOrderedAt(LocalDate.of(1970, 1, 1).atStartOfDay());
        customerOrder.setRestaurant(restaurant2);
        customerOrder.setRestaurantName("Bella");
        customerOrder.setStatus(OrderStatus.RECEIVED);
        customerOrder.setSubtotal(new BigDecimal("2.3"));
        customerOrder.setTotalPrice(new BigDecimal("2.3"));
        customerOrder.setUser(user);
        when(customerOrderRepository.saveAndFlush(Mockito.<CustomerOrder>any()))
                .thenReturn(customerOrder);

        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setRole(Role.USER);
        user2.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon2);
        cart.setId(1L);
        cart.setItems(new ArrayList<>());
        cart.setUser(user2);

        Location location3 = new Location();
        location3.setDescription("The characteristics of someone or something");
        location3.setId(1L);
        location3.setPostalCode(1L);
        location3.setRestaurant(new Restaurant());
        location3.setStreetName("Bella");

        User owner3 = new User();
        owner3.setEmail("jane.doe@example.org");
        owner3.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setId(1L);
        owner3.setNachname("Bella");
        owner3.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setRole(Role.USER);
        owner3.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setVorname("Bella");

        Restaurant restaurant3 = new Restaurant();
        restaurant3.setId(1L);
        restaurant3.setLocation(location3);
        restaurant3.setName("Bella");
        restaurant3.setOwner(owner3);

        Dish dish = new Dish();
        dish.setAvailable(true);
        dish.setDescription("The characteristics of someone or something");
        dish.setId(1L);
        dish.setName("Bella");
        dish.setPrice(new BigDecimal("2.3"));
        dish.setRestaurant(restaurant3);

        Location location4 = new Location();
        location4.setDescription("The characteristics of someone or something");
        location4.setId(1L);
        location4.setPostalCode(1L);
        location4.setRestaurant(new Restaurant());
        location4.setStreetName("Bella");

        User owner4 = new User();
        owner4.setEmail("jane.doe@example.org");
        owner4.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setId(1L);
        owner4.setNachname("Bella");
        owner4.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setRole(Role.USER);
        owner4.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setVorname("Bella");

        Restaurant restaurant4 = new Restaurant();
        restaurant4.setId(1L);
        restaurant4.setLocation(location4);
        restaurant4.setName("Bella");
        restaurant4.setOwner(owner4);

        Menu menu = new Menu();
        menu.setAvailable(true);
        menu.setDescription("The characteristics of someone or something");
        menu.setId(1L);
        menu.setName("Bella");
        menu.setPrice(new BigDecimal("2.3"));
        menu.setRestaurant(restaurant4);

        CartItem cartItem = new CartItem();
        cartItem.setCart(cart);
        cartItem.setDish(dish);
        cartItem.setId(1L);
        cartItem.setMenu(menu);
        cartItem.setQuantity(1);

        ArrayList<CartItem> items = new ArrayList<>();
        items.add(cartItem);

        User user3 = new User();
        user3.setEmail("jane.doe@example.org");
        user3.setHausnummer("Hausnummer");
        user3.setId(1L);
        user3.setNachname("Bella");
        user3.setOrt("Ort");
        user3.setPasswort("Passwort");
        user3.setPlz("Plz");
        user3.setRole(Role.USER);
        user3.setStrasse("Strasse");
        user3.setTelefon("Telefon");
        user3.setVorname("Bella");

        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setCoupon(coupon);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user3);
        Optional<ShoppingCart> ofResult = Optional.of(shoppingCart);
        doNothing().when(shoppingCartRepository).flush();
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        User user4 = new User();
        user4.setEmail("jane.doe@example.org");
        user4.setHausnummer("Hausnummer");
        user4.setId(1L);
        user4.setNachname("Bella");
        user4.setOrt("Ort");
        user4.setPasswort("Passwort");
        user4.setPlz("Plz");
        user4.setRole(Role.USER);
        user4.setStrasse("Strasse");
        user4.setTelefon("Telefon");
        user4.setVorname("Bella");
        Optional<User> ofResult2 = Optional.of(user4);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult2);
        LocalDateTime orderedAt = LocalDate.of(1970, 1, 1).atStartOfDay();
        ArrayList<OrderItemDto> items2 = new ArrayList<>();
        BigDecimal subtotal = new BigDecimal("2.3");
        BigDecimal discountAmount = new BigDecimal("2.3");

        OrderDto orderDto =
                new OrderDto(
                        1L,
                        1L,
                        1L,
                        "Bella",
                        OrderStatus.RECEIVED,
                        orderedAt,
                        "Note",
                        items2,
                        subtotal,
                        "Coupon Code",
                        discountAmount,
                        new BigDecimal("2.3"));
        when(orderMapper.toDto(Mockito.<CustomerOrder>any())).thenReturn(orderDto);

        // Act
        OrderDto actualPlaceOrderResult = orderService.placeOrder(1L, "Raw Note");

        // Assert
        verify(orderMapper).toDto(isA(CustomerOrder.class));
        verify(shoppingCartRepository).findByUserId(1L);
        verify(shoppingCartRepository).flush();
        verify(customerOrderRepository).saveAndFlush(isA(CustomerOrder.class));
        verify(userRepository).findById(1L);
        assertSame(orderDto, actualPlaceOrderResult);
    }

    /**
     * Test {@link OrderService#placeOrder(Long, String)}.
     *
     * <ul>
     *   <li>Given {@link Coupon} (default constructor) Active is {@code false}.
     *   <li>Then throw {@link ResponseStatusException}.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#placeOrder(Long, String)}
     */
    @Test
    @DisplayName(
            "Test placeOrder(Long, String); given Coupon (default constructor) Active is 'false'; then throw ResponseStatusException")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.placeOrder(Long, String)"})
    void testPlaceOrder_givenCouponActiveIsFalse_thenThrowResponseStatusException() {
        // Arrange
        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setRole(Role.USER);
        user.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon2);
        cart.setId(1L);
        cart.setItems(new ArrayList<>());
        cart.setUser(user);

        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(new Restaurant());
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setRole(Role.USER);
        owner.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setVorname("Bella");

        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(location);
        restaurant.setName("Bella");
        restaurant.setOwner(owner);

        Dish dish = new Dish();
        dish.setAvailable(true);
        dish.setDescription("The characteristics of someone or something");
        dish.setId(1L);
        dish.setName("Bella");
        dish.setPrice(new BigDecimal("2.3"));
        dish.setRestaurant(restaurant);

        Location location2 = new Location();
        location2.setDescription("The characteristics of someone or something");
        location2.setId(1L);
        location2.setPostalCode(1L);
        location2.setRestaurant(new Restaurant());
        location2.setStreetName("Bella");

        User owner2 = new User();
        owner2.setEmail("jane.doe@example.org");
        owner2.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setRole(Role.USER);
        owner2.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location2);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner2);

        Menu menu = new Menu();
        menu.setAvailable(true);
        menu.setDescription("The characteristics of someone or something");
        menu.setId(1L);
        menu.setName("Bella");
        menu.setPrice(new BigDecimal("2.3"));
        menu.setRestaurant(restaurant2);

        CartItem cartItem = new CartItem();
        cartItem.setCart(cart);
        cartItem.setDish(dish);
        cartItem.setId(1L);
        cartItem.setMenu(menu);
        cartItem.setQuantity(1);

        Coupon coupon3 = new Coupon();
        coupon3.setActive(false);
        coupon3.setCode("42");
        coupon3.setDiscountType(DiscountType.FIXED_AMOUNT);
        coupon3.setDiscountValue(new BigDecimal("2.3"));
        coupon3.setId(2L);
        coupon3.setValidUntil(LocalDate.of(1970, 1, 1));

        User user2 = new User();
        user2.setEmail("john.smith@example.org");
        user2.setHausnummer("Hausnummer");
        user2.setId(2L);
        user2.setNachname("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");
        user2.setOrt("Ort");
        user2.setPasswort("Passwort");
        user2.setPlz("Plz");
        user2.setRole(Role.ADMIN);
        user2.setStrasse("Strasse");
        user2.setTelefon("Telefon");
        user2.setVorname("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");

        ShoppingCart cart2 = new ShoppingCart();
        cart2.setCoupon(coupon3);
        cart2.setId(2L);
        cart2.setItems(new ArrayList<>());
        cart2.setUser(user2);

        Location location3 = new Location();
        location3.setDescription("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");
        location3.setId(2L);
        location3.setPostalCode(3L);
        location3.setRestaurant(new Restaurant());
        location3.setStreetName("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");

        User owner3 = new User();
        owner3.setEmail("john.smith@example.org");
        owner3.setHausnummer("Hausnummer");
        owner3.setId(2L);
        owner3.setNachname("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");
        owner3.setOrt("Ort");
        owner3.setPasswort("Passwort");
        owner3.setPlz("Plz");
        owner3.setRole(Role.ADMIN);
        owner3.setStrasse("Strasse");
        owner3.setTelefon("Telefon");
        owner3.setVorname("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");

        Restaurant restaurant3 = new Restaurant();
        restaurant3.setId(2L);
        restaurant3.setLocation(location3);
        restaurant3.setName("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");
        restaurant3.setOwner(owner3);

        Dish dish2 = new Dish();
        dish2.setAvailable(false);
        dish2.setDescription("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");
        dish2.setId(2L);
        dish2.setName("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");
        dish2.setPrice(new BigDecimal("2.3"));
        dish2.setRestaurant(restaurant3);

        Location location4 = new Location();
        location4.setDescription("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");
        location4.setId(2L);
        location4.setPostalCode(3L);
        location4.setRestaurant(new Restaurant());
        location4.setStreetName("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");

        User owner4 = new User();
        owner4.setEmail("john.smith@example.org");
        owner4.setHausnummer("Hausnummer");
        owner4.setId(2L);
        owner4.setNachname("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");
        owner4.setOrt("Ort");
        owner4.setPasswort("Passwort");
        owner4.setPlz("Plz");
        owner4.setRole(Role.ADMIN);
        owner4.setStrasse("Strasse");
        owner4.setTelefon("Telefon");
        owner4.setVorname("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");

        Restaurant restaurant4 = new Restaurant();
        restaurant4.setId(2L);
        restaurant4.setLocation(location4);
        restaurant4.setName("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");
        restaurant4.setOwner(owner4);

        Menu menu2 = new Menu();
        menu2.setAvailable(false);
        menu2.setDescription("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");
        menu2.setId(2L);
        menu2.setName("User {}: Bestellung {} bei '{}' aufgegeben ({} Positionen, {} EUR)");
        menu2.setPrice(new BigDecimal("2.3"));
        menu2.setRestaurant(restaurant4);

        CartItem cartItem2 = new CartItem();
        cartItem2.setCart(cart2);
        cartItem2.setDish(dish2);
        cartItem2.setId(2L);
        cartItem2.setMenu(menu2);
        cartItem2.setQuantity(3);

        ArrayList<CartItem> items = new ArrayList<>();
        items.add(cartItem2);
        items.add(cartItem);

        User user3 = new User();
        user3.setEmail("jane.doe@example.org");
        user3.setHausnummer("Hausnummer");
        user3.setId(1L);
        user3.setNachname("Bella");
        user3.setOrt("Ort");
        user3.setPasswort("Passwort");
        user3.setPlz("Plz");
        user3.setRole(Role.USER);
        user3.setStrasse("Strasse");
        user3.setTelefon("Telefon");
        user3.setVorname("Bella");

        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setCoupon(coupon);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user3);
        Optional<ShoppingCart> ofResult = Optional.of(shoppingCart);
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        User user4 = new User();
        user4.setEmail("jane.doe@example.org");
        user4.setHausnummer("Hausnummer");
        user4.setId(1L);
        user4.setNachname("Bella");
        user4.setOrt("Ort");
        user4.setPasswort("Passwort");
        user4.setPlz("Plz");
        user4.setRole(Role.USER);
        user4.setStrasse("Strasse");
        user4.setTelefon("Telefon");
        user4.setVorname("Bella");
        Optional<User> ofResult2 = Optional.of(user4);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult2);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.placeOrder(1L, "Raw Note"));
        verify(shoppingCartRepository).findByUserId(1L);
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#placeOrder(Long, String)}.
     *
     * <ul>
     *   <li>Given {@link Coupon} (default constructor) Code is empty string.
     *   <li>Then throw {@link ResponseStatusException}.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#placeOrder(Long, String)}
     */
    @Test
    @DisplayName(
            "Test placeOrder(Long, String); given Coupon (default constructor) Code is empty string; then throw ResponseStatusException")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.placeOrder(Long, String)"})
    void testPlaceOrder_givenCouponCodeIsEmptyString_thenThrowResponseStatusException() {
        // Arrange
        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setRole(Role.USER);
        user.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon2);
        cart.setId(1L);
        cart.setItems(new ArrayList<>());
        cart.setUser(user);

        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(new Restaurant());
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setRole(Role.USER);
        owner.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner.setVorname("Bella");

        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(location);
        restaurant.setName("Bella");
        restaurant.setOwner(owner);

        Dish dish = new Dish();
        dish.setAvailable(true);
        dish.setDescription("The characteristics of someone or something");
        dish.setId(1L);
        dish.setName("Bella");
        dish.setPrice(new BigDecimal("2.3"));
        dish.setRestaurant(restaurant);

        Location location2 = new Location();
        location2.setDescription("The characteristics of someone or something");
        location2.setId(1L);
        location2.setPostalCode(1L);
        location2.setRestaurant(new Restaurant());
        location2.setStreetName("Bella");

        User owner2 = new User();
        owner2.setEmail("jane.doe@example.org");
        owner2.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setRole(Role.USER);
        owner2.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner2.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location2);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner2);

        Menu menu = new Menu();
        menu.setAvailable(true);
        menu.setDescription("The characteristics of someone or something");
        menu.setId(1L);
        menu.setName("Bella");
        menu.setPrice(new BigDecimal("2.3"));
        menu.setRestaurant(restaurant2);

        CartItem cartItem = new CartItem();
        cartItem.setCart(cart);
        cartItem.setDish(dish);
        cartItem.setId(1L);
        cartItem.setMenu(menu);
        cartItem.setQuantity(1);

        Coupon coupon3 = new Coupon();
        coupon3.setActive(true);
        coupon3.setCode("");
        coupon3.setDiscountType(DiscountType.PERCENT);
        coupon3.setDiscountValue(new BigDecimal("2.3"));
        coupon3.setId(3L);
        coupon3.setValidUntil(LocalDate.of(1970, 1, 1));

        User user2 = new User();
        user2.setEmail("prof.einstein@example.org");
        user2.setHausnummer("42");
        user2.setId(3L);
        user2.setNachname("at.htlkaindorf.backend_redogo.entity.User");
        user2.setOrt("42");
        user2.setPasswort("42");
        user2.setPlz("42");
        user2.setRole(Role.USER);
        user2.setStrasse("42");
        user2.setTelefon("42");
        user2.setVorname("at.htlkaindorf.backend_redogo.entity.User");

        ShoppingCart cart2 = new ShoppingCart();
        cart2.setCoupon(coupon3);
        cart2.setId(3L);
        cart2.setItems(new ArrayList<>());
        cart2.setUser(user2);

        Location location3 = new Location();
        location3.setDescription("at.htlkaindorf.backend_redogo.entity.Location");
        location3.setId(3L);
        location3.setPostalCode(0L);
        location3.setRestaurant(new Restaurant());
        location3.setStreetName("at.htlkaindorf.backend_redogo.entity.Location");

        User owner3 = new User();
        owner3.setEmail("prof.einstein@example.org");
        owner3.setHausnummer("42");
        owner3.setId(3L);
        owner3.setNachname("at.htlkaindorf.backend_redogo.entity.User");
        owner3.setOrt("42");
        owner3.setPasswort("42");
        owner3.setPlz("42");
        owner3.setRole(Role.USER);
        owner3.setStrasse("42");
        owner3.setTelefon("42");
        owner3.setVorname("at.htlkaindorf.backend_redogo.entity.User");

        Restaurant restaurant3 = new Restaurant();
        restaurant3.setId(3L);
        restaurant3.setLocation(location3);
        restaurant3.setName("at.htlkaindorf.backend_redogo.entity.Restaurant");
        restaurant3.setOwner(owner3);

        Dish dish2 = new Dish();
        dish2.setAvailable(true);
        dish2.setDescription("at.htlkaindorf.backend_redogo.entity.Dish");
        dish2.setId(3L);
        dish2.setName("at.htlkaindorf.backend_redogo.entity.Dish");
        dish2.setPrice(new BigDecimal("2.3"));
        dish2.setRestaurant(restaurant3);

        Location location4 = new Location();
        location4.setDescription("at.htlkaindorf.backend_redogo.entity.Location");
        location4.setId(3L);
        location4.setPostalCode(0L);
        location4.setRestaurant(new Restaurant());
        location4.setStreetName("at.htlkaindorf.backend_redogo.entity.Location");

        User owner4 = new User();
        owner4.setEmail("prof.einstein@example.org");
        owner4.setHausnummer("42");
        owner4.setId(3L);
        owner4.setNachname("at.htlkaindorf.backend_redogo.entity.User");
        owner4.setOrt("42");
        owner4.setPasswort("42");
        owner4.setPlz("42");
        owner4.setRole(Role.USER);
        owner4.setStrasse("42");
        owner4.setTelefon("42");
        owner4.setVorname("at.htlkaindorf.backend_redogo.entity.User");

        Restaurant restaurant4 = new Restaurant();
        restaurant4.setId(3L);
        restaurant4.setLocation(location4);
        restaurant4.setName("at.htlkaindorf.backend_redogo.entity.Restaurant");
        restaurant4.setOwner(owner4);

        Menu menu2 = new Menu();
        menu2.setAvailable(true);
        menu2.setDescription("at.htlkaindorf.backend_redogo.entity.Menu");
        menu2.setId(3L);
        menu2.setName("at.htlkaindorf.backend_redogo.entity.Menu");
        menu2.setPrice(new BigDecimal("2.3"));
        menu2.setRestaurant(restaurant4);

        CartItem cartItem2 = new CartItem();
        cartItem2.setCart(cart2);
        cartItem2.setDish(dish2);
        cartItem2.setId(3L);
        cartItem2.setMenu(menu2);
        cartItem2.setQuantity(0);

        ArrayList<CartItem> items = new ArrayList<>();
        items.add(cartItem2);
        items.add(cartItem);

        User user3 = new User();
        user3.setEmail("jane.doe@example.org");
        user3.setHausnummer("Hausnummer");
        user3.setId(1L);
        user3.setNachname("Bella");
        user3.setOrt("Ort");
        user3.setPasswort("Passwort");
        user3.setPlz("Plz");
        user3.setRole(Role.USER);
        user3.setStrasse("Strasse");
        user3.setTelefon("Telefon");
        user3.setVorname("Bella");

        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setCoupon(coupon);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user3);
        Optional<ShoppingCart> ofResult = Optional.of(shoppingCart);

        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        User user4 = new User();
        user4.setEmail("jane.doe@example.org");
        user4.setHausnummer("Hausnummer");
        user4.setId(1L);
        user4.setNachname("Bella");
        user4.setOrt("Ort");
        user4.setPasswort("Passwort");
        user4.setPlz("Plz");
        user4.setRole(Role.USER);
        user4.setStrasse("Strasse");
        user4.setTelefon("Telefon");
        user4.setVorname("Bella");
        Optional<User> ofResult2 = Optional.of(user4);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.findById(Mockito.<Long>any())).thenReturn(ofResult2);
        CustomerOrderRepository orderRepo = mock(CustomerOrderRepository.class);

        OrderService orderService =
                new OrderService(orderRepo, cartRepo, userRepo, new OrderMapperImpl());

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.placeOrder(1L, "Raw Note"));
        verify(cartRepo).findByUserId(1L);
        verify(userRepo).findById(1L);
    }

    /**
     * Test {@link OrderService#placeOrder(Long, String)}.
     *
     * <ul>
     *   <li>Given {@link Coupon} (default constructor) ValidUntil is now.
     *   <li>When {@code Raw Note}.
     *   <li>Then calls {@link OrderMapper#toDto(CustomerOrder)}.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#placeOrder(Long, String)}
     */
    @Test
    @DisplayName(
            "Test placeOrder(Long, String); given Coupon (default constructor) ValidUntil is now; when 'Raw Note'; then calls toDto(CustomerOrder)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.placeOrder(Long, String)"})
    void testPlaceOrder_givenCouponValidUntilIsNow_whenRawNote_thenCallsToDto() {
        // Arrange
        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(new Restaurant());
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Hausnummer");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Ort");
        owner.setPasswort("Passwort");
        owner.setPlz("Plz");
        owner.setRole(Role.USER);
        owner.setStrasse("Strasse");
        owner.setTelefon("Telefon");
        owner.setVorname("Bella");

        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(location);
        restaurant.setName("Bella");
        restaurant.setOwner(owner);

        Location location2 = new Location();
        location2.setDescription("The characteristics of someone or something");
        location2.setId(1L);
        location2.setPostalCode(1L);
        location2.setRestaurant(restaurant);
        location2.setStreetName("Bella");

        User owner2 = new User();
        owner2.setEmail("jane.doe@example.org");
        owner2.setHausnummer("Hausnummer");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt("Ort");
        owner2.setPasswort("Passwort");
        owner2.setPlz("Plz");
        owner2.setRole(Role.USER);
        owner2.setStrasse("Strasse");
        owner2.setTelefon("Telefon");
        owner2.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location2);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner2);

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");

        CustomerOrder customerOrder = new CustomerOrder();
        customerOrder.setCouponCode("Coupon Code");
        customerOrder.setDiscountAmount(new BigDecimal("2.3"));
        customerOrder.setId(1L);
        customerOrder.setItems(new ArrayList<>());
        customerOrder.setNote("Note");
        customerOrder.setOrderedAt(LocalDate.of(1970, 1, 1).atStartOfDay());
        customerOrder.setRestaurant(restaurant2);
        customerOrder.setRestaurantName("Bella");
        customerOrder.setStatus(OrderStatus.RECEIVED);
        customerOrder.setSubtotal(new BigDecimal("2.3"));
        customerOrder.setTotalPrice(new BigDecimal("2.3"));
        customerOrder.setUser(user);
        when(customerOrderRepository.saveAndFlush(Mockito.<CustomerOrder>any()))
                .thenReturn(customerOrder);

        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.now());

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setRole(Role.USER);
        user2.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon2);
        cart.setId(1L);
        cart.setItems(new ArrayList<>());
        cart.setUser(user2);

        Location location3 = new Location();
        location3.setDescription("The characteristics of someone or something");
        location3.setId(1L);
        location3.setPostalCode(1L);
        location3.setRestaurant(new Restaurant());
        location3.setStreetName("Bella");

        User owner3 = new User();
        owner3.setEmail("jane.doe@example.org");
        owner3.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setId(1L);
        owner3.setNachname("Bella");
        owner3.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setRole(Role.USER);
        owner3.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setVorname("Bella");

        Restaurant restaurant3 = new Restaurant();
        restaurant3.setId(1L);
        restaurant3.setLocation(location3);
        restaurant3.setName("Bella");
        restaurant3.setOwner(owner3);

        Dish dish = new Dish();
        dish.setAvailable(true);
        dish.setDescription("The characteristics of someone or something");
        dish.setId(1L);
        dish.setName("Bella");
        dish.setPrice(new BigDecimal("2.3"));
        dish.setRestaurant(restaurant3);

        Location location4 = new Location();
        location4.setDescription("The characteristics of someone or something");
        location4.setId(1L);
        location4.setPostalCode(1L);
        location4.setRestaurant(new Restaurant());
        location4.setStreetName("Bella");

        User owner4 = new User();
        owner4.setEmail("jane.doe@example.org");
        owner4.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setId(1L);
        owner4.setNachname("Bella");
        owner4.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setRole(Role.USER);
        owner4.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setVorname("Bella");

        Restaurant restaurant4 = new Restaurant();
        restaurant4.setId(1L);
        restaurant4.setLocation(location4);
        restaurant4.setName("Bella");
        restaurant4.setOwner(owner4);

        Menu menu = new Menu();
        menu.setAvailable(true);
        menu.setDescription("The characteristics of someone or something");
        menu.setId(1L);
        menu.setName("Bella");
        menu.setPrice(new BigDecimal("2.3"));
        menu.setRestaurant(restaurant4);

        CartItem cartItem = new CartItem();
        cartItem.setCart(cart);
        cartItem.setDish(dish);
        cartItem.setId(1L);
        cartItem.setMenu(menu);
        cartItem.setQuantity(1);

        ArrayList<CartItem> items = new ArrayList<>();
        items.add(cartItem);

        User user3 = new User();
        user3.setEmail("jane.doe@example.org");
        user3.setHausnummer("Hausnummer");
        user3.setId(1L);
        user3.setNachname("Bella");
        user3.setOrt("Ort");
        user3.setPasswort("Passwort");
        user3.setPlz("Plz");
        user3.setRole(Role.USER);
        user3.setStrasse("Strasse");
        user3.setTelefon("Telefon");
        user3.setVorname("Bella");

        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setCoupon(coupon);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user3);
        Optional<ShoppingCart> ofResult = Optional.of(shoppingCart);
        doNothing().when(shoppingCartRepository).flush();
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        User user4 = new User();
        user4.setEmail("jane.doe@example.org");
        user4.setHausnummer("Hausnummer");
        user4.setId(1L);
        user4.setNachname("Bella");
        user4.setOrt("Ort");
        user4.setPasswort("Passwort");
        user4.setPlz("Plz");
        user4.setRole(Role.USER);
        user4.setStrasse("Strasse");
        user4.setTelefon("Telefon");
        user4.setVorname("Bella");
        Optional<User> ofResult2 = Optional.of(user4);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult2);
        when(orderMapper.toDto(Mockito.<CustomerOrder>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.placeOrder(1L, "Raw Note"));
        verify(orderMapper).toDto(isA(CustomerOrder.class));
        verify(shoppingCartRepository).findByUserId(1L);
        verify(shoppingCartRepository).flush();
        verify(customerOrderRepository).saveAndFlush(isA(CustomerOrder.class));
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#placeOrder(Long, String)}.
     *
     * <ul>
     *   <li>Given {@link CustomerOrderRepository}.
     *   <li>Then throw {@link ResponseStatusException}.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#placeOrder(Long, String)}
     */
    @Test
    @DisplayName(
            "Test placeOrder(Long, String); given CustomerOrderRepository; then throw ResponseStatusException")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.placeOrder(Long, String)"})
    void testPlaceOrder_givenCustomerOrderRepository_thenThrowResponseStatusException() {
        // Arrange
        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");

        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setCoupon(coupon);
        shoppingCart.setId(1L);
        shoppingCart.setItems(new ArrayList<>());
        shoppingCart.setUser(user);
        Optional<ShoppingCart> ofResult = Optional.of(shoppingCart);
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("Hausnummer");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("Ort");
        user2.setPasswort("Passwort");
        user2.setPlz("Plz");
        user2.setRole(Role.USER);
        user2.setStrasse("Strasse");
        user2.setTelefon("Telefon");
        user2.setVorname("Bella");
        Optional<User> ofResult2 = Optional.of(user2);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult2);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.placeOrder(1L, "Raw Note"));
        verify(shoppingCartRepository).findByUserId(1L);
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#placeOrder(Long, String)}.
     *
     * <ul>
     *   <li>Given {@link ShoppingCartRepository}.
     *   <li>Then throw {@link ResponseStatusException}.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#placeOrder(Long, String)}
     */
    @Test
    @DisplayName(
            "Test placeOrder(Long, String); given ShoppingCartRepository; then throw ResponseStatusException")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.placeOrder(Long, String)"})
    void testPlaceOrder_givenShoppingCartRepository_thenThrowResponseStatusException() {
        // Arrange
        when(userRepository.findById(Mockito.<Long>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.placeOrder(1L, "Raw Note"));
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#placeOrder(Long, String)}.
     *
     * <ul>
     *   <li>Then calls {@link OrderMapper#toDto(CustomerOrder)}.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#placeOrder(Long, String)}
     */
    @Test
    @DisplayName("Test placeOrder(Long, String); then calls toDto(CustomerOrder)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.placeOrder(Long, String)"})
    void testPlaceOrder_thenCallsToDto() {
        // Arrange
        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(new Restaurant());
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Hausnummer");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Ort");
        owner.setPasswort("Passwort");
        owner.setPlz("Plz");
        owner.setRole(Role.USER);
        owner.setStrasse("Strasse");
        owner.setTelefon("Telefon");
        owner.setVorname("Bella");

        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(location);
        restaurant.setName("Bella");
        restaurant.setOwner(owner);

        Location location2 = new Location();
        location2.setDescription("The characteristics of someone or something");
        location2.setId(1L);
        location2.setPostalCode(1L);
        location2.setRestaurant(restaurant);
        location2.setStreetName("Bella");

        User owner2 = new User();
        owner2.setEmail("jane.doe@example.org");
        owner2.setHausnummer("Hausnummer");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt("Ort");
        owner2.setPasswort("Passwort");
        owner2.setPlz("Plz");
        owner2.setRole(Role.USER);
        owner2.setStrasse("Strasse");
        owner2.setTelefon("Telefon");
        owner2.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location2);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner2);

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");

        CustomerOrder customerOrder = new CustomerOrder();
        customerOrder.setCouponCode("Coupon Code");
        customerOrder.setDiscountAmount(new BigDecimal("2.3"));
        customerOrder.setId(1L);
        customerOrder.setItems(new ArrayList<>());
        customerOrder.setNote("Note");
        customerOrder.setOrderedAt(LocalDate.of(1970, 1, 1).atStartOfDay());
        customerOrder.setRestaurant(restaurant2);
        customerOrder.setRestaurantName("Bella");
        customerOrder.setStatus(OrderStatus.RECEIVED);
        customerOrder.setSubtotal(new BigDecimal("2.3"));
        customerOrder.setTotalPrice(new BigDecimal("2.3"));
        customerOrder.setUser(user);
        when(customerOrderRepository.saveAndFlush(Mockito.<CustomerOrder>any()))
                .thenReturn(customerOrder);

        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setRole(Role.USER);
        user2.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon2);
        cart.setId(1L);
        cart.setItems(new ArrayList<>());
        cart.setUser(user2);

        Location location3 = new Location();
        location3.setDescription("The characteristics of someone or something");
        location3.setId(1L);
        location3.setPostalCode(1L);
        location3.setRestaurant(new Restaurant());
        location3.setStreetName("Bella");

        User owner3 = new User();
        owner3.setEmail("jane.doe@example.org");
        owner3.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setId(1L);
        owner3.setNachname("Bella");
        owner3.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setRole(Role.USER);
        owner3.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setVorname("Bella");

        Restaurant restaurant3 = new Restaurant();
        restaurant3.setId(1L);
        restaurant3.setLocation(location3);
        restaurant3.setName("Bella");
        restaurant3.setOwner(owner3);

        Dish dish = new Dish();
        dish.setAvailable(true);
        dish.setDescription("The characteristics of someone or something");
        dish.setId(1L);
        dish.setName("Bella");
        dish.setPrice(new BigDecimal("2.3"));
        dish.setRestaurant(restaurant3);

        Location location4 = new Location();
        location4.setDescription("The characteristics of someone or something");
        location4.setId(1L);
        location4.setPostalCode(1L);
        location4.setRestaurant(new Restaurant());
        location4.setStreetName("Bella");

        User owner4 = new User();
        owner4.setEmail("jane.doe@example.org");
        owner4.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setId(1L);
        owner4.setNachname("Bella");
        owner4.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setRole(Role.USER);
        owner4.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setVorname("Bella");

        Restaurant restaurant4 = new Restaurant();
        restaurant4.setId(1L);
        restaurant4.setLocation(location4);
        restaurant4.setName("Bella");
        restaurant4.setOwner(owner4);

        Menu menu = new Menu();
        menu.setAvailable(true);
        menu.setDescription("The characteristics of someone or something");
        menu.setId(1L);
        menu.setName("Bella");
        menu.setPrice(new BigDecimal("2.3"));
        menu.setRestaurant(restaurant4);

        CartItem cartItem = new CartItem();
        cartItem.setCart(cart);
        cartItem.setDish(dish);
        cartItem.setId(1L);
        cartItem.setMenu(menu);
        cartItem.setQuantity(1);

        ArrayList<CartItem> items = new ArrayList<>();
        items.add(cartItem);

        User user3 = new User();
        user3.setEmail("jane.doe@example.org");
        user3.setHausnummer("Hausnummer");
        user3.setId(1L);
        user3.setNachname("Bella");
        user3.setOrt("Ort");
        user3.setPasswort("Passwort");
        user3.setPlz("Plz");
        user3.setRole(Role.USER);
        user3.setStrasse("Strasse");
        user3.setTelefon("Telefon");
        user3.setVorname("Bella");

        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setCoupon(coupon);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user3);
        Optional<ShoppingCart> ofResult = Optional.of(shoppingCart);
        doNothing().when(shoppingCartRepository).flush();
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        User user4 = new User();
        user4.setEmail("jane.doe@example.org");
        user4.setHausnummer("Hausnummer");
        user4.setId(1L);
        user4.setNachname("Bella");
        user4.setOrt("Ort");
        user4.setPasswort("Passwort");
        user4.setPlz("Plz");
        user4.setRole(Role.USER);
        user4.setStrasse("Strasse");
        user4.setTelefon("Telefon");
        user4.setVorname("Bella");
        Optional<User> ofResult2 = Optional.of(user4);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult2);
        when(orderMapper.toDto(Mockito.<CustomerOrder>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.placeOrder(1L, "Raw Note"));
        verify(orderMapper).toDto(isA(CustomerOrder.class));
        verify(shoppingCartRepository).findByUserId(1L);
        verify(shoppingCartRepository).flush();
        verify(customerOrderRepository).saveAndFlush(isA(CustomerOrder.class));
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#placeOrder(Long, String)}.
     *
     * <ul>
     *   <li>Then return restaurantName is {@code Bella}.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#placeOrder(Long, String)}
     */
    @Test
    @DisplayName("Test placeOrder(Long, String); then return restaurantName is 'Bella'")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.placeOrder(Long, String)"})
    void testPlaceOrder_thenReturnRestaurantNameIsBella() {
        // Arrange
        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(new Restaurant());
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Hausnummer");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Ort");
        owner.setPasswort("Passwort");
        owner.setPlz("Plz");
        owner.setRole(Role.USER);
        owner.setStrasse("Strasse");
        owner.setTelefon("Telefon");
        owner.setVorname("Bella");

        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(location);
        restaurant.setName("Bella");
        restaurant.setOwner(owner);

        Location location2 = new Location();
        location2.setDescription("The characteristics of someone or something");
        location2.setId(1L);
        location2.setPostalCode(1L);
        location2.setRestaurant(restaurant);
        location2.setStreetName("Bella");

        User owner2 = new User();
        owner2.setEmail("jane.doe@example.org");
        owner2.setHausnummer("Hausnummer");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt("Ort");
        owner2.setPasswort("Passwort");
        owner2.setPlz("Plz");
        owner2.setRole(Role.USER);
        owner2.setStrasse("Strasse");
        owner2.setTelefon("Telefon");
        owner2.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location2);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner2);

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");

        CustomerOrder customerOrder = new CustomerOrder();
        customerOrder.setCouponCode("Coupon Code");
        customerOrder.setDiscountAmount(new BigDecimal("2.3"));
        customerOrder.setId(1L);
        customerOrder.setItems(new ArrayList<>());
        customerOrder.setNote("Note");

        LocalDate ofResult = LocalDate.of(1970, 1, 1);
        customerOrder.setOrderedAt(ofResult.atStartOfDay());
        customerOrder.setRestaurant(restaurant2);
        customerOrder.setRestaurantName("Bella");
        customerOrder.setStatus(OrderStatus.RECEIVED);
        customerOrder.setSubtotal(new BigDecimal("2.3"));
        customerOrder.setTotalPrice(new BigDecimal("2.3"));
        customerOrder.setUser(user);

        CustomerOrderRepository orderRepo = mock(CustomerOrderRepository.class);
        when(orderRepo.saveAndFlush(Mockito.<CustomerOrder>any())).thenReturn(customerOrder);

        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setRole(Role.USER);
        user2.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        user2.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon2);
        cart.setId(1L);
        cart.setItems(new ArrayList<>());
        cart.setUser(user2);

        Location location3 = new Location();
        location3.setDescription("The characteristics of someone or something");
        location3.setId(1L);
        location3.setPostalCode(1L);
        location3.setRestaurant(new Restaurant());
        location3.setStreetName("Bella");

        User owner3 = new User();
        owner3.setEmail("jane.doe@example.org");
        owner3.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setId(1L);
        owner3.setNachname("Bella");
        owner3.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setRole(Role.USER);
        owner3.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner3.setVorname("Bella");

        Restaurant restaurant3 = new Restaurant();
        restaurant3.setId(1L);
        restaurant3.setLocation(location3);
        restaurant3.setName("Bella");
        restaurant3.setOwner(owner3);

        Dish dish = new Dish();
        dish.setAvailable(true);
        dish.setDescription("The characteristics of someone or something");
        dish.setId(1L);
        dish.setName("Bella");
        dish.setPrice(new BigDecimal("2.3"));
        dish.setRestaurant(restaurant3);

        Location location4 = new Location();
        location4.setDescription("The characteristics of someone or something");
        location4.setId(1L);
        location4.setPostalCode(1L);
        location4.setRestaurant(new Restaurant());
        location4.setStreetName("Bella");

        User owner4 = new User();
        owner4.setEmail("jane.doe@example.org");
        owner4.setHausnummer("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setId(1L);
        owner4.setNachname("Bella");
        owner4.setOrt("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setPasswort("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setPlz("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setRole(Role.USER);
        owner4.setStrasse("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setTelefon("Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du bestellst");
        owner4.setVorname("Bella");

        Restaurant restaurant4 = new Restaurant();
        restaurant4.setId(1L);
        restaurant4.setLocation(location4);
        restaurant4.setName("Bella");
        restaurant4.setOwner(owner4);

        Menu menu = new Menu();
        menu.setAvailable(true);
        menu.setDescription("The characteristics of someone or something");
        menu.setId(1L);
        menu.setName("Bella");
        menu.setPrice(new BigDecimal("2.3"));
        menu.setRestaurant(restaurant4);

        CartItem cartItem = new CartItem();
        cartItem.setCart(cart);
        cartItem.setDish(dish);
        cartItem.setId(1L);
        cartItem.setMenu(menu);
        cartItem.setQuantity(1);

        ArrayList<CartItem> items = new ArrayList<>();
        items.add(cartItem);

        User user3 = new User();
        user3.setEmail("jane.doe@example.org");
        user3.setHausnummer("Hausnummer");
        user3.setId(1L);
        user3.setNachname("Bella");
        user3.setOrt("Ort");
        user3.setPasswort("Passwort");
        user3.setPlz("Plz");
        user3.setRole(Role.USER);
        user3.setStrasse("Strasse");
        user3.setTelefon("Telefon");
        user3.setVorname("Bella");

        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setCoupon(coupon);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user3);
        Optional<ShoppingCart> ofResult2 = Optional.of(shoppingCart);

        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        doNothing().when(cartRepo).flush();
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(ofResult2);

        User user4 = new User();
        user4.setEmail("jane.doe@example.org");
        user4.setHausnummer("Hausnummer");
        user4.setId(1L);
        user4.setNachname("Bella");
        user4.setOrt("Ort");
        user4.setPasswort("Passwort");
        user4.setPlz("Plz");
        user4.setRole(Role.USER);
        user4.setStrasse("Strasse");
        user4.setTelefon("Telefon");
        user4.setVorname("Bella");
        Optional<User> ofResult3 = Optional.of(user4);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.findById(Mockito.<Long>any())).thenReturn(ofResult3);

        OrderService orderService =
                new OrderService(orderRepo, cartRepo, userRepo, new OrderMapperImpl());

        // Act
        OrderDto actualPlaceOrderResult = orderService.placeOrder(1L, "Raw Note");

        // Assert
        verify(cartRepo).findByUserId(1L);
        verify(cartRepo).flush();
        verify(orderRepo).saveAndFlush(isA(CustomerOrder.class));
        verify(userRepo).findById(1L);
        assertEquals("Bella", actualPlaceOrderResult.restaurantName());
        assertEquals("Coupon Code", actualPlaceOrderResult.couponCode());
        assertEquals("Note", actualPlaceOrderResult.note());
        assertEquals(1L, actualPlaceOrderResult.id().longValue());
        assertEquals(1L, actualPlaceOrderResult.restaurantId().longValue());
        assertEquals(1L, actualPlaceOrderResult.userId().longValue());
        assertEquals(OrderStatus.RECEIVED, actualPlaceOrderResult.status());
        assertTrue(actualPlaceOrderResult.items().isEmpty());
        BigDecimal expectedDiscountAmountResult = new BigDecimal("2.3");
        assertEquals(expectedDiscountAmountResult, actualPlaceOrderResult.discountAmount());
        BigDecimal expectedSubtotalResult = new BigDecimal("2.3");
        assertEquals(expectedSubtotalResult, actualPlaceOrderResult.subtotal());
        BigDecimal expectedTotalPriceResult = new BigDecimal("2.3");
        assertEquals(expectedTotalPriceResult, actualPlaceOrderResult.totalPrice());
        assertSame(ofResult, actualPlaceOrderResult.orderedAt().toLocalDate());
    }

    /**
     * Test {@link OrderService#placeOrder(Long, String)}.
     *
     * <ul>
     *   <li>When space.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#placeOrder(Long, String)}
     */
    @Test
    @DisplayName("Test placeOrder(Long, String); when space")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.placeOrder(Long, String)"})
    void testPlaceOrder_whenSpace() {
        // Arrange
        CustomerOrderRepository orderRepo = mock(CustomerOrderRepository.class);
        when(orderRepo.saveAndFlush(Mockito.<CustomerOrder>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon2);
        cart.setId(1L);
        cart.setItems(new ArrayList<>());
        cart.setUser(user);

        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(new Restaurant());
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Hausnummer");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Ort");
        owner.setPasswort("Passwort");
        owner.setPlz("Plz");
        owner.setRole(Role.USER);
        owner.setStrasse("Strasse");
        owner.setTelefon("Telefon");
        owner.setVorname("Bella");

        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(location);
        restaurant.setName("Bella");
        restaurant.setOwner(owner);

        Dish dish = new Dish();
        dish.setAvailable(true);
        dish.setDescription("The characteristics of someone or something");
        dish.setId(1L);
        dish.setName("Bella");
        dish.setPrice(new BigDecimal("2.3"));
        dish.setRestaurant(restaurant);

        Location location2 = new Location();
        location2.setDescription("The characteristics of someone or something");
        location2.setId(1L);
        location2.setPostalCode(1L);
        location2.setRestaurant(new Restaurant());
        location2.setStreetName("Bella");

        User owner2 = new User();
        owner2.setEmail("jane.doe@example.org");
        owner2.setHausnummer("Hausnummer");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt("Ort");
        owner2.setPasswort("Passwort");
        owner2.setPlz("Plz");
        owner2.setRole(Role.USER);
        owner2.setStrasse("Strasse");
        owner2.setTelefon("Telefon");
        owner2.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location2);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner2);

        Menu menu = new Menu();
        menu.setAvailable(true);
        menu.setDescription("The characteristics of someone or something");
        menu.setId(1L);
        menu.setName("Bella");
        menu.setPrice(new BigDecimal("2.3"));
        menu.setRestaurant(restaurant2);

        CartItem cartItem = new CartItem();
        cartItem.setCart(cart);
        cartItem.setDish(dish);
        cartItem.setId(1L);
        cartItem.setMenu(menu);
        cartItem.setQuantity(1);

        ArrayList<CartItem> items = new ArrayList<>();
        items.add(cartItem);

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("Hausnummer");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("Ort");
        user2.setPasswort("Passwort");
        user2.setPlz("Plz");
        user2.setRole(Role.USER);
        user2.setStrasse("Strasse");
        user2.setTelefon("Telefon");
        user2.setVorname("Bella");

        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setCoupon(coupon);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user2);
        Optional<ShoppingCart> ofResult = Optional.of(shoppingCart);

        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        User user3 = new User();
        user3.setEmail("jane.doe@example.org");
        user3.setHausnummer("Hausnummer");
        user3.setId(1L);
        user3.setNachname("Bella");
        user3.setOrt("Ort");
        user3.setPasswort("Passwort");
        user3.setPlz("Plz");
        user3.setRole(Role.USER);
        user3.setStrasse("Strasse");
        user3.setTelefon("Telefon");
        user3.setVorname("Bella");
        Optional<User> ofResult2 = Optional.of(user3);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.findById(Mockito.<Long>any())).thenReturn(ofResult2);

        OrderService orderService =
                new OrderService(orderRepo, cartRepo, userRepo, new OrderMapperImpl());

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.placeOrder(1L, " "));
        verify(cartRepo).findByUserId(1L);
        verify(orderRepo).saveAndFlush(isA(CustomerOrder.class));
        verify(userRepo).findById(1L);
    }

    /**
     * Test {@link OrderService#getOrders(Long)}.
     *
     * <p>Method under test: {@link OrderService#getOrders(Long)}
     */
    @Test
    @DisplayName("Test getOrders(Long)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"List OrderService.getOrders(Long)"})
    void testGetOrders() {
        // Arrange
        when(customerOrderRepository.findByUserIdOrderByOrderedAtDescIdDesc(Mockito.<Long>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");
        Optional<User> ofResult = Optional.of(user);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.getOrders(1L));
        verify(customerOrderRepository).findByUserIdOrderByOrderedAtDescIdDesc(1L);
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#getOrders(Long)}.
     *
     * <ul>
     *   <li>Given {@link CustomerOrderRepository}.
     *   <li>Then throw {@link ResponseStatusException}.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#getOrders(Long)}
     */
    @Test
    @DisplayName(
            "Test getOrders(Long); given CustomerOrderRepository; then throw ResponseStatusException")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"List OrderService.getOrders(Long)"})
    void testGetOrders_givenCustomerOrderRepository_thenThrowResponseStatusException() {
        // Arrange
        when(userRepository.findById(Mockito.<Long>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.getOrders(1L));
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#getOrders(Long)}.
     *
     * <ul>
     *   <li>Given {@link OrderMapper}.
     *   <li>Then return Empty.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#getOrders(Long)}
     */
    @Test
    @DisplayName("Test getOrders(Long); given OrderMapper; then return Empty")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"List OrderService.getOrders(Long)"})
    void testGetOrders_givenOrderMapper_thenReturnEmpty() {
        // Arrange
        when(customerOrderRepository.findByUserIdOrderByOrderedAtDescIdDesc(Mockito.<Long>any()))
                .thenReturn(new ArrayList<>());

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");
        Optional<User> ofResult = Optional.of(user);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act
        List<OrderDto> actualOrders = orderService.getOrders(1L);

        // Assert
        verify(customerOrderRepository).findByUserIdOrderByOrderedAtDescIdDesc(1L);
        verify(userRepository).findById(1L);
        assertTrue(actualOrders.isEmpty());
    }

    /**
     * Test {@link OrderService#getOrders(Long)}.
     *
     * <ul>
     *   <li>Given {@link Restaurant#Restaurant()} Id is one.
     *   <li>Then return size is one.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#getOrders(Long)}
     */
    @Test
    @DisplayName("Test getOrders(Long); given Restaurant() Id is one; then return size is one")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"List OrderService.getOrders(Long)"})
    void testGetOrders_givenRestaurantIdIsOne_thenReturnSizeIsOne() {
        // Arrange
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(new Location());
        restaurant.setName("Bella");
        restaurant.setOwner(new User());

        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(restaurant);
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Hausnummer");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Ort");
        owner.setPasswort("Passwort");
        owner.setPlz("Plz");
        owner.setRole(Role.USER);
        owner.setStrasse("Strasse");
        owner.setTelefon("Telefon");
        owner.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner);

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");

        CustomerOrder customerOrder = new CustomerOrder();
        customerOrder.setCouponCode("Coupon Code");
        customerOrder.setDiscountAmount(new BigDecimal("2.3"));
        customerOrder.setId(1L);
        customerOrder.setItems(new ArrayList<>());
        customerOrder.setNote("Note");
        customerOrder.setOrderedAt(LocalDate.of(1970, 1, 1).atStartOfDay());
        customerOrder.setRestaurant(restaurant2);
        customerOrder.setRestaurantName("Bella");
        customerOrder.setStatus(OrderStatus.RECEIVED);
        customerOrder.setSubtotal(new BigDecimal("2.3"));
        customerOrder.setTotalPrice(new BigDecimal("2.3"));
        customerOrder.setUser(user);

        ArrayList<CustomerOrder> customerOrderList = new ArrayList<>();
        customerOrderList.add(customerOrder);

        CustomerOrderRepository orderRepo = mock(CustomerOrderRepository.class);
        when(orderRepo.findByUserIdOrderByOrderedAtDescIdDesc(Mockito.<Long>any()))
                .thenReturn(customerOrderList);

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("Hausnummer");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("Ort");
        user2.setPasswort("Passwort");
        user2.setPlz("Plz");
        user2.setRole(Role.USER);
        user2.setStrasse("Strasse");
        user2.setTelefon("Telefon");
        user2.setVorname("Bella");
        Optional<User> ofResult = Optional.of(user2);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.findById(Mockito.<Long>any())).thenReturn(ofResult);
        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);

        OrderService orderService =
                new OrderService(orderRepo, cartRepo, userRepo, new OrderMapperImpl());

        // Act
        List<OrderDto> actualOrders = orderService.getOrders(1L);

        // Assert
        verify(orderRepo).findByUserIdOrderByOrderedAtDescIdDesc(1L);
        verify(userRepo).findById(1L);
        assertEquals(1, actualOrders.size());
        OrderDto getResult = actualOrders.get(0);
        assertEquals("Bella", getResult.restaurantName());
        assertEquals("Coupon Code", getResult.couponCode());
        assertEquals("Note", getResult.note());
        assertEquals(1L, getResult.id().longValue());
        assertEquals(1L, getResult.restaurantId().longValue());
        assertEquals(1L, getResult.userId().longValue());
        assertEquals(OrderStatus.RECEIVED, getResult.status());
    }

    /**
     * Test {@link OrderService#getOrders(Long)}.
     *
     * <ul>
     *   <li>Given {@link Restaurant#Restaurant()} Id is two.
     *   <li>Then return size is two.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#getOrders(Long)}
     */
    @Test
    @DisplayName("Test getOrders(Long); given Restaurant() Id is two; then return size is two")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"List OrderService.getOrders(Long)"})
    void testGetOrders_givenRestaurantIdIsTwo_thenReturnSizeIsTwo() {
        // Arrange
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(new Location());
        restaurant.setName("Bella");
        restaurant.setOwner(new User());

        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(restaurant);
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Hausnummer");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Ort");
        owner.setPasswort("Passwort");
        owner.setPlz("Plz");
        owner.setRole(Role.USER);
        owner.setStrasse("Strasse");
        owner.setTelefon("Telefon");
        owner.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner);

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");

        CustomerOrder customerOrder = new CustomerOrder();
        customerOrder.setCouponCode("Coupon Code");
        customerOrder.setDiscountAmount(new BigDecimal("2.3"));
        customerOrder.setId(1L);
        customerOrder.setItems(new ArrayList<>());
        customerOrder.setNote("Note");
        customerOrder.setOrderedAt(LocalDate.of(1970, 1, 1).atStartOfDay());
        customerOrder.setRestaurant(restaurant2);
        customerOrder.setRestaurantName("Bella");
        customerOrder.setStatus(OrderStatus.RECEIVED);
        customerOrder.setSubtotal(new BigDecimal("2.3"));
        customerOrder.setTotalPrice(new BigDecimal("2.3"));
        customerOrder.setUser(user);

        Restaurant restaurant3 = new Restaurant();
        restaurant3.setId(2L);
        restaurant3.setLocation(new Location());
        restaurant3.setName("Name");
        restaurant3.setOwner(new User());

        Location location2 = new Location();
        location2.setDescription("Description");
        location2.setId(2L);
        location2.setPostalCode(0L);
        location2.setRestaurant(restaurant3);
        location2.setStreetName("Street Name");

        User owner2 = new User();
        owner2.setEmail("john.smith@example.org");
        owner2.setHausnummer("at.htlkaindorf.backend_redogo.entity.User");
        owner2.setId(2L);
        owner2.setNachname("Nachname");
        owner2.setOrt("at.htlkaindorf.backend_redogo.entity.User");
        owner2.setPasswort("at.htlkaindorf.backend_redogo.entity.User");
        owner2.setPlz("at.htlkaindorf.backend_redogo.entity.User");
        owner2.setRole(Role.ADMIN);
        owner2.setStrasse("at.htlkaindorf.backend_redogo.entity.User");
        owner2.setTelefon("at.htlkaindorf.backend_redogo.entity.User");
        owner2.setVorname("Vorname");

        Restaurant restaurant4 = new Restaurant();
        restaurant4.setId(2L);
        restaurant4.setLocation(location2);
        restaurant4.setName("Name");
        restaurant4.setOwner(owner2);

        User user2 = new User();
        user2.setEmail("john.smith@example.org");
        user2.setHausnummer("at.htlkaindorf.backend_redogo.entity.User");
        user2.setId(2L);
        user2.setNachname("Nachname");
        user2.setOrt("at.htlkaindorf.backend_redogo.entity.User");
        user2.setPasswort("at.htlkaindorf.backend_redogo.entity.User");
        user2.setPlz("at.htlkaindorf.backend_redogo.entity.User");
        user2.setRole(Role.ADMIN);
        user2.setStrasse("at.htlkaindorf.backend_redogo.entity.User");
        user2.setTelefon("at.htlkaindorf.backend_redogo.entity.User");
        user2.setVorname("Vorname");

        CustomerOrder customerOrder2 = new CustomerOrder();
        customerOrder2.setCouponCode("42");
        customerOrder2.setDiscountAmount(new BigDecimal("2.3"));
        customerOrder2.setId(2L);
        customerOrder2.setItems(new ArrayList<>());
        customerOrder2.setNote("42");
        customerOrder2.setOrderedAt(LocalDate.of(1970, 1, 1).atStartOfDay());
        customerOrder2.setRestaurant(restaurant4);
        customerOrder2.setRestaurantName("Restaurant Name");
        customerOrder2.setStatus(OrderStatus.PREPARING);
        customerOrder2.setSubtotal(new BigDecimal("2.3"));
        customerOrder2.setTotalPrice(new BigDecimal("2.3"));
        customerOrder2.setUser(user2);

        ArrayList<CustomerOrder> customerOrderList = new ArrayList<>();
        customerOrderList.add(customerOrder2);
        customerOrderList.add(customerOrder);

        CustomerOrderRepository orderRepo = mock(CustomerOrderRepository.class);
        when(orderRepo.findByUserIdOrderByOrderedAtDescIdDesc(Mockito.<Long>any()))
                .thenReturn(customerOrderList);

        User user3 = new User();
        user3.setEmail("jane.doe@example.org");
        user3.setHausnummer("Hausnummer");
        user3.setId(1L);
        user3.setNachname("Bella");
        user3.setOrt("Ort");
        user3.setPasswort("Passwort");
        user3.setPlz("Plz");
        user3.setRole(Role.USER);
        user3.setStrasse("Strasse");
        user3.setTelefon("Telefon");
        user3.setVorname("Bella");
        Optional<User> ofResult = Optional.of(user3);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.findById(Mockito.<Long>any())).thenReturn(ofResult);
        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);

        OrderService orderService =
                new OrderService(orderRepo, cartRepo, userRepo, new OrderMapperImpl());

        // Act
        List<OrderDto> actualOrders = orderService.getOrders(1L);

        // Assert
        verify(orderRepo).findByUserIdOrderByOrderedAtDescIdDesc(1L);
        verify(userRepo).findById(1L);
        assertEquals(2, actualOrders.size());
        OrderDto getResult = actualOrders.get(0);
        assertEquals("42", getResult.couponCode());
        assertEquals("42", getResult.note());
        OrderDto getResult2 = actualOrders.get(1);
        assertEquals("Bella", getResult2.restaurantName());
        assertEquals("Coupon Code", getResult2.couponCode());
        assertEquals("Note", getResult2.note());
        assertEquals("Restaurant Name", getResult.restaurantName());
        assertEquals(1L, getResult2.id().longValue());
        assertEquals(1L, getResult2.restaurantId().longValue());
        assertEquals(1L, getResult2.userId().longValue());
        assertEquals(2L, getResult.id().longValue());
        assertEquals(2L, getResult.restaurantId().longValue());
        assertEquals(2L, getResult.userId().longValue());
        assertEquals(OrderStatus.PREPARING, getResult.status());
        assertEquals(OrderStatus.RECEIVED, getResult2.status());
        BigDecimal expectedDiscountAmountResult = new BigDecimal("2.3");
        assertEquals(expectedDiscountAmountResult, getResult2.discountAmount());
        BigDecimal expectedSubtotalResult = new BigDecimal("2.3");
        assertEquals(expectedSubtotalResult, getResult2.subtotal());
        BigDecimal expectedTotalPriceResult = new BigDecimal("2.3");
        assertEquals(expectedTotalPriceResult, getResult2.totalPrice());
    }

    /**
     * Test {@link OrderService#getOrders(Long)}.
     *
     * <ul>
     *   <li>Given {@link UserRepository} {@link UserRepository#findById(Object)} return empty.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#getOrders(Long)}
     */
    @Test
    @DisplayName("Test getOrders(Long); given UserRepository findById(Object) return empty")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"List OrderService.getOrders(Long)"})
    void testGetOrders_givenUserRepositoryFindByIdReturnEmpty() {
        // Arrange
        UserRepository userRepo = mock(UserRepository.class);
        Optional<User> emptyResult = Optional.empty();
        when(userRepo.findById(Mockito.<Long>any())).thenReturn(emptyResult);
        CustomerOrderRepository orderRepo = mock(CustomerOrderRepository.class);
        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);

        OrderService orderService =
                new OrderService(orderRepo, cartRepo, userRepo, new OrderMapperImpl());

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.getOrders(1L));
        verify(userRepo).findById(1L);
    }

    /**
     * Test {@link OrderService#getOrders(Long)}.
     *
     * <ul>
     *   <li>Then calls {@link OrderMapper#toDto(CustomerOrder)}.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#getOrders(Long)}
     */
    @Test
    @DisplayName("Test getOrders(Long); then calls toDto(CustomerOrder)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"List OrderService.getOrders(Long)"})
    void testGetOrders_thenCallsToDto() {
        // Arrange
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(new Location());
        restaurant.setName("Bella");
        restaurant.setOwner(new User());

        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(restaurant);
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Hausnummer");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Ort");
        owner.setPasswort("Passwort");
        owner.setPlz("Plz");
        owner.setRole(Role.USER);
        owner.setStrasse("Strasse");
        owner.setTelefon("Telefon");
        owner.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner);

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");

        CustomerOrder customerOrder = new CustomerOrder();
        customerOrder.setCouponCode("Coupon Code");
        customerOrder.setDiscountAmount(new BigDecimal("2.3"));
        customerOrder.setId(1L);
        customerOrder.setItems(new ArrayList<>());
        customerOrder.setNote("Note");
        customerOrder.setOrderedAt(LocalDate.of(1970, 1, 1).atStartOfDay());
        customerOrder.setRestaurant(restaurant2);
        customerOrder.setRestaurantName("Bella");
        customerOrder.setStatus(OrderStatus.RECEIVED);
        customerOrder.setSubtotal(new BigDecimal("2.3"));
        customerOrder.setTotalPrice(new BigDecimal("2.3"));
        customerOrder.setUser(user);

        ArrayList<CustomerOrder> customerOrderList = new ArrayList<>();
        customerOrderList.add(customerOrder);
        when(customerOrderRepository.findByUserIdOrderByOrderedAtDescIdDesc(Mockito.<Long>any()))
                .thenReturn(customerOrderList);

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("Hausnummer");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("Ort");
        user2.setPasswort("Passwort");
        user2.setPlz("Plz");
        user2.setRole(Role.USER);
        user2.setStrasse("Strasse");
        user2.setTelefon("Telefon");
        user2.setVorname("Bella");
        Optional<User> ofResult = Optional.of(user2);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);
        when(orderMapper.toDto(Mockito.<CustomerOrder>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.getOrders(1L));
        verify(orderMapper).toDto(isA(CustomerOrder.class));
        verify(customerOrderRepository).findByUserIdOrderByOrderedAtDescIdDesc(1L);
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#getOrder(Long, Long)}.
     *
     * <p>Method under test: {@link OrderService#getOrder(Long, Long)}
     */
    @Test
    @DisplayName("Test getOrder(Long, Long)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.getOrder(Long, Long)"})
    void testGetOrder() {
        // Arrange
        when(customerOrderRepository.findByIdAndUserId(Mockito.<Long>any(), Mockito.<Long>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");
        Optional<User> ofResult = Optional.of(user);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.getOrder(1L, 1L));
        verify(customerOrderRepository).findByIdAndUserId(1L, 1L);
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#getOrder(Long, Long)}.
     *
     * <p>Method under test: {@link OrderService#getOrder(Long, Long)}
     */
    @Test
    @DisplayName("Test getOrder(Long, Long)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.getOrder(Long, Long)"})
    void testGetOrder2() {
        // Arrange
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(new Location());
        restaurant.setName("Bella");
        restaurant.setOwner(new User());

        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(restaurant);
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Hausnummer");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Ort");
        owner.setPasswort("Passwort");
        owner.setPlz("Plz");
        owner.setRole(Role.USER);
        owner.setStrasse("Strasse");
        owner.setTelefon("Telefon");
        owner.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner);

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");

        CustomerOrder customerOrder = new CustomerOrder();
        customerOrder.setCouponCode("Coupon Code");
        customerOrder.setDiscountAmount(new BigDecimal("2.3"));
        customerOrder.setId(1L);
        customerOrder.setItems(new ArrayList<>());
        customerOrder.setNote("Note");
        customerOrder.setOrderedAt(LocalDate.of(1970, 1, 1).atStartOfDay());
        customerOrder.setRestaurant(restaurant2);
        customerOrder.setRestaurantName("Bella");
        customerOrder.setStatus(OrderStatus.RECEIVED);
        customerOrder.setSubtotal(new BigDecimal("2.3"));
        customerOrder.setTotalPrice(new BigDecimal("2.3"));
        customerOrder.setUser(user);
        Optional<CustomerOrder> ofResult = Optional.of(customerOrder);
        when(customerOrderRepository.findByIdAndUserId(Mockito.<Long>any(), Mockito.<Long>any()))
                .thenReturn(ofResult);

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("Hausnummer");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("Ort");
        user2.setPasswort("Passwort");
        user2.setPlz("Plz");
        user2.setRole(Role.USER);
        user2.setStrasse("Strasse");
        user2.setTelefon("Telefon");
        user2.setVorname("Bella");
        Optional<User> ofResult2 = Optional.of(user2);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult2);
        LocalDateTime orderedAt = LocalDate.of(1970, 1, 1).atStartOfDay();
        ArrayList<OrderItemDto> items = new ArrayList<>();
        BigDecimal subtotal = new BigDecimal("2.3");
        BigDecimal discountAmount = new BigDecimal("2.3");

        OrderDto orderDto =
                new OrderDto(
                        1L,
                        1L,
                        1L,
                        "Bella",
                        OrderStatus.RECEIVED,
                        orderedAt,
                        "Note",
                        items,
                        subtotal,
                        "Coupon Code",
                        discountAmount,
                        new BigDecimal("2.3"));
        when(orderMapper.toDto(Mockito.<CustomerOrder>any())).thenReturn(orderDto);

        // Act
        OrderDto actualOrder = orderService.getOrder(1L, 1L);

        // Assert
        verify(orderMapper).toDto(isA(CustomerOrder.class));
        verify(customerOrderRepository).findByIdAndUserId(1L, 1L);
        verify(userRepository).findById(1L);
        assertSame(orderDto, actualOrder);
    }

    /**
     * Test {@link OrderService#getOrder(Long, Long)}.
     *
     * <ul>
     *   <li>Given {@link CustomerOrderRepository} {@link
     *       CustomerOrderRepository#findByIdAndUserId(Long, Long)} return empty.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#getOrder(Long, Long)}
     */
    @Test
    @DisplayName(
            "Test getOrder(Long, Long); given CustomerOrderRepository findByIdAndUserId(Long, Long) return empty")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.getOrder(Long, Long)"})
    void testGetOrder_givenCustomerOrderRepositoryFindByIdAndUserIdReturnEmpty() {
        // Arrange
        Optional<CustomerOrder> emptyResult = Optional.empty();
        when(customerOrderRepository.findByIdAndUserId(Mockito.<Long>any(), Mockito.<Long>any()))
                .thenReturn(emptyResult);

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");
        Optional<User> ofResult = Optional.of(user);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.getOrder(1L, 1L));
        verify(customerOrderRepository).findByIdAndUserId(1L, 1L);
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#getOrder(Long, Long)}.
     *
     * <ul>
     *   <li>Given {@link CustomerOrderRepository}.
     *   <li>Then throw {@link ResponseStatusException}.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#getOrder(Long, Long)}
     */
    @Test
    @DisplayName(
            "Test getOrder(Long, Long); given CustomerOrderRepository; then throw ResponseStatusException")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.getOrder(Long, Long)"})
    void testGetOrder_givenCustomerOrderRepository_thenThrowResponseStatusException() {
        // Arrange
        when(userRepository.findById(Mockito.<Long>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.getOrder(1L, 1L));
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#getOrder(Long, Long)}.
     *
     * <ul>
     *   <li>Given {@link OrderMapper} {@link OrderMapper#toDto(CustomerOrder)} throw {@link
     *       ResponseStatusException#ResponseStatusException(HttpStatusCode)} with status is {@link
     *       HttpStatus#OK}.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#getOrder(Long, Long)}
     */
    @Test
    @DisplayName(
            "Test getOrder(Long, Long); given OrderMapper toDto(CustomerOrder) throw ResponseStatusException(HttpStatusCode) with status is OK")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.getOrder(Long, Long)"})
    void testGetOrder_givenOrderMapperToDtoThrowResponseStatusExceptionWithStatusIsOk() {
        // Arrange
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(new Location());
        restaurant.setName("Bella");
        restaurant.setOwner(new User());

        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(restaurant);
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Hausnummer");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Ort");
        owner.setPasswort("Passwort");
        owner.setPlz("Plz");
        owner.setRole(Role.USER);
        owner.setStrasse("Strasse");
        owner.setTelefon("Telefon");
        owner.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner);

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");

        CustomerOrder customerOrder = new CustomerOrder();
        customerOrder.setCouponCode("Coupon Code");
        customerOrder.setDiscountAmount(new BigDecimal("2.3"));
        customerOrder.setId(1L);
        customerOrder.setItems(new ArrayList<>());
        customerOrder.setNote("Note");
        customerOrder.setOrderedAt(LocalDate.of(1970, 1, 1).atStartOfDay());
        customerOrder.setRestaurant(restaurant2);
        customerOrder.setRestaurantName("Bella");
        customerOrder.setStatus(OrderStatus.RECEIVED);
        customerOrder.setSubtotal(new BigDecimal("2.3"));
        customerOrder.setTotalPrice(new BigDecimal("2.3"));
        customerOrder.setUser(user);
        Optional<CustomerOrder> ofResult = Optional.of(customerOrder);
        when(customerOrderRepository.findByIdAndUserId(Mockito.<Long>any(), Mockito.<Long>any()))
                .thenReturn(ofResult);

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("Hausnummer");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("Ort");
        user2.setPasswort("Passwort");
        user2.setPlz("Plz");
        user2.setRole(Role.USER);
        user2.setStrasse("Strasse");
        user2.setTelefon("Telefon");
        user2.setVorname("Bella");
        Optional<User> ofResult2 = Optional.of(user2);
        when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult2);
        when(orderMapper.toDto(Mockito.<CustomerOrder>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.getOrder(1L, 1L));
        verify(orderMapper).toDto(isA(CustomerOrder.class));
        verify(customerOrderRepository).findByIdAndUserId(1L, 1L);
        verify(userRepository).findById(1L);
    }

    /**
     * Test {@link OrderService#getOrder(Long, Long)}.
     *
     * <ul>
     *   <li>Given {@link UserRepository} {@link UserRepository#findById(Object)} return empty.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#getOrder(Long, Long)}
     */
    @Test
    @DisplayName("Test getOrder(Long, Long); given UserRepository findById(Object) return empty")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.getOrder(Long, Long)"})
    void testGetOrder_givenUserRepositoryFindByIdReturnEmpty() {
        // Arrange
        UserRepository userRepo = mock(UserRepository.class);
        Optional<User> emptyResult = Optional.empty();
        when(userRepo.findById(Mockito.<Long>any())).thenReturn(emptyResult);
        OrderService orderService =
                new OrderService(
                        mock(CustomerOrderRepository.class),
                        mock(ShoppingCartRepository.class),
                        userRepo,
                        mock(OrderMapper.class));

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> orderService.getOrder(1L, 1L));
        verify(userRepo).findById(1L);
    }

    /**
     * Test {@link OrderService#getOrder(Long, Long)}.
     *
     * <ul>
     *   <li>Then return restaurantName is {@code Bella}.
     * </ul>
     *
     * <p>Method under test: {@link OrderService#getOrder(Long, Long)}
     */
    @Test
    @DisplayName("Test getOrder(Long, Long); then return restaurantName is 'Bella'")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"OrderDto OrderService.getOrder(Long, Long)"})
    void testGetOrder_thenReturnRestaurantNameIsBella() {
        // Arrange
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setLocation(new Location());
        restaurant.setName("Bella");
        restaurant.setOwner(new User());

        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(restaurant);
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("Hausnummer");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("Ort");
        owner.setPasswort("Passwort");
        owner.setPlz("Plz");
        owner.setRole(Role.USER);
        owner.setStrasse("Strasse");
        owner.setTelefon("Telefon");
        owner.setVorname("Bella");

        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(1L);
        restaurant2.setLocation(location);
        restaurant2.setName("Bella");
        restaurant2.setOwner(owner);

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer("Hausnummer");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt("Ort");
        user.setPasswort("Passwort");
        user.setPlz("Plz");
        user.setRole(Role.USER);
        user.setStrasse("Strasse");
        user.setTelefon("Telefon");
        user.setVorname("Bella");

        CustomerOrder customerOrder = new CustomerOrder();
        customerOrder.setCouponCode("Coupon Code");
        customerOrder.setDiscountAmount(new BigDecimal("2.3"));
        customerOrder.setId(1L);
        customerOrder.setItems(new ArrayList<>());
        customerOrder.setNote("Note");

        LocalDate ofResult = LocalDate.of(1970, 1, 1);
        customerOrder.setOrderedAt(ofResult.atStartOfDay());
        customerOrder.setRestaurant(restaurant2);
        customerOrder.setRestaurantName("Bella");
        customerOrder.setStatus(OrderStatus.RECEIVED);
        customerOrder.setSubtotal(new BigDecimal("2.3"));
        customerOrder.setTotalPrice(new BigDecimal("2.3"));
        customerOrder.setUser(user);
        Optional<CustomerOrder> ofResult2 = Optional.of(customerOrder);

        CustomerOrderRepository orderRepo = mock(CustomerOrderRepository.class);
        when(orderRepo.findByIdAndUserId(Mockito.<Long>any(), Mockito.<Long>any()))
                .thenReturn(ofResult2);

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("Hausnummer");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("Ort");
        user2.setPasswort("Passwort");
        user2.setPlz("Plz");
        user2.setRole(Role.USER);
        user2.setStrasse("Strasse");
        user2.setTelefon("Telefon");
        user2.setVorname("Bella");
        Optional<User> ofResult3 = Optional.of(user2);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.findById(Mockito.<Long>any())).thenReturn(ofResult3);
        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);

        OrderService orderService =
                new OrderService(orderRepo, cartRepo, userRepo, new OrderMapperImpl());

        // Act
        OrderDto actualOrder = orderService.getOrder(1L, 1L);

        // Assert
        verify(orderRepo).findByIdAndUserId(1L, 1L);
        verify(userRepo).findById(1L);
        assertEquals("Bella", actualOrder.restaurantName());
        assertEquals("Coupon Code", actualOrder.couponCode());
        assertEquals("Note", actualOrder.note());
        assertEquals(1L, actualOrder.id().longValue());
        assertEquals(1L, actualOrder.restaurantId().longValue());
        assertEquals(1L, actualOrder.userId().longValue());
        assertEquals(OrderStatus.RECEIVED, actualOrder.status());
        assertTrue(actualOrder.items().isEmpty());
        BigDecimal expectedDiscountAmountResult = new BigDecimal("2.3");
        assertEquals(expectedDiscountAmountResult, actualOrder.discountAmount());
        BigDecimal expectedSubtotalResult = new BigDecimal("2.3");
        assertEquals(expectedSubtotalResult, actualOrder.subtotal());
        BigDecimal expectedTotalPriceResult = new BigDecimal("2.3");
        assertEquals(expectedTotalPriceResult, actualOrder.totalPrice());
        assertSame(ofResult, actualOrder.orderedAt().toLocalDate());
    }
}
