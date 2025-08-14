package com.exosomes.domain;
import jakarta.persistence.*;
import lombok.*;

@Entity @Data @NoArgsConstructor @AllArgsConstructor @Builder
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"company_id","product_id"}))
public class CompanyProduct {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
  private Long id;
  @ManyToOne(fetch=FetchType.LAZY) private Company company;
  @ManyToOne(fetch=FetchType.LAZY) private Product product;
}
