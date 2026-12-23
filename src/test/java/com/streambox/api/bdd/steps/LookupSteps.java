package com.streambox.api.bdd.steps;

import com.streambox.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/** Show lookups by external id, alternative titles, crew, images, single episodes and embedded data. */
public class LookupSteps {

    private final ScenarioContext ctx;

    public LookupSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I look up the show with IMDb id {string}")
    public void iLookUpTheShowWithImdbId(String imdb) {
        ctx.lastResponse(ctx.shows().lookup("imdb", imdb));
    }

    @When("I look up the show with TheTVDB id {int}")
    public void iLookUpTheShowWithTheTvdbId(int id) {
        ctx.lastResponse(ctx.shows().lookup("thetvdb", String.valueOf(id)));
    }

    @When("I fetch the alternative titles of show {int}")
    public void iFetchTheAlternativeTitlesOfShow(int id) {
        ctx.lastResponse(ctx.shows().akas(id));
    }

    @When("I fetch the crew of show {int}")
    public void iFetchTheCrewOfShow(int id) {
        ctx.lastResponse(ctx.shows().crew(id));
    }

    @When("I fetch the images of show {int}")
    public void iFetchTheImagesOfShow(int id) {
        ctx.lastResponse(ctx.shows().images(id));
    }

    @When("I fetch episode {int} of season {int} of show {int}")
    public void iFetchEpisodeOfSeasonOfShow(int number, int season, int showId) {
        ctx.lastResponse(ctx.shows().episodeByNumber(showId, season, number));
    }

    @When("I fetch show {int} with its episodes and cast embedded")
    public void iFetchShowWithItsEpisodesAndCastEmbedded(int id) {
        ctx.lastResponse(ctx.shows().showWithEpisodesAndCast(id));
    }

    @Then("there are at least {int} alternative titles")
    public void thereAreAtLeastAlternativeTitles(int count) {
        List<Object> akas = ctx.lastResponse().path("$");
        assertTrue(akas.size() >= count, "Alternative titles: " + akas.size());
    }

    @Then("the alternative title in country {string} is {string}")
    public void theAlternativeTitleInCountryIs(String code, String name) {
        String actual = ctx.lastResponse().path("find { it.country != null && it.country.code == '" + code + "' }.name");
        assertEquals(actual, name, "Alternative title in " + code);
    }

    @Then("every crew member has a role and a name")
    public void everyCrewMemberHasARoleAndAName() {
        List<Map<String, Object>> crew = ctx.lastResponse().path("$");
        assertFalse(crew.isEmpty(), "No crew");
        for (Map<String, Object> member : crew) {
            assertFalse(String.valueOf(member.get("type")).isBlank(), "Crew role in " + member);
            assertFalse(String.valueOf(((Map<?, ?>) member.get("person")).get("name")).isBlank(), "Crew name in " + member);
        }
    }

    @Then("the crew includes {string} as {string}")
    public void theCrewIncludesAs(String name, String role) {
        List<String> people = ctx.lastResponse().path("findAll { it.type == '" + role + "' }.person.name");
        assertTrue(people.contains(name), role + " list " + people);
    }

    @Then("every image has an original resolution with a url, width and height")
    public void everyImageHasAnOriginalResolution() {
        List<Map<String, Object>> originals = ctx.lastResponse().path("resolutions.original");
        assertFalse(originals.isEmpty(), "No images");
        for (Map<String, Object> original : originals) {
            assertTrue(String.valueOf(original.get("url")).startsWith("https://"), "url in " + original);
            assertTrue(((Number) original.get("width")).intValue() > 0 && ((Number) original.get("height")).intValue() > 0, "size in " + original);
        }
    }

    @Then("the image types include:")
    public void theImageTypesInclude(List<String> types) {
        List<String> actual = ctx.lastResponse().path("type");
        assertTrue(actual.containsAll(types), "Image types " + actual.stream().distinct().toList());
    }

    @Then("the embedded episodes number {int}")
    public void theEmbeddedEpisodesNumber(int count) {
        List<Object> episodes = ctx.lastResponse().path("_embedded.episodes");
        assertEquals(episodes.size(), count, "Embedded episodes");
    }

    @Then("the embedded cast has at least {int} members")
    public void theEmbeddedCastHasAtLeastMembers(int count) {
        List<Object> cast = ctx.lastResponse().path("_embedded.cast");
        assertTrue(cast.size() >= count, "Embedded cast: " + cast.size());
    }
}
