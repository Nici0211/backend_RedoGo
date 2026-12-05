package at.htlkaindorf.backend_redogo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import at.htlkaindorf.backend_redogo.dto.CartDto;
import at.htlkaindorf.backend_redogo.dto.CartItemDto;
import at.htlkaindorf.backend_redogo.dto.CartItemType;
import at.htlkaindorf.backend_redogo.entity.CartItem;
import at.htlkaindorf.backend_redogo.entity.Coupon;
import at.htlkaindorf.backend_redogo.entity.DiscountType;
import at.htlkaindorf.backend_redogo.entity.Dish;
import at.htlkaindorf.backend_redogo.entity.Location;
import at.htlkaindorf.backend_redogo.entity.Menu;
import at.htlkaindorf.backend_redogo.entity.Restaurant;
import at.htlkaindorf.backend_redogo.entity.Role;
import at.htlkaindorf.backend_redogo.entity.ShoppingCart;
import at.htlkaindorf.backend_redogo.entity.User;
import at.htlkaindorf.backend_redogo.mapper.ShoppingCartMapper;
import at.htlkaindorf.backend_redogo.mapper.ShoppingCartMapperImpl;
import at.htlkaindorf.backend_redogo.repository.CouponRepository;
import at.htlkaindorf.backend_redogo.repository.ShoppingCartRepository;
import at.htlkaindorf.backend_redogo.repository.UserRepository;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;

import java.math.BigDecimal;
import java.time.LocalDate;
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

@ContextConfiguration(classes = {CouponService.class})
@DisabledInAotMode
@ExtendWith(SpringExtension.class)
class CouponServiceDiffblueTest {
    @MockitoBean
    private CouponRepository couponRepository;

    @Autowired
    private CouponService couponService;

    @MockitoBean
    private ShoppingCartMapper shoppingCartMapper;

    @MockitoBean
    private ShoppingCartRepository shoppingCartRepository;

    @MockitoBean
    private UserRepository userRepository;

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName("Test applyCoupon(Long, String)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon() {
        // Arrange
        when(couponRepository.findByCodeIgnoreCase(Mockito.<String>any()))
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
        user.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setRole(Role.USER);
        user.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        owner.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setRole(Role.USER);
        owner.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        owner2.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setRole(Role.USER);
        owner2.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        when(userRepository.existsById(Mockito.<Long>any())).thenReturn(true);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> couponService.applyCoupon(1L, "Raw Code"));
        verify(couponRepository).findByCodeIgnoreCase("Raw Code");
        verify(shoppingCartRepository).findByUserId(1L);
        verify(userRepository).existsById(1L);
    }

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName("Test applyCoupon(Long, String)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon2() {
        // Arrange
        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.now());
        Optional<Coupon> ofResult = Optional.of(coupon);
        when(couponRepository.findByCodeIgnoreCase(Mockito.<String>any())).thenReturn(ofResult);

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon3 = new Coupon();
        coupon3.setActive(true);
        coupon3.setCode("Code");
        coupon3.setDiscountType(DiscountType.PERCENT);
        coupon3.setDiscountValue(new BigDecimal("2.3"));
        coupon3.setId(1L);
        coupon3.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setRole(Role.USER);
        user.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon3);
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
        owner.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setRole(Role.USER);
        owner.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        owner2.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setRole(Role.USER);
        owner2.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        shoppingCart.setCoupon(coupon2);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user2);
        Optional<ShoppingCart> ofResult2 = Optional.of(shoppingCart);

        Coupon coupon4 = new Coupon();
        coupon4.setActive(true);
        coupon4.setCode("Code");
        coupon4.setDiscountType(DiscountType.PERCENT);
        coupon4.setDiscountValue(new BigDecimal("2.3"));
        coupon4.setId(1L);
        coupon4.setValidUntil(LocalDate.of(1970, 1, 1));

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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon4);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(new ArrayList<>());
        shoppingCart2.setUser(user3);
        when(shoppingCartRepository.saveAndFlush(Mockito.<ShoppingCart>any()))
                .thenReturn(shoppingCart2);
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult2);
        when(userRepository.existsById(Mockito.<Long>any())).thenReturn(true);
        when(shoppingCartMapper.toDto(Mockito.<ShoppingCart>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> couponService.applyCoupon(1L, "Raw Code"));
        verify(shoppingCartMapper).toDto(isA(ShoppingCart.class));
        verify(couponRepository).findByCodeIgnoreCase("Raw Code");
        verify(shoppingCartRepository).findByUserId(1L);
        verify(shoppingCartRepository).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepository).existsById(1L);
    }

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName("Test applyCoupon(Long, String)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon3() {
        // Arrange
        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.now());
        Optional<Coupon> ofResult = Optional.of(coupon);
        when(couponRepository.findByCodeIgnoreCase(Mockito.<String>any())).thenReturn(ofResult);

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon3 = new Coupon();
        coupon3.setActive(true);
        coupon3.setCode("Code");
        coupon3.setDiscountType(DiscountType.PERCENT);
        coupon3.setDiscountValue(new BigDecimal("2.3"));
        coupon3.setId(1L);
        coupon3.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setRole(Role.USER);
        user.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon3);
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
        owner.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setRole(Role.USER);
        owner.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        owner2.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setRole(Role.USER);
        owner2.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        shoppingCart.setCoupon(coupon2);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user2);
        Optional<ShoppingCart> ofResult2 = Optional.of(shoppingCart);

        Coupon coupon4 = new Coupon();
        coupon4.setActive(true);
        coupon4.setCode("Code");
        coupon4.setDiscountType(DiscountType.PERCENT);
        coupon4.setDiscountValue(new BigDecimal("2.3"));
        coupon4.setId(1L);
        coupon4.setValidUntil(LocalDate.of(1970, 1, 1));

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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon4);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(new ArrayList<>());
        shoppingCart2.setUser(user3);
        when(shoppingCartRepository.saveAndFlush(Mockito.<ShoppingCart>any()))
                .thenReturn(shoppingCart2);
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult2);
        when(userRepository.existsById(Mockito.<Long>any())).thenReturn(true);
        ArrayList<CartItemDto> items2 = new ArrayList<>();
        BigDecimal totalPrice = new BigDecimal("2.3");
        BigDecimal subtotal = new BigDecimal("2.3");

        CartDto cartDto =
                new CartDto(1L, 1L, items2, totalPrice, subtotal, "Coupon Code", new BigDecimal("2.3"));
        when(shoppingCartMapper.toDto(Mockito.<ShoppingCart>any())).thenReturn(cartDto);

        // Act
        CartDto actualApplyCouponResult = couponService.applyCoupon(1L, "Raw Code");

        // Assert
        verify(shoppingCartMapper).toDto(isA(ShoppingCart.class));
        verify(couponRepository).findByCodeIgnoreCase("Raw Code");
        verify(shoppingCartRepository).findByUserId(1L);
        verify(shoppingCartRepository).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepository).existsById(1L);
        assertSame(cartDto, actualApplyCouponResult);
    }

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName("Test applyCoupon(Long, String)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon4() {
        // Arrange
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));
        when(userRepository.existsById(Mockito.<Long>any())).thenReturn(true);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> couponService.applyCoupon(1L, "Raw Code"));
        verify(shoppingCartRepository).findByUserId(1L);
        verify(userRepository).existsById(1L);
    }

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName("Test applyCoupon(Long, String)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon5() {
        // Arrange
        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.now());
        Optional<Coupon> ofResult = Optional.of(coupon);
        when(couponRepository.findByCodeIgnoreCase(Mockito.<String>any())).thenReturn(ofResult);

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon3 = new Coupon();
        coupon3.setActive(true);
        coupon3.setCode("Code");
        coupon3.setDiscountType(DiscountType.PERCENT);
        coupon3.setDiscountValue(new BigDecimal("2.3"));
        coupon3.setId(1L);
        coupon3.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setRole(Role.USER);
        user.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon3);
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
        owner.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setRole(Role.USER);
        owner.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        owner2.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setRole(Role.USER);
        owner2.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        shoppingCart.setCoupon(coupon2);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user2);
        Optional<ShoppingCart> ofResult2 = Optional.of(shoppingCart);
        when(shoppingCartRepository.saveAndFlush(Mockito.<ShoppingCart>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult2);
        when(userRepository.existsById(Mockito.<Long>any())).thenReturn(true);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> couponService.applyCoupon(1L, "Raw Code"));
        verify(couponRepository).findByCodeIgnoreCase("Raw Code");
        verify(shoppingCartRepository).findByUserId(1L);
        verify(shoppingCartRepository).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepository).existsById(1L);
    }

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <ul>
     *   <li>Given {@link Coupon} (default constructor) Active is {@code false}.
     *   <li>Then return couponCode is {@code null}.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName(
            "Test applyCoupon(Long, String); given Coupon (default constructor) Active is 'false'; then return couponCode is 'null'")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon_givenCouponActiveIsFalse_thenReturnCouponCodeIsNull() {
        // Arrange
        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.now());
        Optional<Coupon> ofResult = Optional.of(coupon);

        CouponRepository couponRepo = mock(CouponRepository.class);
        when(couponRepo.findByCodeIgnoreCase(Mockito.<String>any())).thenReturn(ofResult);

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon3 = new Coupon();
        coupon3.setActive(true);
        coupon3.setCode("Code");
        coupon3.setDiscountType(DiscountType.PERCENT);
        coupon3.setDiscountValue(new BigDecimal("2.3"));
        coupon3.setId(1L);
        coupon3.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setRole(Role.USER);
        user.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon3);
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
        owner.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setRole(Role.USER);
        owner.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        owner2.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setRole(Role.USER);
        owner2.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        shoppingCart.setCoupon(coupon2);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user2);
        Optional<ShoppingCart> ofResult2 = Optional.of(shoppingCart);

        Coupon coupon4 = new Coupon();
        coupon4.setActive(false);
        coupon4.setCode("Code");
        coupon4.setDiscountType(DiscountType.PERCENT);
        coupon4.setDiscountValue(new BigDecimal("2.3"));
        coupon4.setId(1L);
        coupon4.setValidUntil(LocalDate.of(1970, 1, 1));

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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon4);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(new ArrayList<>());
        shoppingCart2.setUser(user3);

        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        when(cartRepo.saveAndFlush(Mockito.<ShoppingCart>any())).thenReturn(shoppingCart2);
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(ofResult2);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.existsById(Mockito.<Long>any())).thenReturn(true);

        CouponService couponService =
                new CouponService(couponRepo, cartRepo, userRepo, new ShoppingCartMapperImpl());

        // Act
        CartDto actualApplyCouponResult = couponService.applyCoupon(1L, "Raw Code");

        // Assert
        verify(couponRepo).findByCodeIgnoreCase("Raw Code");
        verify(cartRepo).findByUserId(1L);
        verify(cartRepo).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepo).existsById(1L);
        assertNull(actualApplyCouponResult.couponCode());
        BigDecimal expectedDiscountAmountResult = new BigDecimal("0.00");
        BigDecimal discountAmountResult = actualApplyCouponResult.discountAmount();
        assertEquals(expectedDiscountAmountResult, discountAmountResult);
        assertSame(discountAmountResult, actualApplyCouponResult.subtotal());
        assertSame(discountAmountResult, actualApplyCouponResult.totalPrice());
    }

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <ul>
     *   <li>Given {@link Coupon} (default constructor) Active is {@code false}.
     *   <li>Then throw {@link ResponseStatusException}.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName(
            "Test applyCoupon(Long, String); given Coupon (default constructor) Active is 'false'; then throw ResponseStatusException")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon_givenCouponActiveIsFalse_thenThrowResponseStatusException() {
        // Arrange
        Coupon coupon = new Coupon();
        coupon.setActive(false);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.now());
        Optional<Coupon> ofResult = Optional.of(coupon);
        when(couponRepository.findByCodeIgnoreCase(Mockito.<String>any())).thenReturn(ofResult);

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon3 = new Coupon();
        coupon3.setActive(true);
        coupon3.setCode("Code");
        coupon3.setDiscountType(DiscountType.PERCENT);
        coupon3.setDiscountValue(new BigDecimal("2.3"));
        coupon3.setId(1L);
        coupon3.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setRole(Role.USER);
        user.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon3);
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
        owner.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setRole(Role.USER);
        owner.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        owner2.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setRole(Role.USER);
        owner2.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        shoppingCart.setCoupon(coupon2);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user2);
        Optional<ShoppingCart> ofResult2 = Optional.of(shoppingCart);
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult2);
        when(userRepository.existsById(Mockito.<Long>any())).thenReturn(true);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> couponService.applyCoupon(1L, "Raw Code"));
        verify(couponRepository).findByCodeIgnoreCase("Raw Code");
        verify(shoppingCartRepository).findByUserId(1L);
        verify(userRepository).existsById(1L);
    }

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <ul>
     *   <li>Given {@link Coupon} (default constructor) Code is {@code User {}: Gutschein {}
     *       eingelöst}.
     *   <li>Then return items size is one.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName(
            "Test applyCoupon(Long, String); given Coupon (default constructor) Code is 'User {}: Gutschein {} eingelöst'; then return items size is one")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon_givenCouponCodeIsUserGutscheinEingelSt_thenReturnItemsSizeIsOne() {
        // Arrange
        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.now());
        Optional<Coupon> ofResult = Optional.of(coupon);

        CouponRepository couponRepo = mock(CouponRepository.class);
        when(couponRepo.findByCodeIgnoreCase(Mockito.<String>any())).thenReturn(ofResult);

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon3 = new Coupon();
        coupon3.setActive(true);
        coupon3.setCode("Code");
        coupon3.setDiscountType(DiscountType.PERCENT);
        coupon3.setDiscountValue(new BigDecimal("2.3"));
        coupon3.setId(1L);
        coupon3.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setRole(Role.USER);
        user.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon3);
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
        owner.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setRole(Role.USER);
        owner.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        owner2.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setRole(Role.USER);
        owner2.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        shoppingCart.setCoupon(coupon2);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user2);
        Optional<ShoppingCart> ofResult2 = Optional.of(shoppingCart);

        Coupon coupon4 = new Coupon();
        coupon4.setActive(true);
        coupon4.setCode("Code");
        coupon4.setDiscountType(DiscountType.PERCENT);
        coupon4.setDiscountValue(new BigDecimal("2.3"));
        coupon4.setId(1L);
        coupon4.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon5 = new Coupon();
        coupon5.setActive(true);
        coupon5.setCode("User {}: Gutschein {} eingelöst");
        coupon5.setDiscountType(DiscountType.PERCENT);
        coupon5.setDiscountValue(new BigDecimal("2.3"));
        coupon5.setId(1L);
        coupon5.setValidUntil(LocalDate.of(1970, 1, 1));

        User user3 = new User();
        user3.setEmail("jane.doe@example.org");
        user3.setHausnummer("User {}: Gutschein {} eingelöst");
        user3.setId(1L);
        user3.setNachname("Bella");
        user3.setOrt("User {}: Gutschein {} eingelöst");
        user3.setPasswort("User {}: Gutschein {} eingelöst");
        user3.setPlz("User {}: Gutschein {} eingelöst");
        user3.setRole(Role.USER);
        user3.setStrasse("User {}: Gutschein {} eingelöst");
        user3.setTelefon("User {}: Gutschein {} eingelöst");
        user3.setVorname("Bella");

        ShoppingCart cart2 = new ShoppingCart();
        cart2.setCoupon(coupon5);
        cart2.setId(1L);
        cart2.setItems(new ArrayList<>());
        cart2.setUser(user3);

        Location location3 = new Location();
        location3.setDescription("The characteristics of someone or something");
        location3.setId(1L);
        location3.setPostalCode(1L);
        location3.setRestaurant(new Restaurant());
        location3.setStreetName("Bella");

        User owner3 = new User();
        owner3.setEmail("jane.doe@example.org");
        owner3.setHausnummer("User {}: Gutschein {} eingelöst");
        owner3.setId(1L);
        owner3.setNachname("Bella");
        owner3.setOrt("User {}: Gutschein {} eingelöst");
        owner3.setPasswort("User {}: Gutschein {} eingelöst");
        owner3.setPlz("User {}: Gutschein {} eingelöst");
        owner3.setRole(Role.USER);
        owner3.setStrasse("User {}: Gutschein {} eingelöst");
        owner3.setTelefon("User {}: Gutschein {} eingelöst");
        owner3.setVorname("Bella");

        Restaurant restaurant3 = new Restaurant();
        restaurant3.setId(1L);
        restaurant3.setLocation(location3);
        restaurant3.setName("Bella");
        restaurant3.setOwner(owner3);

        Dish dish2 = new Dish();
        dish2.setAvailable(true);
        dish2.setDescription("The characteristics of someone or something");
        dish2.setId(1L);
        dish2.setName("Bella");
        dish2.setPrice(new BigDecimal("2.3"));
        dish2.setRestaurant(restaurant3);

        Location location4 = new Location();
        location4.setDescription("The characteristics of someone or something");
        location4.setId(1L);
        location4.setPostalCode(1L);
        location4.setRestaurant(new Restaurant());
        location4.setStreetName("Bella");

        User owner4 = new User();
        owner4.setEmail("jane.doe@example.org");
        owner4.setHausnummer("User {}: Gutschein {} eingelöst");
        owner4.setId(1L);
        owner4.setNachname("Bella");
        owner4.setOrt("User {}: Gutschein {} eingelöst");
        owner4.setPasswort("User {}: Gutschein {} eingelöst");
        owner4.setPlz("User {}: Gutschein {} eingelöst");
        owner4.setRole(Role.USER);
        owner4.setStrasse("User {}: Gutschein {} eingelöst");
        owner4.setTelefon("User {}: Gutschein {} eingelöst");
        owner4.setVorname("Bella");

        Restaurant restaurant4 = new Restaurant();
        restaurant4.setId(1L);
        restaurant4.setLocation(location4);
        restaurant4.setName("Bella");
        restaurant4.setOwner(owner4);

        Menu menu2 = new Menu();
        menu2.setAvailable(true);
        menu2.setDescription("The characteristics of someone or something");
        menu2.setId(1L);
        menu2.setName("Bella");
        menu2.setPrice(new BigDecimal("2.3"));
        menu2.setRestaurant(restaurant4);

        CartItem cartItem2 = new CartItem();
        cartItem2.setCart(cart2);
        cartItem2.setDish(dish2);
        cartItem2.setId(1L);
        cartItem2.setMenu(menu2);
        cartItem2.setQuantity(1);

        ArrayList<CartItem> items2 = new ArrayList<>();
        items2.add(cartItem2);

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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon4);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(items2);
        shoppingCart2.setUser(user4);

        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        when(cartRepo.saveAndFlush(Mockito.<ShoppingCart>any())).thenReturn(shoppingCart2);
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(ofResult2);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.existsById(Mockito.<Long>any())).thenReturn(true);

        CouponService couponService =
                new CouponService(couponRepo, cartRepo, userRepo, new ShoppingCartMapperImpl());

        // Act
        CartDto actualApplyCouponResult = couponService.applyCoupon(1L, "Raw Code");

        // Assert
        verify(couponRepo).findByCodeIgnoreCase("Raw Code");
        verify(cartRepo).findByUserId(1L);
        verify(cartRepo).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepo).existsById(1L);
        List<CartItemDto> itemsResult = actualApplyCouponResult.items();
        assertEquals(1, itemsResult.size());
        CartItemDto getResult = itemsResult.get(0);
        assertEquals("Bella", getResult.name());
        assertEquals(1, getResult.quantity());
        assertEquals(1L, getResult.id().longValue());
        assertEquals(1L, getResult.itemId().longValue());
        assertEquals(CartItemType.DISH, getResult.type());
        BigDecimal expectedLineTotalResult = new BigDecimal("2.3");
        assertEquals(expectedLineTotalResult, getResult.lineTotal());
        BigDecimal expectedUnitPriceResult = new BigDecimal("2.3");
        assertEquals(expectedUnitPriceResult, getResult.unitPrice());
        BigDecimal expectedSubtotalResult = new BigDecimal("2.30");
        assertEquals(expectedSubtotalResult, actualApplyCouponResult.subtotal());
    }

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <ul>
     *   <li>Given {@link CouponRepository} {@link CouponRepository#findByCodeIgnoreCase(String)}
     *       return empty.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName(
            "Test applyCoupon(Long, String); given CouponRepository findByCodeIgnoreCase(String) return empty")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon_givenCouponRepositoryFindByCodeIgnoreCaseReturnEmpty() {
        // Arrange
        Optional<Coupon> emptyResult = Optional.empty();
        when(couponRepository.findByCodeIgnoreCase(Mockito.<String>any())).thenReturn(emptyResult);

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
        user.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setRole(Role.USER);
        user.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        owner.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setRole(Role.USER);
        owner.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        owner2.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setRole(Role.USER);
        owner2.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        when(userRepository.existsById(Mockito.<Long>any())).thenReturn(true);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> couponService.applyCoupon(1L, "Raw Code"));
        verify(couponRepository).findByCodeIgnoreCase("Raw Code");
        verify(shoppingCartRepository).findByUserId(1L);
        verify(userRepository).existsById(1L);
    }

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <ul>
     *   <li>Given {@link CouponRepository}.
     *   <li>Then throw {@link ResponseStatusException}.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName(
            "Test applyCoupon(Long, String); given CouponRepository; then throw ResponseStatusException")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon_givenCouponRepository_thenThrowResponseStatusException() {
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
        when(userRepository.existsById(Mockito.<Long>any())).thenReturn(true);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> couponService.applyCoupon(1L, "Raw Code"));
        verify(shoppingCartRepository).findByUserId(1L);
        verify(userRepository).existsById(1L);
    }

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <ul>
     *   <li>Given {@link Coupon} (default constructor) ValidUntil is {@code null}.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName(
            "Test applyCoupon(Long, String); given Coupon (default constructor) ValidUntil is 'null'")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon_givenCouponValidUntilIsNull() {
        // Arrange
        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(null);
        Optional<Coupon> ofResult = Optional.of(coupon);
        when(couponRepository.findByCodeIgnoreCase(Mockito.<String>any())).thenReturn(ofResult);

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon3 = new Coupon();
        coupon3.setActive(true);
        coupon3.setCode("Code");
        coupon3.setDiscountType(DiscountType.PERCENT);
        coupon3.setDiscountValue(new BigDecimal("2.3"));
        coupon3.setId(1L);
        coupon3.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setRole(Role.USER);
        user.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon3);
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
        owner.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setRole(Role.USER);
        owner.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        owner2.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setRole(Role.USER);
        owner2.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        shoppingCart.setCoupon(coupon2);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user2);
        Optional<ShoppingCart> ofResult2 = Optional.of(shoppingCart);

        Coupon coupon4 = new Coupon();
        coupon4.setActive(true);
        coupon4.setCode("Code");
        coupon4.setDiscountType(DiscountType.PERCENT);
        coupon4.setDiscountValue(new BigDecimal("2.3"));
        coupon4.setId(1L);
        coupon4.setValidUntil(LocalDate.of(1970, 1, 1));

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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon4);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(new ArrayList<>());
        shoppingCart2.setUser(user3);
        when(shoppingCartRepository.saveAndFlush(Mockito.<ShoppingCart>any()))
                .thenReturn(shoppingCart2);
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult2);
        when(userRepository.existsById(Mockito.<Long>any())).thenReturn(true);
        ArrayList<CartItemDto> items2 = new ArrayList<>();
        BigDecimal totalPrice = new BigDecimal("2.3");
        BigDecimal subtotal = new BigDecimal("2.3");

        CartDto cartDto =
                new CartDto(1L, 1L, items2, totalPrice, subtotal, "Coupon Code", new BigDecimal("2.3"));
        when(shoppingCartMapper.toDto(Mockito.<ShoppingCart>any())).thenReturn(cartDto);

        // Act
        CartDto actualApplyCouponResult = couponService.applyCoupon(1L, "Raw Code");

        // Assert
        verify(shoppingCartMapper).toDto(isA(ShoppingCart.class));
        verify(couponRepository).findByCodeIgnoreCase("Raw Code");
        verify(shoppingCartRepository).findByUserId(1L);
        verify(shoppingCartRepository).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepository).existsById(1L);
        assertSame(cartDto, actualApplyCouponResult);
    }

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <ul>
     *   <li>Given {@link ShoppingCartMapper}.
     *   <li>Then return {@code null}.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName("Test applyCoupon(Long, String); given ShoppingCartMapper; then return 'null'")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon_givenShoppingCartMapper_thenReturnNull() {
        // Arrange
        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.now().plusDays(1));
        Optional<Coupon> ofResult = Optional.of(coupon);
        when(couponRepository.findByCodeIgnoreCase(Mockito.<String>any())).thenReturn(ofResult);

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon3 = new Coupon();
        coupon3.setActive(true);
        coupon3.setCode("Code");
        coupon3.setDiscountType(DiscountType.PERCENT);
        coupon3.setDiscountValue(new BigDecimal("2.3"));
        coupon3.setId(1L);
        coupon3.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setRole(Role.USER);
        user.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon3);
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
        owner.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setRole(Role.USER);
        owner.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        owner2.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setRole(Role.USER);
        owner2.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        shoppingCart.setCoupon(coupon2);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user2);
        Optional<ShoppingCart> ofResult2 = Optional.of(shoppingCart);
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult2);
        when(userRepository.existsById(Mockito.<Long>any())).thenReturn(true);

        // Act
        CartDto actualApplyCouponResult = couponService.applyCoupon(1L, "Raw Code");

        // Assert
        verify(couponRepository).findByCodeIgnoreCase("Raw Code");
        verify(shoppingCartRepository).findByUserId(1L);
        verify(userRepository).existsById(1L);
        assertNull(actualApplyCouponResult);
    }

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <ul>
     *   <li>Given {@link ShoppingCartRepository}.
     *   <li>Then throw {@link ResponseStatusException}.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName(
            "Test applyCoupon(Long, String); given ShoppingCartRepository; then throw ResponseStatusException")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon_givenShoppingCartRepository_thenThrowResponseStatusException() {
        // Arrange
        when(userRepository.existsById(Mockito.<Long>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> couponService.applyCoupon(1L, "Raw Code"));
        verify(userRepository).existsById(1L);
    }

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <ul>
     *   <li>Then return couponCode is {@code Code}.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName("Test applyCoupon(Long, String); then return couponCode is 'Code'")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon_thenReturnCouponCodeIsCode() {
        // Arrange
        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.now());
        Optional<Coupon> ofResult = Optional.of(coupon);

        CouponRepository couponRepo = mock(CouponRepository.class);
        when(couponRepo.findByCodeIgnoreCase(Mockito.<String>any())).thenReturn(ofResult);

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon3 = new Coupon();
        coupon3.setActive(true);
        coupon3.setCode("Code");
        coupon3.setDiscountType(DiscountType.PERCENT);
        coupon3.setDiscountValue(new BigDecimal("2.3"));
        coupon3.setId(1L);
        coupon3.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setRole(Role.USER);
        user.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon3);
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
        owner.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setRole(Role.USER);
        owner.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        owner2.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setRole(Role.USER);
        owner2.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        shoppingCart.setCoupon(coupon2);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user2);
        Optional<ShoppingCart> ofResult2 = Optional.of(shoppingCart);

        Coupon coupon4 = new Coupon();
        coupon4.setActive(true);
        coupon4.setCode("Code");
        coupon4.setDiscountType(DiscountType.PERCENT);
        coupon4.setDiscountValue(new BigDecimal("2.3"));
        coupon4.setId(1L);
        coupon4.setValidUntil(LocalDate.now());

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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon4);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(new ArrayList<>());
        shoppingCart2.setUser(user3);

        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        when(cartRepo.saveAndFlush(Mockito.<ShoppingCart>any())).thenReturn(shoppingCart2);
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(ofResult2);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.existsById(Mockito.<Long>any())).thenReturn(true);

        CouponService couponService =
                new CouponService(couponRepo, cartRepo, userRepo, new ShoppingCartMapperImpl());

        // Act
        CartDto actualApplyCouponResult = couponService.applyCoupon(1L, "Raw Code");

        // Assert
        verify(couponRepo).findByCodeIgnoreCase("Raw Code");
        verify(cartRepo).findByUserId(1L);
        verify(cartRepo).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepo).existsById(1L);
        assertEquals("Code", actualApplyCouponResult.couponCode());
        BigDecimal expectedDiscountAmountResult = new BigDecimal("0.00");
        BigDecimal discountAmountResult = actualApplyCouponResult.discountAmount();
        assertEquals(expectedDiscountAmountResult, discountAmountResult);
        assertSame(discountAmountResult, actualApplyCouponResult.subtotal());
        assertSame(discountAmountResult, actualApplyCouponResult.totalPrice());
    }

    /**
     * Test {@link CouponService#applyCoupon(Long, String)}.
     *
     * <ul>
     *   <li>Then return discountAmount is {@link BigDecimal#BigDecimal(String)} with {@code 0.00}.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#applyCoupon(Long, String)}
     */
    @Test
    @DisplayName(
            "Test applyCoupon(Long, String); then return discountAmount is BigDecimal(String) with '0.00'")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.applyCoupon(Long, String)"})
    void testApplyCoupon_thenReturnDiscountAmountIsBigDecimalWith000() {
        // Arrange
        Coupon coupon = new Coupon();
        coupon.setActive(true);
        coupon.setCode("Code");
        coupon.setDiscountType(DiscountType.PERCENT);
        coupon.setDiscountValue(new BigDecimal("2.3"));
        coupon.setId(1L);
        coupon.setValidUntil(LocalDate.now());
        Optional<Coupon> ofResult = Optional.of(coupon);

        CouponRepository couponRepo = mock(CouponRepository.class);
        when(couponRepo.findByCodeIgnoreCase(Mockito.<String>any())).thenReturn(ofResult);

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon3 = new Coupon();
        coupon3.setActive(true);
        coupon3.setCode("Code");
        coupon3.setDiscountType(DiscountType.PERCENT);
        coupon3.setDiscountValue(new BigDecimal("2.3"));
        coupon3.setId(1L);
        coupon3.setValidUntil(LocalDate.of(1970, 1, 1));

        User user = new User();
        user.setEmail("jane.doe@example.org");
        user.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setId(1L);
        user.setNachname("Bella");
        user.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setRole(Role.USER);
        user.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        user.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon3);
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
        owner.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setRole(Role.USER);
        owner.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        owner2.setHausnummer(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPasswort(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setPlz(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setRole(Role.USER);
        owner2.setStrasse(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
        owner2.setTelefon(
                "Dein Warenkorb ist leer. Lege zuerst Artikel hinein, bevor du einen Gutschein einlöst");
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
        shoppingCart.setCoupon(coupon2);
        shoppingCart.setId(1L);
        shoppingCart.setItems(items);
        shoppingCart.setUser(user2);
        Optional<ShoppingCart> ofResult2 = Optional.of(shoppingCart);

        Coupon coupon4 = new Coupon();
        coupon4.setActive(true);
        coupon4.setCode("Code");
        coupon4.setDiscountType(DiscountType.PERCENT);
        coupon4.setDiscountValue(new BigDecimal("2.3"));
        coupon4.setId(1L);
        coupon4.setValidUntil(LocalDate.of(1970, 1, 1));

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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon4);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(new ArrayList<>());
        shoppingCart2.setUser(user3);

        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        when(cartRepo.saveAndFlush(Mockito.<ShoppingCart>any())).thenReturn(shoppingCart2);
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(ofResult2);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.existsById(Mockito.<Long>any())).thenReturn(true);

        CouponService couponService =
                new CouponService(couponRepo, cartRepo, userRepo, new ShoppingCartMapperImpl());

        // Act
        CartDto actualApplyCouponResult = couponService.applyCoupon(1L, "Raw Code");

        // Assert
        verify(couponRepo).findByCodeIgnoreCase("Raw Code");
        verify(cartRepo).findByUserId(1L);
        verify(cartRepo).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepo).existsById(1L);
        BigDecimal expectedDiscountAmountResult = new BigDecimal("0.00");
        BigDecimal discountAmountResult = actualApplyCouponResult.discountAmount();
        assertEquals(expectedDiscountAmountResult, discountAmountResult);
        assertSame(discountAmountResult, actualApplyCouponResult.subtotal());
        assertSame(discountAmountResult, actualApplyCouponResult.totalPrice());
    }

    /**
     * Test {@link CouponService#removeCoupon(Long)}.
     *
     * <p>Method under test: {@link CouponService#removeCoupon(Long)}
     */
    @Test
    @DisplayName("Test removeCoupon(Long)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.removeCoupon(Long)"})
    void testRemoveCoupon() {
        // Arrange
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));
        when(userRepository.existsById(Mockito.<Long>any())).thenReturn(true);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> couponService.removeCoupon(1L));
        verify(shoppingCartRepository).findByUserId(1L);
        verify(userRepository).existsById(1L);
    }

    /**
     * Test {@link CouponService#removeCoupon(Long)}.
     *
     * <p>Method under test: {@link CouponService#removeCoupon(Long)}
     */
    @Test
    @DisplayName("Test removeCoupon(Long)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.removeCoupon(Long)"})
    void testRemoveCoupon2() {
        // Arrange
        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        Optional<ShoppingCart> emptyResult = Optional.empty();
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(emptyResult);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.existsById(Mockito.<Long>any())).thenReturn(true);

        ShoppingCartMapper mapper = mock(ShoppingCartMapper.class);
        ArrayList<CartItemDto> items = new ArrayList<>();
        BigDecimal totalPrice = new BigDecimal("2.3");
        BigDecimal subtotal = new BigDecimal("2.3");

        CartDto cartDto =
                new CartDto(1L, 1L, items, totalPrice, subtotal, "Coupon Code", new BigDecimal("2.3"));
        when(mapper.emptyCart(Mockito.<Long>any())).thenReturn(cartDto);

        CouponService couponService =
                new CouponService(mock(CouponRepository.class), cartRepo, userRepo, mapper);

        // Act
        CartDto actualRemoveCouponResult = couponService.removeCoupon(1L);

        // Assert
        verify(mapper).emptyCart(1L);
        verify(cartRepo).findByUserId(1L);
        verify(userRepo).existsById(1L);
        assertSame(cartDto, actualRemoveCouponResult);
    }

    /**
     * Test {@link CouponService#removeCoupon(Long)}.
     *
     * <p>Method under test: {@link CouponService#removeCoupon(Long)}
     */
    @Test
    @DisplayName("Test removeCoupon(Long)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.removeCoupon(Long)"})
    void testRemoveCoupon3() {
        // Arrange
        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        Optional<ShoppingCart> emptyResult = Optional.empty();
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(emptyResult);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.existsById(Mockito.<Long>any())).thenReturn(true);

        ShoppingCartMapper mapper = mock(ShoppingCartMapper.class);
        when(mapper.emptyCart(Mockito.<Long>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        CouponService couponService =
                new CouponService(mock(CouponRepository.class), cartRepo, userRepo, mapper);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> couponService.removeCoupon(1L));
        verify(mapper).emptyCart(1L);
        verify(cartRepo).findByUserId(1L);
        verify(userRepo).existsById(1L);
    }

    /**
     * Test {@link CouponService#removeCoupon(Long)}.
     *
     * <p>Method under test: {@link CouponService#removeCoupon(Long)}
     */
    @Test
    @DisplayName("Test removeCoupon(Long)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.removeCoupon(Long)"})
    void testRemoveCoupon4() {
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

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon2);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(new ArrayList<>());
        shoppingCart2.setUser(user2);
        when(shoppingCartRepository.saveAndFlush(Mockito.<ShoppingCart>any()))
                .thenReturn(shoppingCart2);
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);
        when(userRepository.existsById(Mockito.<Long>any())).thenReturn(true);
        ArrayList<CartItemDto> items = new ArrayList<>();
        BigDecimal totalPrice = new BigDecimal("2.3");
        BigDecimal subtotal = new BigDecimal("2.3");

        CartDto cartDto =
                new CartDto(1L, 1L, items, totalPrice, subtotal, "Coupon Code", new BigDecimal("2.3"));
        when(shoppingCartMapper.toDto(Mockito.<ShoppingCart>any())).thenReturn(cartDto);

        // Act
        CartDto actualRemoveCouponResult = couponService.removeCoupon(1L);

        // Assert
        verify(shoppingCartMapper).toDto(isA(ShoppingCart.class));
        verify(shoppingCartRepository).findByUserId(1L);
        verify(shoppingCartRepository).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepository).existsById(1L);
        assertSame(cartDto, actualRemoveCouponResult);
    }

    /**
     * Test {@link CouponService#removeCoupon(Long)}.
     *
     * <p>Method under test: {@link CouponService#removeCoupon(Long)}
     */
    @Test
    @DisplayName("Test removeCoupon(Long)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.removeCoupon(Long)"})
    void testRemoveCoupon5() {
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
        when(shoppingCartRepository.saveAndFlush(Mockito.<ShoppingCart>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);
        when(userRepository.existsById(Mockito.<Long>any())).thenReturn(true);

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> couponService.removeCoupon(1L));
        verify(shoppingCartRepository).findByUserId(1L);
        verify(shoppingCartRepository).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepository).existsById(1L);
    }

    /**
     * Test {@link CouponService#removeCoupon(Long)}.
     *
     * <p>Method under test: {@link CouponService#removeCoupon(Long)}
     */
    @Test
    @DisplayName("Test removeCoupon(Long)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.removeCoupon(Long)"})
    void testRemoveCoupon6() {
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

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon2);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(new ArrayList<>());
        shoppingCart2.setUser(user2);
        when(shoppingCartRepository.saveAndFlush(Mockito.<ShoppingCart>any()))
                .thenReturn(shoppingCart2);
        when(shoppingCartRepository.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);
        when(userRepository.existsById(Mockito.<Long>any())).thenReturn(true);
        when(shoppingCartMapper.toDto(Mockito.<ShoppingCart>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> couponService.removeCoupon(1L));
        verify(shoppingCartMapper).toDto(isA(ShoppingCart.class));
        verify(shoppingCartRepository).findByUserId(1L);
        verify(shoppingCartRepository).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepository).existsById(1L);
    }

    /**
     * Test {@link CouponService#removeCoupon(Long)}.
     *
     * <ul>
     *   <li>Given {@link Coupon} (default constructor) Active is {@code false}.
     *   <li>Then return couponCode is {@code null}.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#removeCoupon(Long)}
     */
    @Test
    @DisplayName(
            "Test removeCoupon(Long); given Coupon (default constructor) Active is 'false'; then return couponCode is 'null'")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.removeCoupon(Long)"})
    void testRemoveCoupon_givenCouponActiveIsFalse_thenReturnCouponCodeIsNull() {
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

        Coupon coupon2 = new Coupon();
        coupon2.setActive(false);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon2);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(new ArrayList<>());
        shoppingCart2.setUser(user2);

        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        when(cartRepo.saveAndFlush(Mockito.<ShoppingCart>any())).thenReturn(shoppingCart2);
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.existsById(Mockito.<Long>any())).thenReturn(true);
        CouponRepository couponRepo = mock(CouponRepository.class);

        CouponService couponService =
                new CouponService(couponRepo, cartRepo, userRepo, new ShoppingCartMapperImpl());

        // Act
        CartDto actualRemoveCouponResult = couponService.removeCoupon(1L);

        // Assert
        verify(cartRepo).findByUserId(1L);
        verify(cartRepo).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepo).existsById(1L);
        assertNull(actualRemoveCouponResult.couponCode());
        BigDecimal expectedDiscountAmountResult = new BigDecimal("0.00");
        BigDecimal discountAmountResult = actualRemoveCouponResult.discountAmount();
        assertEquals(expectedDiscountAmountResult, discountAmountResult);
        assertSame(discountAmountResult, actualRemoveCouponResult.subtotal());
        assertSame(discountAmountResult, actualRemoveCouponResult.totalPrice());
    }

    /**
     * Test {@link CouponService#removeCoupon(Long)}.
     *
     * <ul>
     *   <li>Given {@link Coupon} (default constructor) Code is {@code User {}: Gutschein entfernt}.
     *   <li>Then return items size is one.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#removeCoupon(Long)}
     */
    @Test
    @DisplayName(
            "Test removeCoupon(Long); given Coupon (default constructor) Code is 'User {}: Gutschein entfernt'; then return items size is one")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.removeCoupon(Long)"})
    void testRemoveCoupon_givenCouponCodeIsUserGutscheinEntfernt_thenReturnItemsSizeIsOne() {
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

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon3 = new Coupon();
        coupon3.setActive(true);
        coupon3.setCode("User {}: Gutschein entfernt");
        coupon3.setDiscountType(DiscountType.PERCENT);
        coupon3.setDiscountValue(new BigDecimal("2.3"));
        coupon3.setId(1L);
        coupon3.setValidUntil(LocalDate.of(1970, 1, 1));

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("User {}: Gutschein entfernt");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("User {}: Gutschein entfernt");
        user2.setPasswort("User {}: Gutschein entfernt");
        user2.setPlz("User {}: Gutschein entfernt");
        user2.setRole(Role.USER);
        user2.setStrasse("User {}: Gutschein entfernt");
        user2.setTelefon("User {}: Gutschein entfernt");
        user2.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon3);
        cart.setId(1L);
        cart.setItems(new ArrayList<>());
        cart.setUser(user2);

        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(new Restaurant());
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("User {}: Gutschein entfernt");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("User {}: Gutschein entfernt");
        owner.setPasswort("User {}: Gutschein entfernt");
        owner.setPlz("User {}: Gutschein entfernt");
        owner.setRole(Role.USER);
        owner.setStrasse("User {}: Gutschein entfernt");
        owner.setTelefon("User {}: Gutschein entfernt");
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
        owner2.setHausnummer("User {}: Gutschein entfernt");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt("User {}: Gutschein entfernt");
        owner2.setPasswort("User {}: Gutschein entfernt");
        owner2.setPlz("User {}: Gutschein entfernt");
        owner2.setRole(Role.USER);
        owner2.setStrasse("User {}: Gutschein entfernt");
        owner2.setTelefon("User {}: Gutschein entfernt");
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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon2);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(items);
        shoppingCart2.setUser(user3);

        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        when(cartRepo.saveAndFlush(Mockito.<ShoppingCart>any())).thenReturn(shoppingCart2);
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.existsById(Mockito.<Long>any())).thenReturn(true);
        CouponRepository couponRepo = mock(CouponRepository.class);

        CouponService couponService =
                new CouponService(couponRepo, cartRepo, userRepo, new ShoppingCartMapperImpl());

        // Act
        CartDto actualRemoveCouponResult = couponService.removeCoupon(1L);

        // Assert
        verify(cartRepo).findByUserId(1L);
        verify(cartRepo).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepo).existsById(1L);
        List<CartItemDto> itemsResult = actualRemoveCouponResult.items();
        assertEquals(1, itemsResult.size());
        CartItemDto getResult = itemsResult.get(0);
        assertEquals("Bella", getResult.name());
        assertEquals(1, getResult.quantity());
        assertEquals(1L, getResult.id().longValue());
        assertEquals(1L, getResult.itemId().longValue());
        BigDecimal expectedLineTotalResult = new BigDecimal("2.3");
        assertEquals(expectedLineTotalResult, getResult.lineTotal());
        BigDecimal expectedSubtotalResult = new BigDecimal("2.30");
        assertEquals(expectedSubtotalResult, actualRemoveCouponResult.subtotal());
    }

    /**
     * Test {@link CouponService#removeCoupon(Long)}.
     *
     * <ul>
     *   <li>Given {@link Coupon} (default constructor) DiscountType is {@code FIXED_AMOUNT}.
     *   <li>Then return items size is two.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#removeCoupon(Long)}
     */
    @Test
    @DisplayName(
            "Test removeCoupon(Long); given Coupon (default constructor) DiscountType is 'FIXED_AMOUNT'; then return items size is two")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.removeCoupon(Long)"})
    void testRemoveCoupon_givenCouponDiscountTypeIsFixedAmount_thenReturnItemsSizeIsTwo() {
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

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

        Coupon coupon3 = new Coupon();
        coupon3.setActive(true);
        coupon3.setCode("User {}: Gutschein entfernt");
        coupon3.setDiscountType(DiscountType.PERCENT);
        coupon3.setDiscountValue(new BigDecimal("2.3"));
        coupon3.setId(1L);
        coupon3.setValidUntil(LocalDate.of(1970, 1, 1));

        User user2 = new User();
        user2.setEmail("jane.doe@example.org");
        user2.setHausnummer("User {}: Gutschein entfernt");
        user2.setId(1L);
        user2.setNachname("Bella");
        user2.setOrt("User {}: Gutschein entfernt");
        user2.setPasswort("User {}: Gutschein entfernt");
        user2.setPlz("User {}: Gutschein entfernt");
        user2.setRole(Role.USER);
        user2.setStrasse("User {}: Gutschein entfernt");
        user2.setTelefon("User {}: Gutschein entfernt");
        user2.setVorname("Bella");

        ShoppingCart cart = new ShoppingCart();
        cart.setCoupon(coupon3);
        cart.setId(1L);
        cart.setItems(new ArrayList<>());
        cart.setUser(user2);

        Location location = new Location();
        location.setDescription("The characteristics of someone or something");
        location.setId(1L);
        location.setPostalCode(1L);
        location.setRestaurant(new Restaurant());
        location.setStreetName("Bella");

        User owner = new User();
        owner.setEmail("jane.doe@example.org");
        owner.setHausnummer("User {}: Gutschein entfernt");
        owner.setId(1L);
        owner.setNachname("Bella");
        owner.setOrt("User {}: Gutschein entfernt");
        owner.setPasswort("User {}: Gutschein entfernt");
        owner.setPlz("User {}: Gutschein entfernt");
        owner.setRole(Role.USER);
        owner.setStrasse("User {}: Gutschein entfernt");
        owner.setTelefon("User {}: Gutschein entfernt");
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
        owner2.setHausnummer("User {}: Gutschein entfernt");
        owner2.setId(1L);
        owner2.setNachname("Bella");
        owner2.setOrt("User {}: Gutschein entfernt");
        owner2.setPasswort("User {}: Gutschein entfernt");
        owner2.setPlz("User {}: Gutschein entfernt");
        owner2.setRole(Role.USER);
        owner2.setStrasse("User {}: Gutschein entfernt");
        owner2.setTelefon("User {}: Gutschein entfernt");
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

        Coupon coupon4 = new Coupon();
        coupon4.setActive(false);
        coupon4.setCode("Code");
        coupon4.setDiscountType(DiscountType.FIXED_AMOUNT);
        coupon4.setDiscountValue(new BigDecimal("2.3"));
        coupon4.setId(2L);
        coupon4.setValidUntil(LocalDate.of(1970, 1, 1));

        User user3 = new User();
        user3.setEmail("john.smith@example.org");
        user3.setHausnummer("Hausnummer");
        user3.setId(2L);
        user3.setNachname("User {}: Gutschein entfernt");
        user3.setOrt("Ort");
        user3.setPasswort("Passwort");
        user3.setPlz("Plz");
        user3.setRole(Role.ADMIN);
        user3.setStrasse("Strasse");
        user3.setTelefon("Telefon");
        user3.setVorname("User {}: Gutschein entfernt");

        ShoppingCart cart2 = new ShoppingCart();
        cart2.setCoupon(coupon4);
        cart2.setId(2L);
        cart2.setItems(new ArrayList<>());
        cart2.setUser(user3);

        Location location3 = new Location();
        location3.setDescription("User {}: Gutschein entfernt");
        location3.setId(2L);
        location3.setPostalCode(2L);
        location3.setRestaurant(new Restaurant());
        location3.setStreetName("User {}: Gutschein entfernt");

        User owner3 = new User();
        owner3.setEmail("john.smith@example.org");
        owner3.setHausnummer("Hausnummer");
        owner3.setId(2L);
        owner3.setNachname("User {}: Gutschein entfernt");
        owner3.setOrt("Ort");
        owner3.setPasswort("Passwort");
        owner3.setPlz("Plz");
        owner3.setRole(Role.ADMIN);
        owner3.setStrasse("Strasse");
        owner3.setTelefon("Telefon");
        owner3.setVorname("User {}: Gutschein entfernt");

        Restaurant restaurant3 = new Restaurant();
        restaurant3.setId(2L);
        restaurant3.setLocation(location3);
        restaurant3.setName("User {}: Gutschein entfernt");
        restaurant3.setOwner(owner3);

        Dish dish2 = new Dish();
        dish2.setAvailable(false);
        dish2.setDescription("User {}: Gutschein entfernt");
        dish2.setId(2L);
        dish2.setName("User {}: Gutschein entfernt");
        dish2.setPrice(new BigDecimal("2.3"));
        dish2.setRestaurant(restaurant3);

        Location location4 = new Location();
        location4.setDescription("User {}: Gutschein entfernt");
        location4.setId(2L);
        location4.setPostalCode(2L);
        location4.setRestaurant(new Restaurant());
        location4.setStreetName("User {}: Gutschein entfernt");

        User owner4 = new User();
        owner4.setEmail("john.smith@example.org");
        owner4.setHausnummer("Hausnummer");
        owner4.setId(2L);
        owner4.setNachname("User {}: Gutschein entfernt");
        owner4.setOrt("Ort");
        owner4.setPasswort("Passwort");
        owner4.setPlz("Plz");
        owner4.setRole(Role.ADMIN);
        owner4.setStrasse("Strasse");
        owner4.setTelefon("Telefon");
        owner4.setVorname("User {}: Gutschein entfernt");

        Restaurant restaurant4 = new Restaurant();
        restaurant4.setId(2L);
        restaurant4.setLocation(location4);
        restaurant4.setName("User {}: Gutschein entfernt");
        restaurant4.setOwner(owner4);

        Menu menu2 = new Menu();
        menu2.setAvailable(false);
        menu2.setDescription("User {}: Gutschein entfernt");
        menu2.setId(2L);
        menu2.setName("User {}: Gutschein entfernt");
        menu2.setPrice(new BigDecimal("2.3"));
        menu2.setRestaurant(restaurant4);

        CartItem cartItem2 = new CartItem();
        cartItem2.setCart(cart2);
        cartItem2.setDish(dish2);
        cartItem2.setId(2L);
        cartItem2.setMenu(menu2);
        cartItem2.setQuantity(2);

        ArrayList<CartItem> items = new ArrayList<>();
        items.add(cartItem2);
        items.add(cartItem);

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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon2);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(items);
        shoppingCart2.setUser(user4);

        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        when(cartRepo.saveAndFlush(Mockito.<ShoppingCart>any())).thenReturn(shoppingCart2);
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.existsById(Mockito.<Long>any())).thenReturn(true);
        CouponRepository couponRepo = mock(CouponRepository.class);

        CouponService couponService =
                new CouponService(couponRepo, cartRepo, userRepo, new ShoppingCartMapperImpl());

        // Act
        CartDto actualRemoveCouponResult = couponService.removeCoupon(1L);

        // Assert
        verify(cartRepo).findByUserId(1L);
        verify(cartRepo).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepo).existsById(1L);
        List<CartItemDto> itemsResult = actualRemoveCouponResult.items();
        assertEquals(2, itemsResult.size());
        CartItemDto getResult = itemsResult.get(1);
        assertEquals("Bella", getResult.name());
        CartItemDto getResult2 = itemsResult.get(0);
        assertEquals("User {}: Gutschein entfernt", getResult2.name());
        assertEquals(1, getResult.quantity());
        assertEquals(1L, getResult.id().longValue());
        assertEquals(1L, getResult.itemId().longValue());
        assertEquals(2, getResult2.quantity());
        assertEquals(2L, getResult2.id().longValue());
        assertEquals(2L, getResult2.itemId().longValue());
        assertEquals(CartItemType.DISH, getResult.type());
        BigDecimal expectedLineTotalResult = new BigDecimal("2.3");
        assertEquals(expectedLineTotalResult, getResult.lineTotal());
        BigDecimal expectedUnitPriceResult = new BigDecimal("2.3");
        assertEquals(expectedUnitPriceResult, getResult.unitPrice());
        BigDecimal expectedLineTotalResult2 = new BigDecimal("4.6");
        assertEquals(expectedLineTotalResult2, getResult2.lineTotal());
        BigDecimal expectedSubtotalResult = new BigDecimal("6.90");
        assertEquals(expectedSubtotalResult, actualRemoveCouponResult.subtotal());
    }

    /**
     * Test {@link CouponService#removeCoupon(Long)}.
     *
     * <ul>
     *   <li>Given {@link Coupon} (default constructor) ValidUntil is now.
     *   <li>Then return couponCode is {@code Code}.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#removeCoupon(Long)}
     */
    @Test
    @DisplayName(
            "Test removeCoupon(Long); given Coupon (default constructor) ValidUntil is now; then return couponCode is 'Code'")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.removeCoupon(Long)"})
    void testRemoveCoupon_givenCouponValidUntilIsNow_thenReturnCouponCodeIsCode() {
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

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.now());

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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon2);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(new ArrayList<>());
        shoppingCart2.setUser(user2);

        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        when(cartRepo.saveAndFlush(Mockito.<ShoppingCart>any())).thenReturn(shoppingCart2);
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.existsById(Mockito.<Long>any())).thenReturn(true);
        CouponRepository couponRepo = mock(CouponRepository.class);

        CouponService couponService =
                new CouponService(couponRepo, cartRepo, userRepo, new ShoppingCartMapperImpl());

        // Act
        CartDto actualRemoveCouponResult = couponService.removeCoupon(1L);

        // Assert
        verify(cartRepo).findByUserId(1L);
        verify(cartRepo).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepo).existsById(1L);
        assertEquals("Code", actualRemoveCouponResult.couponCode());
        BigDecimal expectedDiscountAmountResult = new BigDecimal("0.00");
        BigDecimal discountAmountResult = actualRemoveCouponResult.discountAmount();
        assertEquals(expectedDiscountAmountResult, discountAmountResult);
        assertSame(discountAmountResult, actualRemoveCouponResult.subtotal());
        assertSame(discountAmountResult, actualRemoveCouponResult.totalPrice());
    }

    /**
     * Test {@link CouponService#removeCoupon(Long)}.
     *
     * <ul>
     *   <li>Given {@link Coupon} (default constructor) ValidUntil is {@code null}.
     *   <li>Then return couponCode is {@code Code}.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#removeCoupon(Long)}
     */
    @Test
    @DisplayName(
            "Test removeCoupon(Long); given Coupon (default constructor) ValidUntil is 'null'; then return couponCode is 'Code'")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.removeCoupon(Long)"})
    void testRemoveCoupon_givenCouponValidUntilIsNull_thenReturnCouponCodeIsCode() {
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

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(null);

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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon2);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(new ArrayList<>());
        shoppingCart2.setUser(user2);

        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        when(cartRepo.saveAndFlush(Mockito.<ShoppingCart>any())).thenReturn(shoppingCart2);
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.existsById(Mockito.<Long>any())).thenReturn(true);
        CouponRepository couponRepo = mock(CouponRepository.class);

        CouponService couponService =
                new CouponService(couponRepo, cartRepo, userRepo, new ShoppingCartMapperImpl());

        // Act
        CartDto actualRemoveCouponResult = couponService.removeCoupon(1L);

        // Assert
        verify(cartRepo).findByUserId(1L);
        verify(cartRepo).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepo).existsById(1L);
        assertEquals("Code", actualRemoveCouponResult.couponCode());
        BigDecimal expectedDiscountAmountResult = new BigDecimal("0.00");
        BigDecimal discountAmountResult = actualRemoveCouponResult.discountAmount();
        assertEquals(expectedDiscountAmountResult, discountAmountResult);
        assertSame(discountAmountResult, actualRemoveCouponResult.subtotal());
        assertSame(discountAmountResult, actualRemoveCouponResult.totalPrice());
    }

    /**
     * Test {@link CouponService#removeCoupon(Long)}.
     *
     * <ul>
     *   <li>Given {@link ShoppingCartRepository}.
     *   <li>Then throw {@link ResponseStatusException}.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#removeCoupon(Long)}
     */
    @Test
    @DisplayName(
            "Test removeCoupon(Long); given ShoppingCartRepository; then throw ResponseStatusException")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.removeCoupon(Long)"})
    void testRemoveCoupon_givenShoppingCartRepository_thenThrowResponseStatusException() {
        // Arrange
        when(userRepository.existsById(Mockito.<Long>any()))
                .thenThrow(new ResponseStatusException(HttpStatus.OK));

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> couponService.removeCoupon(1L));
        verify(userRepository).existsById(1L);
    }

    /**
     * Test {@link CouponService#removeCoupon(Long)}.
     *
     * <ul>
     *   <li>Given {@link UserRepository} {@link UserRepository#existsById(Object)} return {@code
     *       false}.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#removeCoupon(Long)}
     */
    @Test
    @DisplayName("Test removeCoupon(Long); given UserRepository existsById(Object) return 'false'")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.removeCoupon(Long)"})
    void testRemoveCoupon_givenUserRepositoryExistsByIdReturnFalse() {
        // Arrange
        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.existsById(Mockito.<Long>any())).thenReturn(false);
        CouponService couponService =
                new CouponService(
                        mock(CouponRepository.class),
                        mock(ShoppingCartRepository.class),
                        userRepo,
                        mock(ShoppingCartMapper.class));

        // Act and Assert
        assertThrows(ResponseStatusException.class, () -> couponService.removeCoupon(1L));
        verify(userRepo).existsById(1L);
    }

    /**
     * Test {@link CouponService#removeCoupon(Long)}.
     *
     * <ul>
     *   <li>Then return discountAmount is {@link BigDecimal#BigDecimal(String)} with {@code 0.00}.
     * </ul>
     *
     * <p>Method under test: {@link CouponService#removeCoupon(Long)}
     */
    @Test
    @DisplayName(
            "Test removeCoupon(Long); then return discountAmount is BigDecimal(String) with '0.00'")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"CartDto CouponService.removeCoupon(Long)"})
    void testRemoveCoupon_thenReturnDiscountAmountIsBigDecimalWith000() {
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

        Coupon coupon2 = new Coupon();
        coupon2.setActive(true);
        coupon2.setCode("Code");
        coupon2.setDiscountType(DiscountType.PERCENT);
        coupon2.setDiscountValue(new BigDecimal("2.3"));
        coupon2.setId(1L);
        coupon2.setValidUntil(LocalDate.of(1970, 1, 1));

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

        ShoppingCart shoppingCart2 = new ShoppingCart();
        shoppingCart2.setCoupon(coupon2);
        shoppingCart2.setId(1L);
        shoppingCart2.setItems(new ArrayList<>());
        shoppingCart2.setUser(user2);

        ShoppingCartRepository cartRepo = mock(ShoppingCartRepository.class);
        when(cartRepo.saveAndFlush(Mockito.<ShoppingCart>any())).thenReturn(shoppingCart2);
        when(cartRepo.findByUserId(Mockito.<Long>any())).thenReturn(ofResult);

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.existsById(Mockito.<Long>any())).thenReturn(true);
        CouponRepository couponRepo = mock(CouponRepository.class);

        CouponService couponService =
                new CouponService(couponRepo, cartRepo, userRepo, new ShoppingCartMapperImpl());

        // Act
        CartDto actualRemoveCouponResult = couponService.removeCoupon(1L);

        // Assert
        verify(cartRepo).findByUserId(1L);
        verify(cartRepo).saveAndFlush(isA(ShoppingCart.class));
        verify(userRepo).existsById(1L);
        BigDecimal expectedDiscountAmountResult = new BigDecimal("0.00");
        BigDecimal discountAmountResult = actualRemoveCouponResult.discountAmount();
        assertEquals(expectedDiscountAmountResult, discountAmountResult);
        assertSame(discountAmountResult, actualRemoveCouponResult.subtotal());
        assertSame(discountAmountResult, actualRemoveCouponResult.totalPrice());
    }
}
