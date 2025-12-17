package ee.cosmos.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.util.List;
import jakarta.persistence.CascadeType;

@Entity
public class PriceList {

    @Id
    private String id;
    private String validUntil;

    public PriceList(String id, String validUntil) {
        this.id = id;
        this.validUntil = validUntil;
    }

    public PriceList() {
    }


    @OneToMany(mappedBy = "priceList", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Leg> legs;

    @OneToMany(mappedBy = "priceList", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reservation> reservations;

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getValidUntil() {
        return validUntil;
    }
    public void setValidUntil(String validUntil) {
        this.validUntil = validUntil;
    }
    public List<Leg> getLegs() {
        return legs;
    }
    public void setLegs(List<Leg> legs) {
        this.legs = legs;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }
    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations;
    }
}