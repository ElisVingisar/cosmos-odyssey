package ee.cosmos.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Provider {
    
    @Id
    private String id;
    private Double price;
    private String flightStart;
    private String flightEnd;

    public Provider(String id, Double price, String flightStart, String flightEnd) {
        this.id = id;
        this.price = price;
        this.flightStart = flightStart;
        this.flightEnd = flightEnd;
    }

    public Provider() {
    }

    @ManyToOne
    private Company company;

    @ManyToOne
    @JsonIgnore
    private Leg leg;

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public Company getCompany() {
        return company;
    }
    public void setCompany(Company company) {
        this.company = company;
    }
    public Leg getLeg() {
        return leg;
    }
    public void setLeg(Leg leg) {
        this.leg = leg;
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
