package com.exosomes.domain;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderItem {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
  private Long id;
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="order_id")
  private Order order;
  private Long productId;
  private String name;
  private Integer quantity;
  private BigDecimal unitPrice;
  private BigDecimal lineTotal;
}
