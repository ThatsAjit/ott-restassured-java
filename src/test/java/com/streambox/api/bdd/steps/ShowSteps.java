package com.streambox.api.bdd.steps;

import com.streambox.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

public class ShowSteps {

    private final ScenarioContext ctx;

    public ShowSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I search shows for {string}")
    public void iSearchShowsFor(String query) {
        ctx.lastResponse(ctx.shows().search(query));
    }

    @When("I look up the best match for {string}")
    public void iLookUpTheBestMatchFor(String query) {
        ctx.lastResponse(ctx.shows().singleSearch(query));
    }

    @When("I fetch show {int}")
    public void iFetchShow(int id) {
        ctx.lastResponse(ctx.shows().show(id));
    }

    @When("I fetch the episodes of show {int}")
    public void iFetchTheEpisodesOfShow(int id) {
        ctx.lastResponse(ctx.shows().episodes(id));
    }

    @When("I fetch the seasons of show {int}")
    public void iFetchTheSeasonsOfShow(int id) {
        ctx.lastResponse(ctx.shows().seasons(id));
    }

    @When("I fetch today's schedule for {string}")
    public void iFetchTodaysScheduleFor(String country) {
        ctx.lastResponse(ctx.shows().schedule(country));
    }

    @Then("the search results are empty")
    public void theSearchResultsAreEmpty() {
        List<Object> results = ctx.lastResponse().path("$");
        assertTrue(results.isEmpty(), "Results: " + results.size());
    }

    @Then("the first search result is the show {string}")
    public void theFirstSearchResultIsTheShow(String name) {
        assertEquals(ctx.lastResponse().path("[0].show.name"), name, ctx.lastResponse().asString().substring(0, 200));
    }

    @Then("the search results are ordered by score")
    public void theSearchResultsAreOrderedByScore() {
        List<Float> scores = ctx.lastResponse().path("score");
        for (int i = 1; i < scores.size(); i++) {
            assertTrue(scores.get(i - 1) >= scores.get(i), "Scores not descending: " + scores);
        }
    }

    @Then("the show's genres include {string}")
    public void theShowsGenresInclude(String genre) {
        List<String> genres = ctx.lastResponse().path("genres");
        assertTrue(genres.contains(genre), "Genres: " + genres);
    }

    @Then("the show's average rating is above {double}")
    public void theShowsAverageRatingIsAbove(double min) {
        Float rating = ctx.lastResponse().path("rating.average");
        assertNotNull(rating, "rating.average");
        assertTrue(rating > min, "Rating " + rating);
    }

    @Then("{int} episodes are returned")
    public void episodesAreReturned(int expected) {
        List<Object> episodes = ctx.lastResponse().path("$");
        assertEquals(episodes.size(), expected);
    }

    @Then("the first episode is {string}, season {int} episode {int}")
    public void theFirstEpisodeIs(String name, int season, int number) {
        Response r = ctx.lastResponse();
        assertEquals(r.path("[0].name"), name);
        assertEquals((int) r.path("[0].season"), season);
        assertEquals((int) r.path("[0].number"), number);
    }

    @Then("the episodes span {int} seasons")
    public void theEpisodesSpanSeasons(int seasons) {
        List<Integer> s = ctx.lastResponse().path("season");
        assertEquals((int) s.stream().max(Integer::compare).orElse(0), seasons);
    }

    @Then("{int} seasons are returned")
    public void seasonsAreReturned(int expected) {
        List<Object> seasons = ctx.lastResponse().path("$");
        assertEquals(seasons.size(), expected);
    }

    @Then("every episode has an air date and a show name")
    public void everyEpisodeHasAnAirDateAndAShowName() {
        List<Map<String, Object>> items = ctx.lastResponse().path("$");
        assertFalse(items.isEmpty(), "Schedule is empty");
        for (Map<String, Object> e : items) {
            assertNotNull(e.get("airdate"), "airdate");
            assertNotNull(((Map<?, ?>) e.get("show")).get("name"), "show.name");
        }
    }
}
