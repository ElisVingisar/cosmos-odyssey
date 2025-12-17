package ee.cosmos.backend.dto;

import java.util.List;

public class LegDTO {
    private String id;
    private RouteInfoDTO routeInfo;
    private List<ProviderDTO> providers;

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public RouteInfoDTO getRouteInfo() {
        return routeInfo;
    }
    public void setRouteInfo(RouteInfoDTO routeInfo) {
        this.routeInfo = routeInfo;
    }
    public List<ProviderDTO> getProviders() {
        return providers;
    }
    public void setProviders(List<ProviderDTO> providers) {
        this.providers = providers;
    }
}