package ee.cosmos.backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ee.cosmos.backend.dto.ReservationRequestDTO;
import ee.cosmos.backend.dto.ReservationResponseDTO;
import ee.cosmos.backend.service.ReservationService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @PostMapping("/reservations")
    public ReservationResponseDTO createReservation(@RequestBody ReservationRequestDTO request) {
        return reservationService.createReservation(request);
    }

    @GetMapping("/reservations")
    public List<ReservationResponseDTO> listReservations(
        @RequestParam(required = false) String priceListId
    ) {
        return reservationService.getReservationsForPriceList(priceListId);
    }
}
