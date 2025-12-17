package ee.cosmos.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import ee.cosmos.backend.service.RouteService;
import ee.cosmos.backend.service.PriceListService;
import ee.cosmos.backend.dto.RouteDTO;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class RouteController {

    @Autowired
    private RouteService routeService;
    
    @Autowired
    private PriceListService priceListService;

    @GetMapping("/routes")
    public List<RouteDTO> getRoutes(
        @RequestParam String from,
        @RequestParam String to
    ) {
        ee.cosmos.backend.entity.PriceList priceList = priceListService.getOrFetchActivePriceList();

        if (priceList == null) {
            throw new RuntimeException("No pricelist available");
        }
        
        List<RouteDTO> routes = routeService.findAllRoutes(from, to, priceList.getId());
    
        // Add route numbers
        for (int i = 0; i < routes.size(); i++) {
            RouteDTO route = routes.get(i);
            route.setRouteNumber(i + 1);
            route.setPriceListId(priceList.getId());
            route.setPriceListValidUntil(priceList.getValidUntil());
            route.setFromPlanet(from);
            route.setToPlanet(to);
        }
        
        return routes;
    }
}
