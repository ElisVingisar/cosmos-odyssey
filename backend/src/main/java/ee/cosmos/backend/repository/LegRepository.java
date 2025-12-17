package ee.cosmos.backend.repository;

import ee.cosmos.backend.entity.Leg;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LegRepository extends JpaRepository<Leg, String> {
    List<Leg> findByPriceListId(String priceListId);
}
