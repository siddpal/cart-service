package com.pocm.cart;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;

import com.pocm.cart.entity.Cart;
import com.pocm.cart.entity.CartItem;
import com.pocm.cart.repository.CartItemRepository;
import com.pocm.cart.repository.CartRepository;
import com.pocm.cart.service.CartService;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CartApplicationTests {

	private CartRepository cartRepository;
	private CartItemRepository cartItemRepository;
	private CartService cartService;

	@BeforeEach
	void setUp() {
		cartRepository = Mockito.mock(CartRepository.class);
		cartItemRepository = Mockito.mock(CartItemRepository.class);
		cartService = new CartService(cartRepository, cartItemRepository);
	}

	@Test
	void addItem_ShouldCreateNewItem_WhenSkuDoesNotExist() {
		UUID userId = UUID.randomUUID();
		Cart emptyCart = new Cart();
		emptyCart.setUserId(userId);
		emptyCart.setItems(new ArrayList<>());

		when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(emptyCart));
		when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Cart result = cartService.addItem(userId, "SKU123", 2);

		assertNotNull(result, "The cart should not be null after adding an item");
		assertEquals(userId, result.getUserId(), "The cart should belong to the correct user");
		assertEquals(1, result.getItems().size(), "The cart should contain exactly one item after adding");

		CartItem item = result.getItems().get(0);

		assertEquals("SKU123", item.getSku(), "The item's SKU should be 'SKU123'");
		assertEquals(2, item.getQuantity(), "The item's quantity should be 2");
	}

	@Test
	void addItem_ShouldMergeItem_WhenSkuAlreadyExists() {
		UUID userId = UUID.randomUUID();
		Cart cart = new Cart();
		cart.setUserId(userId);

		CartItem existingItem = new CartItem();
		existingItem.setSku("SKU123");
		existingItem.setQuantity(3);
		existingItem.setCart(cart);

		cart.setItems(new ArrayList<>(List.of(existingItem)));

		when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));
		when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Cart result = cartService.addItem(userId, "SKU123", 2);

		assertEquals(1, result.getItems().size(), "Cart should still have one item after merging SKU");
		assertEquals("SKU123", result.getItems().get(0).getSku(), "The SKU should remain 'SKU123' after merging");
		assertEquals(5, result.getItems().get(0).getQuantity(), "The quantity should be updated to 5 after adding 2 more");
	}

	@Test
	void addItem_ShouldAddSeparateItems_WhenSkusAreDifferent() {
		UUID userId = UUID.randomUUID();
		Cart cart = new Cart();
		cart.setUserId(userId);
		cart.setItems(new ArrayList<>());

		when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));
		when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Cart result1 = cartService.addItem(userId, "SKU123", 1);
		Cart result2 = cartService.addItem(userId, "SKU456", 2);

		assertEquals(2, result2.getItems().size(), "Cart should have two items after adding different SKUs");

		List<String> actualSkus = result2.getItems().stream().map(CartItem::getSku).toList();
		assertTrue(actualSkus.contains("SKU123"), "Cart should contain SKU 'SKU123'");
		assertTrue(actualSkus.contains("SKU456"), "Cart should contain SKU 'SKU456'");
	}

	@Test
	void addItem_ShouldCreateCart_WhenCartDoesNotExist() {
		UUID userId = UUID.randomUUID();

		when(cartRepository.findByUserId(userId)).thenReturn(Optional.empty());
		when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Cart result = cartService.addItem(userId, "SKU123", 1);

		assertNotNull(result, "A new cart should be created when none exists");
		assertEquals(userId, result.getUserId(), "The new cart should have the correct user ID");
		assertEquals(1, result.getItems().size(), "The new cart should have one item after adding");
		assertEquals("SKU123", result.getItems().get(0).getSku(), "The item should have the correct SKU");
		assertEquals(1, result.getItems().get(0).getQuantity(), "The item should have the correct quantity");
	}

}
