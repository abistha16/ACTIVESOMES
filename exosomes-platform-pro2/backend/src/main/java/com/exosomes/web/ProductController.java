package com.exosomes.web;
import com.exosomes.repo.*;
import com.exosomes.web.dto.ProductDto;
import com.exosomes.domain.Product;
import com.exosomes.service.JwtCompanyResolver;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {
  private final ProductRepository productRepo;
  private final CompanyProductRepository cpRepo;
  private final JwtCompanyResolver resolver;

  public ProductController(ProductRepository productRepo, CompanyProductRepository cpRepo, JwtCompanyResolver resolver){
    this.productRepo = productRepo; this.cpRepo = cpRepo; this.resolver = resolver;
  }

  @GetMapping
  public List<ProductDto> list(Authentication auth){
    Long companyId = resolver.companyId(auth);
    if(companyId == null) return List.of();
    List<Long> ids = cpRepo.findProductIdsByCompanyId(companyId);
    return productRepo.findAllById(ids).stream()
      .map(p -> new ProductDto(p.getId(), p.getSku(), p.getName(), p.getDescription(), p.getPrice()))
      .toList();
  }
}
