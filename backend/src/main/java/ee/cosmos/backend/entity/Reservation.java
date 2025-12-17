package ee.cosmos.backend.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Reservation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    private Double totalPrice;
    private Long totalTravelTimeMs;
    private Long totalDistance;
    private Integer stops;
    private String routePath;
    private String fromPlanet;
    private String toPlanet;

    @ElementCollection
    @CollectionTable(name = "reservation_companies", joinColumns = @JoinColumn(name = "reservation_id"))
    private List<String> companiesUsed;

    @ManyToOne
    @JoinColumn(name = "price_list_id")
    @JsonIgnore
    private PriceList priceList;

    public Reservation(
        String firstName,
        String lastName,
        Double totalPrice,
        Long totalTravelTimeMs,
        Long totalDistance,
        Integer stops,
        String routePath,
        List<String> companiesUsed,
        String fromPlanet,
        String toPlanet,
        PriceList priceList
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.totalPrice = totalPrice;
        this.totalTravelTimeMs = totalTravelTimeMs;
        this.totalDistance = totalDistance;
        this.stops = stops;
        this.routePath = routePath;
        this.companiesUsed = companiesUsed;
        this.fromPlanet = fromPlanet;
        this.toPlanet = toPlanet;
        this.priceList = priceList;
    }

    public Reservation() {
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getFirstName() {
        return firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    public Double getTotalPrice() {
        return totalPrice;
    }
    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }
    public Long getTotalTravelTimeMs() {
        return totalTravelTimeMs;
    }
    public void setTotalTravelTimeMs(Long totalTravelTimeMs) {
        this.totalTravelTimeMs = totalTravelTimeMs;
    }
    public Long getTotalDistance() {
        return totalDistance;
    }
    public void setTotalDistance(Long totalDistance) {
        this.totalDistance = totalDistance;
    }
    public Integer getStops() {
        return stops;
    }
    public void setStops(Integer stops) {
        this.stops = stops;
    }
    public String getRoutePath() {
        return routePath;
    }
    public void setRoutePath(String routePath) {
        this.routePath = routePath;
    }
    public List<String> getCompaniesUsed() {
        return companiesUsed;
    }
    public void setCompaniesUsed(List<String> companiesUsed) {
        this.companiesUsed = companiesUsed;
    }
    public PriceList getPriceList() {
        return priceList;
    }
    public void setPriceList(PriceList priceList) {
        this.priceList = priceList;
    }
    public String getFromPlanet() {
        return fromPlanet;
    }
    public void setFromPlanet(String fromPlanet) {
        this.fromPlanet = fromPlanet;
    }
    public String getToPlanet() {
        return toPlanet;
    }
    public void setToPlanet(String toPlanet) {
        this.toPlanet = toPlanet;
    }
}
