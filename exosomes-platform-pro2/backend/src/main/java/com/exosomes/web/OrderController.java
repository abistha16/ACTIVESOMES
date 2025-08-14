package com.exosomes.web;
import com.exosomes.domain.*;
import com.exosomes.repo.*;
import com.exosomes.service.*;
import com.exosomes.web.dto.*;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
  private final OrderRepository orderRepo;
  private final ProductRepository productRepo;
  private final CompanyProductRepository cpRepo;
  private final JwtCompanyResolver resolver;
  private final StripePaymentService stripe;
  private final FedExService fedEx;
  private final KafkaOrderProducer producer; private final MailInvoiceService mail;

  public OrderController(OrderRepository orderRepo, ProductRepository productRepo, CompanyProductRepository cpRepo,
                         JwtCompanyResolver resolver, StripePaymentService stripe, FedExService fedEx, KafkaOrderProducer producer, MailInvoiceService mail){
    this.orderRepo = orderRepo; this.productRepo = productRepo; this.cpRepo = cpRepo;
    this.resolver = resolver; this.stripe = stripe; this.fedEx = fedEx; this.producer = producer; this.mail = mail;
  }

  @PostMapping
  @Transactional
  public CreateOrderResponse create(@Valid @RequestBody CreateOrderRequest req, Authentication auth) throws Exception {
    Long companyId = resolver.companyId(auth);
    String email = resolver.email(auth);
    if(companyId == null) throw new RuntimeException("No company_id in token");

    List<Long> allowed = cpRepo.findProductIdsByCompanyId(companyId);
    Map<Long, Product> products = productRepo.findAllById(allowed).stream().collect(java.util.stream.Collectors.toMap(Product::getId, p->p));

    BigDecimal total = BigDecimal.ZERO;
    List<OrderItem> items = new ArrayList<>();
    for(var it : req.items()){
      Product p = products.get(it.productId());
      if(p == null) throw new RuntimeException("Product not available for your company: " + it.productId());
      BigDecimal line = p.getPrice().multiply(BigDecimal.valueOf(it.quantity()));
      total = total.add(line);
      items.add(OrderItem.builder()
        .productId(p.getId()).name(p.getName())
        .quantity(it.quantity()).unitPrice(p.getPrice()).lineTotal(line)
        .build());
    }

    var intent = stripe.createPaymentIntent(total, req.currency());

    Order order = Order.builder()
      .companyId(companyId).buyerEmail(email).total(total).currency(req.currency())
      .paymentIntentId(intent.getId()).dryIce(req.dryIce()).createdAt(OffsetDateTime.now())
      .build();
    order.setItems(items);
    items.forEach(i -> i.setOrder(order));
    order = orderRepo.save(order);

    // FedEx label (stubbed)
    Map<String,Object> payload = new HashMap<>();
    payload.put("orderId", order.getId());
    payload.putAll(Map.of("name", req.shippingName(), "line1", req.shippingLine1(), "line2", req.shippingLine2(), "city", req.shippingCity(), "state", req.shippingState(), "postal", req.shippingPostal(), "country", req.shippingCountry()));
    String tracking = fedEx.createLabel(payload, req.dryIce());
    order.setFedexTrackingNumber(tracking);

    // Publish to Kafka
    producer.publish("orders", String.valueOf(order.getId()),
      "{"orderId":"+order.getId()+","total":""+total+"","tracking":""+tracking+""}");

    
    // Email invoice
    var itemsForPdf = items.stream().map(i -> java.util.Map.<String,Object>of(
      "name", i.getName(), "qty", i.getQuantity(), "unit", i.getUnitPrice(), "line", i.getLineTotal()
    )).toList();
    byte[] pdf = mail.makeInvoicePdf(order.getId(), "Company "+companyId, itemsForPdf, total);
    mail.sendOrderConfirmation(email, order.getId(), total, pdf);

    return new CreateOrderResponse(order.getId(), intent.getClientSecret(), tracking);
                
  }
}
