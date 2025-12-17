package ee.cosmos.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ee.cosmos.backend.repository.LegRepository;
import ee.cosmos.backend.dto.RouteDTO;
import ee.cosmos.backend.dto.LegTimingDTO;
import ee.cosmos.backend.entity.Leg;
import ee.cosmos.backend.entity.Provider;
import java.time.Duration;

import java.time.Instant;
import java.util.*;

import org.springframework.transaction.annotation.Transactional;

@Service
public class RouteService {
    
    @Autowired
    private LegRepository legRepository;

    @Transactional(readOnly = true)
    public List<RouteDTO> findAllRoutes(String fromPlanet, String toPlanet, String priceListId) {
        // Finds all legs that are in the given pricelist
        List <Leg> allLegs = legRepository.findByPriceListId(priceListId);
        // Creating the graph with structure: fromPlanetName -> all legs that start from that planet
        Map<String, List<Leg>> graph = new HashMap<>();
        // Go through all legs one by one
        for (Leg leg : allLegs) {
            // Get the starting planet name for this leg
            String from = leg.getFrom().getName();
            // If there is no list for this starting planet yet, create it
            if (!graph.containsKey(from)) {
                graph.put(from, new ArrayList<>());
            }
            // Add the leg for this starting planet
            graph.get(from).add(leg);
        }

        // Creating an empty queue for routes that we still need to explore
        Queue<List<Leg>> queue = new LinkedList<>();
        // A list for all finished routes from fromPlanet -> toPlanet
        List<List<Leg>> allRoutes = new ArrayList<>();
        // A starting point with an empty path
        queue.add(new ArrayList<>());

        // A loop until the queue is empty (no more paths to explore)
        while (!queue.isEmpty()) {
            // Take one path from the queue
            List<Leg> currentPath = queue.poll(); 

            // For determing which planet we are currently on
            String currentPlanet;

            // If the path is empty, we are still at the starting planet
            if (currentPath.isEmpty()) {
                currentPlanet = fromPlanet;
            } else {
                // Otherwise we are at the destination planet of the last leg in the path
                currentPlanet = currentPath.get(currentPath.size() - 1).getTo().getName();
            }

            // If we reached the target planet, save this route as a valid path
            if (currentPlanet.equals(toPlanet)) {
                allRoutes.add(currentPath);
                continue; // Don't extend this path further
            }

            // Get all possible legs that start from the current planet
            List<Leg> possibleLegs = graph.get(currentPlanet);

            // If there are no outgoing legs from this planet, the path ends here
            if (possibleLegs == null) {
                continue;
            }

            // Try each possible next leg from the current planet
            for (Leg possibleLeg : possibleLegs) {
                // The planet we would arrive to if we take this leg
                String nextPlanet = possibleLeg.getTo().getName();

                // If nextPlanet is the starting point, we treat it as already visited
                boolean alreadyInPath = nextPlanet.equals(fromPlanet);
                
                // Go through all legs in the current path
                for (Leg pathLeg : currentPath) {
                        // If we have already arrived to nextPlanet earlier this path then break (no cycles)
                        if (pathLeg.getTo().getName().equals(nextPlanet)) {
                            alreadyInPath = true;
                            break;
                        }
                    }

                // Only extend the path if:
                // - nextPlanet is not already visited in this path
                // OR
                // - nextPlanet is the final destination
                if (!alreadyInPath || nextPlanet.equals(toPlanet)) {
                    // Create a new path based on the current path
                    List<Leg> newPath = new ArrayList<>(currentPath);
                    // Add the chosen next leg to the new path
                    newPath.add(possibleLeg);
                    // Put the new path back into the queue
                    queue.add(newPath);
                }
            }
        }
        // Return all found routes (each route is a list of legs)
        List<RouteDTO> allRoutesDTO = new ArrayList<>();
        for (List<Leg> routeLegs : allRoutes) {
            List<RouteDTO> dtos = convertToRouteDTOs(routeLegs);
            allRoutesDTO.addAll(dtos);
        }
        return allRoutesDTO;
    }

    private List<RouteDTO> convertToRouteDTOs(List<Leg> legs) {
        if (legs == null || legs.isEmpty()) {
            return Collections.emptyList();
        }

        long totalDistance = 0;
        for (Leg leg : legs) {
            if (leg.getDistance() != null) {
                totalDistance += leg.getDistance();
            }
        }

        // Build all feasible itineraries that respect leg order and departure after arrival
        List<ItineraryOption> currentOptions = new ArrayList<>();
        Leg firstLeg = legs.get(0);
        if (firstLeg.getProviders() == null || firstLeg.getProviders().isEmpty()) {
            return Collections.emptyList();
        }
        for (Provider provider : firstLeg.getProviders()) {
            Instant start = Instant.parse(provider.getFlightStart());
            Instant end = Instant.parse(provider.getFlightEnd());
            Set<String> companies = new HashSet<>();
            companies.add(provider.getCompany().getName());
            List<LegTimingDTO> legTimings = new ArrayList<>();
            legTimings.add(createLegTiming(firstLeg, provider));
            currentOptions.add(new ItineraryOption(start, end, provider.getPrice(), companies, legTimings));
        }

        for (int i = 1; i < legs.size(); i++) {
            Leg leg = legs.get(i);
            if (leg.getProviders() == null || leg.getProviders().isEmpty()) {
                return Collections.emptyList();
            }

            List<ItineraryOption> nextOptions = new ArrayList<>();
            for (ItineraryOption option : currentOptions) {
                for (Provider provider : leg.getProviders()) {
                    Instant providerStart = Instant.parse(provider.getFlightStart());
                    Instant providerEnd = Instant.parse(provider.getFlightEnd());

                    // Enforce chronological order between legs
                    if (providerStart.isBefore(option.end)) {
                        continue;
                    }

                    Set<String> companies = new HashSet<>(option.companies);
                    companies.add(provider.getCompany().getName());
                    List<LegTimingDTO> legTimings = new ArrayList<>(option.legTimings);
                    legTimings.add(createLegTiming(leg, provider));
                    nextOptions.add(new ItineraryOption(
                        option.start,
                        providerEnd,
                        option.totalPrice + provider.getPrice(),
                        companies,
                        legTimings
                    ));
                }
            }
            currentOptions = nextOptions;

            // No feasible continuation -> this route is not possible with given schedule
            if (currentOptions.isEmpty()) {
                return Collections.emptyList();
            }
        }

        List<RouteDTO> results = new ArrayList<>();
        for (ItineraryOption option : currentOptions) {
            RouteDTO route = new RouteDTO();
            route.setLegs(legs);
            route.setTotalDistance(totalDistance);
            route.setTotalPrice(option.totalPrice);
            route.setTotalTravelTimeMs(option.getTravelTimeMs());
            route.setCompaniesUsed(new ArrayList<>(option.companies));
            route.setDepartureTime(option.legTimings.get(0).getDepartureTime());
            route.setArrivalTime(option.legTimings.get(option.legTimings.size() - 1).getArrivalTime());
            route.setLegTimings(new ArrayList<>(option.legTimings));

            // Build path string
            StringBuilder pathBuilder = new StringBuilder();
            if (!legs.isEmpty()) {
                pathBuilder.append(legs.get(0).getFrom().getName());
                for (Leg leg : legs) {
                    pathBuilder.append(" → ").append(leg.getTo().getName());
                }
            }
            route.setPath(pathBuilder.toString());

            // Set stops (number of legs)
            route.setStops(legs.size());

            results.add(route);
        }

        return results;
    }

    private LegTimingDTO createLegTiming(Leg leg, Provider provider) {
        LegTimingDTO timing = new LegTimingDTO();
        timing.setFrom(leg.getFrom().getName());
        timing.setTo(leg.getTo().getName());
        timing.setDepartureTime(provider.getFlightStart());
        timing.setArrivalTime(provider.getFlightEnd());
        if (provider.getCompany() != null) {
            timing.setCompanyName(provider.getCompany().getName());
        }
        timing.setPrice(provider.getPrice());
        return timing;
    }

    private static class ItineraryOption {
        private final Instant start;
        private final Instant end;
        private final double totalPrice;
        private final Set<String> companies;
        private final List<LegTimingDTO> legTimings;

        private ItineraryOption(Instant start, Instant end, double totalPrice, Set<String> companies, List<LegTimingDTO> legTimings) {
            this.start = start;
            this.end = end;
            this.totalPrice = totalPrice;
            this.companies = companies;
            this.legTimings = legTimings;
        }

        private long getTravelTimeMs() {
            return Duration.between(start, end).toMillis();
        }
    }
}
