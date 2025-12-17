package ee.cosmos.backend.repository;

import ee.cosmos.backend.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, String> {
    
}
