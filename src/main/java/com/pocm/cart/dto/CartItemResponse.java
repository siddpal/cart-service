package com.pocm.cart.dto;

public record CartItemResponse(Long id,
    String sku,
    int quantity) {
}
