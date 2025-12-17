package ee.cosmos.backend.dto;

import java.util.List;

public class PriceListResponseDTO {
    private String id;
    private String validUntil;
    private List<LegDTO> legs;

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
    public List<LegDTO> getLegs() {
        return legs;
    }
    public void setLegs(List<LegDTO> legs) {
        this.legs = legs;
    }
}