package com.pocm.cart.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pocm.cart.dto.AddItemRequest;
import com.pocm.cart.dto.CartItemResponse;
import com.pocm.cart.dto.CartResponse;
import com.pocm.cart.entity.Cart;
import com.pocm.cart.service.CartService;

import jakarta.validation.Valid;

import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/cart")
public class CartController {
  private final CartService cartService;

  public CartController(CartService cartService) {
    this.cartService = cartService;
  }

  @GetMapping
  public ResponseEntity<CartResponse> getCart(@RequestHeader("X-User-Id") UUID userId) {
    Cart cart = cartService.getOrCreateCart(userId);

    var items = cart.getItems().stream()
        .map(item -> new CartItemResponse(item.getId(), item.getSku(), item.getQuantity()))
        .collect(Collectors.toList());

    return ResponseEntity.ok(new CartResponse(cart.getId(), cart.getUserId(), items));
  }

  @PostMapping("/items")
  public ResponseEntity<CartResponse> addItem(@RequestHeader("X-User-Id") UUID userId,
      @Valid @RequestBody AddItemRequest request) {
    Cart cart = cartService.addItem(userId, request.sku(), request.quantity());

    var items = cart.getItems().stream()
        .map(item -> new CartItemResponse(item.getId(), item.getSku(), item.getQuantity()))
        .collect(Collectors.toList());

    return ResponseEntity.ok(new CartResponse(cart.getId(), cart.getUserId(), items));
  }

  @DeleteMapping("/items/{itemId}")
  public ResponseEntity<Void> removeItem(@PathVariable Long itemId) {
    cartService.removeItem(itemId);
    return ResponseEntity.noContent().build();
  }

}
