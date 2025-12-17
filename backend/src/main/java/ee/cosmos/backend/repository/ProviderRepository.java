package ee.cosmos.backend.repository;

import ee.cosmos.backend.entity.Provider;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProviderRepository extends JpaRepository<Provider, String> {
    
}