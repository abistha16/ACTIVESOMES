package com.exosomes.service;
import com.stripe.Stripe;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.model.PaymentIntent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class StripePaymentService {
  public StripePaymentService(@Value("${app.stripe.secretKey}") String key){
    Stripe.apiKey = key;
  }
  public PaymentIntent createPaymentIntent(BigDecimal amount, String currency) throws Exception {
    long cents = amount.movePointRight(2).longValueExact();
    PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
      .setAmount(cents)
      .setCurrency(currency)
      .build();
    return PaymentIntent.create(params);
  }
}
