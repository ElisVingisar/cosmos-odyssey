package ee.cosmos.backend.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import ee.cosmos.backend.dto.ReservationRequestDTO;
import ee.cosmos.backend.dto.ReservationResponseDTO;
import ee.cosmos.backend.dto.RouteDTO;
import ee.cosmos.backend.entity.PriceList;
import ee.cosmos.backend.entity.Reservation;
import ee.cosmos.backend.repository.ReservationRepository;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private RouteService routeService;

    @Autowired
    private PriceListService priceListService;

    public ReservationResponseDTO createReservation(ReservationRequestDTO request) {
        validateRequest(request);

        PriceList priceList = priceListService.findById(request.getPriceListId());
        if (priceList == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected price list is no longer available.");
        }

        ensurePriceListActive(priceList);

        List<RouteDTO> routes = routeService.findAllRoutes(
            request.getFromPlanet(),
            request.getToPlanet(),
            priceList.getId()
        );

        for (int i = 0; i < routes.size(); i++) {
            RouteDTO route = routes.get(i);
            route.setRouteNumber(i + 1);
            route.setPriceListId(priceList.getId());
            route.setPriceListValidUntil(priceList.getValidUntil());
            route.setFromPlanet(request.getFromPlanet());
            route.setToPlanet(request.getToPlanet());
        }

        RouteDTO selectedRoute = routes.stream()
            .filter(route -> route.getRouteNumber() == request.getRouteNumber())
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Selected route is no longer available. Please search again."
            ));

        Reservation reservation = new Reservation(
            request.getFirstName(),
            request.getLastName(),
            selectedRoute.getTotalPrice(),
            selectedRoute.getTotalTravelTimeMs(),
            selectedRoute.getTotalDistance(),
            selectedRoute.getStops(),
            selectedRoute.getPath(),
            new ArrayList<>(selectedRoute.getCompaniesUsed() != null ? selectedRoute.getCompaniesUsed() : Collections.emptyList()),
            request.getFromPlanet(),
            request.getToPlanet(),
            priceList
        );

        Reservation saved = reservationRepository.save(reservation);
        return toResponseDTO(saved);
    }

    public List<ReservationResponseDTO> getReservationsForPriceList(String priceListId) {
        if (priceListId != null && !priceListId.isBlank()) {
            PriceList priceList = priceListService.findById(priceListId);
            if (priceList == null) {
                return Collections.emptyList();
            }
            return reservationRepository.findByPriceList(priceList)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
        }

        return reservationRepository.findAll().stream()
            .sorted(Comparator.comparing(Reservation::getId).reversed())
            .map(this::toResponseDTO)
            .collect(Collectors.toList());
    }

    private void validateRequest(ReservationRequestDTO request) {
        if (request.getFirstName() == null || request.getFirstName().isBlank()
            || request.getLastName() == null || request.getLastName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "First and last name are required.");
        }

        if (request.getFromPlanet() == null || request.getToPlanet() == null
            || request.getFromPlanet().isBlank() || request.getToPlanet().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Origin and destination are required.");
        }

        if (request.getRouteNumber() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid route selection.");
        }

        if (request.getPriceListId() == null || request.getPriceListId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pricelist id is missing.");
        }
    }

    private void ensurePriceListActive(PriceList priceList) {
        Instant validUntil = Instant.parse(priceList.getValidUntil());
        if (Instant.now().isAfter(validUntil)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "This pricelist has expired. Please search again to get the latest routes."
            );
        }
    }

    private ReservationResponseDTO toResponseDTO(Reservation reservation) {
        ReservationResponseDTO dto = new ReservationResponseDTO();
        dto.setId(reservation.getId());
        dto.setFirstName(reservation.getFirstName());
        dto.setLastName(reservation.getLastName());
        dto.setRoutePath(reservation.getRoutePath());
        dto.setCompaniesUsed(reservation.getCompaniesUsed());
        dto.setTotalPrice(reservation.getTotalPrice());
        dto.setTotalTravelTimeMs(reservation.getTotalTravelTimeMs());
        dto.setTotalDistance(reservation.getTotalDistance() != null ? reservation.getTotalDistance() : 0);
        dto.setStops(reservation.getStops() != null ? reservation.getStops() : 0);
        dto.setFromPlanet(reservation.getFromPlanet());
        dto.setToPlanet(reservation.getToPlanet());

        if (reservation.getPriceList() != null) {
            dto.setPriceListId(reservation.getPriceList().getId());
            dto.setPriceListValidUntil(reservation.getPriceList().getValidUntil());
        }

        return dto;
    }
}
