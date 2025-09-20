package com.pocm.cart.dto;

import java.util.List;
import java.util.UUID;

public record CartResponse(Long id,
    UUID userId,
    List<CartItemResponse> items) {
}
