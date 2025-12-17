package ee.cosmos.backend.repository;

import java.util.List;

import ee.cosmos.backend.entity.PriceList;
import ee.cosmos.backend.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByPriceList(PriceList priceList);

    void deleteByPriceList(PriceList priceList);
}
