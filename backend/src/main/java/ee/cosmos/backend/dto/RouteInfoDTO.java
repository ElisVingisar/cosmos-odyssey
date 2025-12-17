package ee.cosmos.backend.dto;

public class RouteInfoDTO {
    private String id;
    private PlanetDTO from;
    private PlanetDTO to;
    private Long distance;

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public PlanetDTO getFrom() {
        return from;
    }
    public void setFrom(PlanetDTO from) {
        this.from = from;
    }
    public PlanetDTO getTo() {
        return to;
    }
    public void setTo(PlanetDTO to) {
        this.to = to;
    }
    public Long getDistance() {
        return distance;
    }
    public void setDistance(Long distance) {
        this.distance = distance;
    }
}