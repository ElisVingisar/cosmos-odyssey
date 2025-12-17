package ee.cosmos.backend.service;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import ee.cosmos.backend.dto.CompanyDTO;
import ee.cosmos.backend.dto.PlanetDTO;
import ee.cosmos.backend.dto.PriceListResponseDTO;
import ee.cosmos.backend.entity.Company;
import ee.cosmos.backend.entity.Leg;
import ee.cosmos.backend.entity.Planet;
import ee.cosmos.backend.entity.PriceList;
import ee.cosmos.backend.entity.Provider;
import ee.cosmos.backend.repository.CompanyRepository;
import ee.cosmos.backend.repository.LegRepository;
import ee.cosmos.backend.repository.PlanetRepository;
import ee.cosmos.backend.repository.PriceListRepository;
import ee.cosmos.backend.repository.ProviderRepository;
import ee.cosmos.backend.repository.ReservationRepository;

@Service
public class PriceListService {

    private static final int MAX_PRICE_LISTS = 15;

    @Autowired
    private PriceListRepository priceListRepository;

    @Autowired
    private PlanetRepository planetRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private LegRepository legRepository;

    @Autowired
    private ProviderRepository providerRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private RestTemplate restTemplate;

    public PriceListResponseDTO fetchPriceList() {
        String apiUrl = "https://cosmosodyssey.azurewebsites.net/api/v1.0/TravelPrices";
        PriceListResponseDTO response = restTemplate.getForObject(apiUrl, PriceListResponseDTO.class);
        return response;
    }

    private Planet getOrCreatePlanet(PlanetDTO planetDTO) {
        if (planetDTO == null) {
            return null;
        }
        return planetRepository.findByName(planetDTO.getName()).orElseGet(() -> {
            Planet newPlanet = new Planet();
            newPlanet.setId(planetDTO.getId());
            newPlanet.setName(planetDTO.getName());
            return planetRepository.save(newPlanet);
        });
    }

    private Company getOrCreateCompany(CompanyDTO companyDTO) {
        if (companyDTO == null) {
            return null;
        }
        return companyRepository.findById(companyDTO.getId()).orElseGet(() -> {
            Company newCompany = new Company();
            newCompany.setId(companyDTO.getId());
            newCompany.setName(companyDTO.getName());
            return companyRepository.save(newCompany);
        });
    }

    private Instant toInstant(String validUntil) {
        try {
            return OffsetDateTime.parse(validUntil).toInstant();
        } catch (Exception e) {
            return Instant.EPOCH;
        }
    }

    private boolean isExpired(PriceList priceList) {
        if (priceList == null) {
            return true;
        }
        return Instant.now().isAfter(toInstant(priceList.getValidUntil()));
    }

    @Transactional
    public PriceList saveApiDataToDatabase(PriceListResponseDTO priceListDTO) {
        if (priceListDTO == null) {
            return null;
        }
        
        if (priceListRepository.existsById(priceListDTO.getId())) {
            return priceListRepository.findById(priceListDTO.getId()).get();
        }

        PriceList priceList = new PriceList();
        priceList.setId(priceListDTO.getId());
        priceList.setValidUntil(priceListDTO.getValidUntil());
        priceList = priceListRepository.save(priceList);

        if (priceListDTO.getLegs() != null && !priceListDTO.getLegs().isEmpty()) {
            for (var legDTO : priceListDTO.getLegs()) {
                Leg leg = new Leg();
                leg.setId(legDTO.getId());
                leg.setDistance(legDTO.getRouteInfo().getDistance());
                leg.setFrom(getOrCreatePlanet(legDTO.getRouteInfo().getFrom()));
                leg.setTo(getOrCreatePlanet(legDTO.getRouteInfo().getTo()));
                leg.setPriceList(priceList);
                legRepository.save(leg);

                if (legDTO.getProviders() != null && !legDTO.getProviders().isEmpty()) {
                    for (var providerDTO : legDTO.getProviders()) {
                        Provider provider = new Provider();
                        provider.setId(providerDTO.getId());
                        provider.setPrice(providerDTO.getPrice());
                        provider.setFlightStart(providerDTO.getFlightStart());
                        provider.setFlightEnd(providerDTO.getFlightEnd());
                        provider.setCompany(getOrCreateCompany(providerDTO.getCompany()));
                        provider.setLeg(leg);
                        providerRepository.save(provider);
                    }
                }
            }
        }
        cleanupOldPriceLists();
        return priceList;
    }

    @Transactional
    public void cleanupOldPriceLists() {
        List<PriceList> sortedPriceLists = priceListRepository.findAll().stream()
            .sorted(Comparator.comparing((PriceList priceList) -> toInstant(priceList.getValidUntil())).reversed())
            .toList();

        if (sortedPriceLists.size() <= MAX_PRICE_LISTS) {
            return;
        }

        List<PriceList> stalePriceLists = new ArrayList<>(sortedPriceLists.subList(MAX_PRICE_LISTS, sortedPriceLists.size()));
        stalePriceLists.forEach(priceList -> {
            reservationRepository.deleteByPriceList(priceList);
            priceListRepository.delete(priceList);
        });
    }

    public PriceList getLatestPriceList() {
        return priceListRepository.findAll().stream()
            .max(Comparator.comparing(priceList -> toInstant(priceList.getValidUntil())))
            .orElse(null);
    }

    @Transactional
    public PriceList getOrFetchActivePriceList() {
        PriceList latest = getLatestPriceList();
        if (!isExpired(latest)) {
            return latest;
        }

        PriceListResponseDTO dto = fetchPriceList();
        saveApiDataToDatabase(dto);
        PriceList fresh = getLatestPriceList();
        if (isExpired(fresh)) {
            throw new RuntimeException("Fetched pricelist is already expired. Please try again soon.");
        }
        return fresh;
    }

    public PriceList findById(String priceListId) {
        return priceListRepository.findById(priceListId).orElse(null);
    }

}
