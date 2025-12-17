package ee.cosmos.backend.repository;

import ee.cosmos.backend.entity.Planet;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanetRepository extends JpaRepository<Planet, String> {
    Optional<Planet> findByName(String name);
}
