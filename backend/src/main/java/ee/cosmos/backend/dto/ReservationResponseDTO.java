package ee.cosmos.backend.dto;

import java.util.List;

public class ReservationResponseDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String routePath;
    private List<String> companiesUsed;
    private double totalPrice;
    private long totalTravelTimeMs;
    private long totalDistance;
    private int stops;
    private String fromPlanet;
    private String toPlanet;
    private String priceListId;
    private String priceListValidUntil;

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
    public double getTotalPrice() {
        return totalPrice;
    }
    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }
    public long getTotalTravelTimeMs() {
        return totalTravelTimeMs;
    }
    public void setTotalTravelTimeMs(long totalTravelTimeMs) {
        this.totalTravelTimeMs = totalTravelTimeMs;
    }
    public long getTotalDistance() {
        return totalDistance;
    }
    public void setTotalDistance(long totalDistance) {
        this.totalDistance = totalDistance;
    }
    public int getStops() {
        return stops;
    }
    public void setStops(int stops) {
        this.stops = stops;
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
    public String getPriceListId() {
        return priceListId;
    }
    public void setPriceListId(String priceListId) {
        this.priceListId = priceListId;
    }
    public String getPriceListValidUntil() {
        return priceListValidUntil;
    }
    public void setPriceListValidUntil(String priceListValidUntil) {
        this.priceListValidUntil = priceListValidUntil;
    }
}
