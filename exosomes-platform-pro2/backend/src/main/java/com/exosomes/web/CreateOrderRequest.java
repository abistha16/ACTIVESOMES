package com.exosomes.web;
import jakarta.validation.constraints.*;
import java.util.List;
public record CreateOrderRequest(
  @NotBlank String currency,
  @NotNull Boolean dryIce,
  @NotEmpty List<OrderItemRequest> items,
  @NotBlank String shippingName,
  @NotBlank String shippingLine1,
  String shippingLine2,
  @NotBlank String shippingCity,
  @NotBlank String shippingState,
  @NotBlank String shippingPostal,
  @NotBlank String shippingCountry
){
}
