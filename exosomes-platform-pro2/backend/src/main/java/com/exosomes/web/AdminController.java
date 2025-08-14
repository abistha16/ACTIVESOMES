package com.exosomes.web;

import com.exosomes.domain.Company;
import com.exosomes.domain.CompanyProduct;
import com.exosomes.domain.Product;
import com.exosomes.repo.CompanyProductRepository;
import com.exosomes.repo.CompanyRepository;
import com.exosomes.repo.ProductRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
  private final CompanyRepository companyRepo;
  private final ProductRepository productRepo;
  private final CompanyProductRepository cpRepo;

  public AdminController(CompanyRepository companyRepo, ProductRepository productRepo, CompanyProductRepository cpRepo){
    this.companyRepo = companyRepo; this.productRepo = productRepo; this.cpRepo = cpRepo;
  }

  @GetMapping("/companies") @PreAuthorize("hasRole('ADMIN')")
  public List<Company> companies(){ return companyRepo.findAll(); }

  @PostMapping("/companies") @PreAuthorize("hasRole('ADMIN')")
  public Company addCompany(@RequestBody Company c){ return companyRepo.save(c); }

  @GetMapping("/products") @PreAuthorize("hasRole('ADMIN')")
  public List<Product> products(){ return productRepo.findAll(); }

  @PostMapping("/products") @PreAuthorize("hasRole('ADMIN')")
  public Product addProduct(@RequestBody Product p){ return productRepo.save(p); }

  @PostMapping("/assign") @PreAuthorize("hasRole('ADMIN')")
  public CompanyProduct assign(@RequestParam Long companyId, @RequestParam Long productId){
    CompanyProduct cp = CompanyProduct.builder()
      .company(companyRepo.getReferenceById(companyId))
      .product(productRepo.getReferenceById(productId)).build();
    return cpRepo.save(cp);
  }
}
