package com.pocm.cart.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.pocm.cart.entity.Cart;
import com.pocm.cart.entity.CartItem;
import com.pocm.cart.repository.CartItemRepository;
import com.pocm.cart.repository.CartRepository;

@Service
public class CartService {
  private final CartRepository cartRepository;
  private final CartItemRepository cartItemRepository;

  public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository) {
    this.cartItemRepository = cartItemRepository;
    this.cartRepository = cartRepository;
  }

  public Cart getOrCreateCart(UUID userId) {
    return cartRepository.findByUserId(userId)
        .orElseGet(() -> {
          Cart cart = new Cart();
          cart.setUserId(userId);
          return cartRepository.save(cart);
        });
  }

  public Cart addItem(UUID userId, String sku, int quantity) {
    Cart cart = getOrCreateCart(userId);

    // Check if the item already exists in the cart
    Optional<CartItem> existingItem = cart.getItems().stream()
        .filter(item -> item.getSku().equals(sku))
        .findFirst();

    if (existingItem.isPresent()) {
      // If it exists, increase the quantity
      CartItem item = existingItem.get();
      item.setQuantity(item.getQuantity() + quantity);
    } else {
      // If it does not exist, create a new CartItem
      CartItem item = new CartItem();
      item.setCart(cart);
      item.setSku(sku);
      item.setQuantity(quantity);
      cart.getItems().add(item);
    }

    // Save and return the updated cart
    return cartRepository.save(cart);
  }

  public void removeItem(Long itemId) {
    cartItemRepository.deleteById(itemId);
  }
}
