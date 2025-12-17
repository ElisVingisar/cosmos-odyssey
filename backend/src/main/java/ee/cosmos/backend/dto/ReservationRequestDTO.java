package ee.cosmos.backend.dto;

public class ReservationRequestDTO {
    private String firstName;
    private String lastName;
    private String fromPlanet;
    private String toPlanet;
    private int routeNumber;
    private String priceListId;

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
}
