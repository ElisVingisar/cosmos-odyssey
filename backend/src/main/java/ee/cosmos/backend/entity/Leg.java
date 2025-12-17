package ee.cosmos.backend.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class Leg {
    
    @Id
    private String id;
    private Long distance;


    public Leg(String id, Long distance) {
        this.id = id;
        this.distance = distance;
    }

    public Leg() {
    }

    @ManyToOne
    private Planet from;

    @ManyToOne
    private Planet to;

    @ManyToOne
    @JsonIgnore
    private PriceList priceList;

    @OneToMany(mappedBy = "leg", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Provider> providers;

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public Long getDistance() {
        return distance;
    }
    public void setDistance(Long distance) {
        this.distance = distance;
    }
    public PriceList getPriceList() {
        return priceList;
    }
    public void setPriceList(PriceList priceList) {
        this.priceList = priceList;
    }
    public List<Provider> getProviders() {
        return providers;
    }
    public void setProviders(List<Provider> providers) {
        this.providers = providers;
    }
    public Planet getFrom() {
        return from;
    }
    public void setFrom(Planet from) {
        this.from = from;
    }
    public Planet getTo() {
        return to;
    }
    public void setTo(Planet to) {
        this.to = to;
    }
}
