package ee.cosmos.backend.repository;

import ee.cosmos.backend.entity.PriceList;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriceListRepository extends JpaRepository<PriceList, String> {
    
}
