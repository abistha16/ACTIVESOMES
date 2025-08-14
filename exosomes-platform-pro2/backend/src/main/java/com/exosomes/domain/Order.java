package com.exosomes.domain;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

@Entity @Data @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name="orders")
public class Order {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
  private Long id;
  private Long companyId;
  private String buyerEmail;
  private BigDecimal total;
  private String currency;
  private String paymentIntentId;
  private String fedexTrackingNumber;
  private Boolean dryIce;
  private OffsetDateTime createdAt;
  @OneToMany(mappedBy="order", cascade=CascadeType.ALL, orphanRemoval=true)
  private List<OrderItem> items = new ArrayList<>();
}
