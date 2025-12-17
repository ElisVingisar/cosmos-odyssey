package ee.cosmos.backend.dto;

import java.util.List;

import ee.cosmos.backend.entity.Leg;

public class RouteDTO {

    private int routeNumber;

    private String priceListId;

    private String priceListValidUntil;

    private String fromPlanet;

    private String toPlanet;

    private String path;

    private int stops;

    private List<Leg> legs;

    private long totalDistance;

    private double totalPrice;

    private long totalTravelTimeMs;

    private String departureTime;

    private String arrivalTime;

    private List<LegTimingDTO> legTimings;

    private List<String> companiesUsed;

    public int getRouteNumber() {
        return routeNumber;
    }

    public void setRouteNumber(int routeNumber) {
        this.routeNumber = routeNumber;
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

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public int getStops() {
        return stops;
    }

    public void setStops(int stops) {
        this.stops = stops;
    }

    public List<Leg> getLegs() {
        return legs;
    }
    public void setLegs(List<Leg> legs) {
        this.legs = legs;
    }
    public long getTotalDistance() {
        return totalDistance;
    }
    public void setTotalDistance(long totalDistance) {
        this.totalDistance = totalDistance; 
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
    public String getDepartureTime() {
        return departureTime;
    }
    public void setDepartureTime(String departureTime) {
        this.departureTime = departureTime;
    }
    public String getArrivalTime() {
        return arrivalTime;
    }
    public void setArrivalTime(String arrivalTime) {
        this.arrivalTime = arrivalTime;
    }
    public List<LegTimingDTO> getLegTimings() {
        return legTimings;
    }
    public void setLegTimings(List<LegTimingDTO> legTimings) {
        this.legTimings = legTimings;
    }
    public List<String> getCompaniesUsed() {
        return companiesUsed;
    }
    public void setCompaniesUsed(List<String> companiesUsed) {
        this.companiesUsed = companiesUsed;
    }
    
}
