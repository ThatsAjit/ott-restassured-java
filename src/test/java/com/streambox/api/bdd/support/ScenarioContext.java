package com.streambox.api.bdd.support;

import com.streambox.api.client.ApiClient;
import com.streambox.api.client.TrafficLogFilter;
import com.streambox.api.services.ShowService;
import io.restassured.response.Response;

/** Per-scenario state injected into step classes by PicoContainer: the show service and the last response. */
public class ScenarioContext {

    private final TrafficLogFilter traffic = new TrafficLogFilter();
    private final ApiClient client = new ApiClient(traffic);
    private final ShowService shows = new ShowService(client);

    private Response lastResponse;

    public TrafficLogFilter traffic() {
        return traffic;
    }

    public ShowService shows() {
        return shows;
    }

    public Response lastResponse() {
        if (lastResponse == null) {
            throw new IllegalStateException("No request has been sent yet in this scenario");
        }
        return lastResponse;
    }

    public void lastResponse(Response response) {
        this.lastResponse = response;
    }
}
