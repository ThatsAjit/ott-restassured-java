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

    /** Main cast of a show: {person, character} entries. */
    public Response cast(int showId) {
        return given().spec(client.spec()).get("/shows/{id}/cast", showId);
    }

    /** Fuzzy people search: a list of {score, person} entries. */
    public Response searchPeople(String query) {
        return given().spec(client.spec()).queryParam("q", query).get("/search/people");
    }

    /** A person's cast credits with the show embedded in each credit. */
    public Response castCredits(int personId) {
        return given().spec(client.spec()).queryParam("embed", "show").get("/people/{id}/castcredits", personId);
    }

    /** Today's broadcast schedule for a country code such as US or GB. */
    public Response schedule(String country) {
        return given().spec(client.spec()).queryParam("country", country).get("/schedule");
    }

    /** GET /lookup/shows?imdb=... or ?thetvdb=...; TVmaze answers with a redirect to /shows/{id}, which is followed. */
    public Response lookup(String source, String id) {
        return given().spec(client.spec()).queryParam(source, id).get("/lookup/shows");
    }

    public Response akas(int showId) {
        return given().spec(client.spec()).get("/shows/{id}/akas", showId);
    }

    public Response crew(int showId) {
        return given().spec(client.spec()).get("/shows/{id}/crew", showId);
    }

    public Response images(int showId) {
        return given().spec(client.spec()).get("/shows/{id}/images", showId);
    }

    public Response episodeByNumber(int showId, int season, int number) {
        return given().spec(client.spec()).queryParam("season", season).queryParam("number", number).get("/shows/{id}/episodebynumber", showId);
    }

    /** GET /shows/{id} with episodes and cast embedded under _embedded. */
    public Response showWithEpisodesAndCast(int showId) {
        return given().spec(client.spec()).queryParam("embed[]", "episodes", "cast").get("/shows/{id}", showId);
    }

    /** One page of the full show index (up to 250 shows, ids ascending); a page past the end answers 404. */
    public Response showIndex(int page) {
        return given().spec(client.spec()).queryParam("page", page).get("/shows");
    }

    public Response person(int personId) {
        return given().spec(client.spec()).get("/people/{id}", personId);
    }

    /** A person's crew credits (creator, producer, ...) with the show embedded in each credit. */
    public Response crewCredits(int personId) {
        return given().spec(client.spec()).queryParam("embed", "show").get("/people/{id}/crewcredits", personId);
    }

    public Response seasonEpisodes(int seasonId) {
        return given().spec(client.spec()).get("/seasons/{id}/episodes", seasonId);
    }

    /** A single episode by its own id with the parent show embedded. */
    public Response episode(int episodeId) {
        return given().spec(client.spec()).queryParam("embed", "show").get("/episodes/{id}", episodeId);
    }

    /** Episodes of a show that aired on an ISO date; 404 when none did, 422 when the date is malformed. */
    public Response episodesByDate(int showId, String date) {
        return given().spec(client.spec()).queryParam("date", date).get("/shows/{id}/episodesbydate", showId);
    }

    public Response scheduleOn(String country, String date) {
        return given().spec(client.spec()).queryParam("country", country).queryParam("date", date).get("/schedule");
    }

    /** Show ids updated since "day", "week" or "month", mapped to the update timestamp. */
    public Response showUpdates(String since) {
        return given().spec(client.spec()).queryParam("since", since).get("/updates/shows");
    }
}
