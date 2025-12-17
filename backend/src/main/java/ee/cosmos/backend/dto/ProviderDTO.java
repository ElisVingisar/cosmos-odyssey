package ee.cosmos.backend.dto;

public class ProviderDTO {
    private String id;
    private CompanyDTO company;
    private Double price;
    private String flightStart;
    private String flightEnd;

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public CompanyDTO getCompany() {
        return company;
    }
    public void setCompany(CompanyDTO company) {
        this.company = company;
    }
    public Double getPrice() {
        return price;
    }
    public void setPrice(Double price) {
        this.price = price;
    }
    public String getFlightStart() {
        return flightStart;
    }
    public void setFlightStart(String flightStart) {
        this.flightStart = flightStart;
    }
    public String getFlightEnd() {
        return flightEnd;
    }
    public void setFlightEnd(String flightEnd) {
        this.flightEnd = flightEnd;
    }
}