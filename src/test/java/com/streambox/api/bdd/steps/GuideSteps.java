package com.streambox.api.bdd.steps;

import com.streambox.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/** The show index, people, seasons, single episodes, dated schedules and the update feed. */
public class GuideSteps {

    private final ScenarioContext ctx;

    public GuideSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I fetch page {int} of the show index")
    public void iFetchPageOfTheShowIndex(int page) {
        ctx.lastResponse(ctx.shows().showIndex(page));
    }

    @When("I fetch person {int}")
    public void iFetchPerson(int id) {
        ctx.lastResponse(ctx.shows().person(id));
    }

    @When("I fetch the crew credits of person {int}")
    public void iFetchTheCrewCreditsOfPerson(int id) {
        ctx.lastResponse(ctx.shows().crewCredits(id));
    }

    @When("I fetch the episodes of season {int}")
    public void iFetchTheEpisodesOfSeason(int seasonId) {
        ctx.lastResponse(ctx.shows().seasonEpisodes(seasonId));
    }

    @When("I fetch episode {int} with its show")
    public void iFetchEpisodeWithItsShow(int episodeId) {
        ctx.lastResponse(ctx.shows().episode(episodeId));
    }

    @When("I fetch the episodes of show {int} aired on {string}")
    public void iFetchTheEpisodesOfShowAiredOn(int showId, String date) {
        ctx.lastResponse(ctx.shows().episodesByDate(showId, date));
    }

    @When("I fetch the schedule for {string} on {string}")
    public void iFetchTheScheduleForOn(String country, String date) {
        ctx.lastResponse(ctx.shows().scheduleOn(country, date));
    }

    @When("I fetch the shows updated in the last {string}")
    public void iFetchTheShowsUpdatedInTheLast(String since) {
        ctx.lastResponse(ctx.shows().showUpdates(since));
    }

    @Then("at least {int} shows are listed")
    public void atLeastShowsAreListed(int count) {
        List<Object> shows = ctx.lastResponse().path("$");
        assertTrue(shows.size() >= count && shows.size() <= 250, "Shows on the page: " + shows.size());
    }

    @Then("the first show listed is {string} with id {int}")
    public void theFirstShowListedIs(String name, int id) {
        assertEquals(ctx.lastResponse().path("[0].name"), name, "First show");
        assertEquals((int) ctx.lastResponse().path("[0].id"), id, "First show id");
    }

    @Then("the show ids are in ascending order")
    public void theShowIdsAreInAscendingOrder() {
        List<Integer> ids = ctx.lastResponse().path("id");
        List<Integer> sorted = new ArrayList<>(ids);
        sorted.sort(null);
        assertEquals(ids, sorted, "Show ids");
    }

    @Then("every crew credit has a role and embeds a show with a name")
    public void everyCrewCreditHasARoleAndEmbedsAShow() {
        List<Map<String, Object>> credits = ctx.lastResponse().path("$");
        assertFalse(credits.isEmpty(), "No crew credits");
        List<String> names = ctx.lastResponse().path("_embedded.show.name");
        assertEquals(names.size(), credits.size(), "Embedded shows");
        credits.forEach(c -> assertFalse(String.valueOf(c.get("type")).isBlank(), "Role in " + c));
        names.forEach(n -> assertFalse(n == null || n.isBlank(), "Show name in " + names));
    }

    @Then("the crew credits include {string} as {string}")
    public void theCrewCreditsIncludeAs(String show, String role) {
        List<String> shows = ctx.lastResponse().path("findAll { it.type == '" + role + "' }._embedded.show.name");
        assertTrue(shows.contains(show), role + " credits " + shows);
    }

    @Then("at least {int} episodes are returned, all in season {int}")
    public void atLeastEpisodesAreReturnedAllInSeason(int count, int season) {
        List<Integer> seasons = ctx.lastResponse().path("season");
        assertTrue(seasons.size() >= count, "Episodes: " + seasons.size());
        seasons.forEach(s -> assertEquals((int) s, season, "Season"));
    }

    @Then("the first episode listed is {string}")
    public void theFirstEpisodeListedIs(String name) {
        assertEquals(ctx.lastResponse().path("[0].name"), name, "First episode");
    }

    @Then("every broadcast aired on {string} on a {string} network")
    public void everyBroadcastAiredOnANetwork(String date, String country) {
        List<String> dates = ctx.lastResponse().path("airdate");
        assertFalse(dates.isEmpty(), "Empty schedule");
        dates.forEach(d -> assertEquals(d, date, "airdate"));
        List<String> countries = ctx.lastResponse().path("findAll { it.show.network != null }.show.network.country.code");
        assertFalse(countries.isEmpty(), "No network broadcasts");
        countries.forEach(c -> assertEquals(c, country, "Network country"));
    }

    @Then("the updates map show ids to timestamps")
    public void theUpdatesMapShowIdsToTimestamps() {
        Map<String, Object> updates = ctx.lastResponse().path("$");
        assertFalse(updates.isEmpty(), "No updates in the window");
        long now = System.currentTimeMillis() / 1000;
        updates.forEach((id, stamp) -> {
            assertTrue(id.matches("\\d+"), "Show id " + id);
            long seconds = ((Number) stamp).longValue();
            assertTrue(seconds <= now + 3600 && seconds >= now - 3 * 86400, "Timestamp " + seconds + " for show " + id);
        });
    }
}
