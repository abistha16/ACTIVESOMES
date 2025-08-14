package com.exosomes.web.dto;
public record CreateOrderResponse(Long orderId, String clientSecret, String fedexTracking) {}
