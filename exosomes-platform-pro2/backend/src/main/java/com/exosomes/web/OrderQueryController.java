package com.exosomes.web;

import com.exosomes.domain.Order;
import com.exosomes.repo.OrderRepository;
import com.exosomes.service.JwtCompanyResolver;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderQueryController {
  private final OrderRepository orderRepo;
  private final JwtCompanyResolver resolver;
  public OrderQueryController(OrderRepository orderRepo, JwtCompanyResolver resolver){
    this.orderRepo = orderRepo; this.resolver = resolver;
  }

  @GetMapping("/my")
  public List<Order> myOrders(Authentication auth){
    Long cid = resolver.companyId(auth);
    return orderRepo.findAll().stream().filter(o -> o.getCompanyId().equals(cid)).toList();
  }
}
