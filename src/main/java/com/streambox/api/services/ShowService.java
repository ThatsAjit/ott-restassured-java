package com.streambox.api.services;

import com.streambox.api.client.ApiClient;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/** TVMaze public API (https://www.tvmaze.com/api): show search, show details, episodes, seasons and schedules. */
public class ShowService {

    private final ApiClient client;

    public ShowService(ApiClient client) {
        this.client = client;
    }

    /** Fuzzy search: a list of {score, show} entries, best match first. */
    public Response search(String query) {
        return given().spec(client.spec()).queryParam("q", query).get("/search/shows");
    }

    /** The single best match for a query, or 404. */
    public Response singleSearch(String query) {
        return given().spec(client.spec()).queryParam("q", query).get("/singlesearch/shows");
    }

    public Response show(int id) {
        return given().spec(client.spec()).get("/shows/{id}", id);
    }

    public Response episodes(int showId) {
        return given().spec(client.spec()).get("/shows/{id}/episodes", showId);
    }

    public Response seasons(int showId) {
        return given().spec(client.spec()).get("/shows/{id}/seasons", showId);
    }

    /** Today's broadcast schedule for a country code such as US or GB. */
    public Response schedule(String country) {
        return given().spec(client.spec()).queryParam("country", country).get("/schedule");
    }
}
