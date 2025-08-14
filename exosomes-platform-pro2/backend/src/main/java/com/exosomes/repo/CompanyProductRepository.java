package com.exosomes.repo;
import com.exosomes.domain.CompanyProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface CompanyProductRepository extends JpaRepository<CompanyProduct,Long>{
  @Query("select cp.product.id from CompanyProduct cp where cp.company.id = :companyId")
  List<Long> findProductIdsByCompanyId(Long companyId);
}
