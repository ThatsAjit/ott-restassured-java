package com.streambox.api.bdd.steps;

import com.streambox.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class CastSteps {

    private final ScenarioContext ctx;
    private Integer personId;

    public CastSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I fetch the cast of show {int}")
    public void iFetchTheCastOfShow(int id) {
        ctx.lastResponse(ctx.shows().cast(id));
    }

    @When("I search people for {string}")
    public void iSearchPeopleFor(String query) {
        ctx.lastResponse(ctx.shows().searchPeople(query));
    }

    @When("I remember the first person found")
    public void iRememberTheFirstPersonFound() {
        personId = ctx.lastResponse().path("[0].person.id");
    }

    @When("I fetch that person's cast credits")
    public void iFetchThatPersonsCastCredits() {
        ctx.lastResponse(ctx.shows().castCredits(personId));
    }

    @Then("the cast has at least {int} members")
    public void theCastHasAtLeastMembers(int min) {
        List<Object> cast = ctx.lastResponse().path("$");
        assertTrue(cast.size() >= min, "Cast size " + cast.size());
    }

    @Then("the cast includes {string} as {string}")
    public void theCastIncludesAs(String actor, String character) {
        List<Map<String, Object>> cast = ctx.lastResponse().path("$");
        boolean found = cast.stream().anyMatch(c -> actor.equals(((Map<?, ?>) c.get("person")).get("name")) && character.equals(((Map<?, ?>) c.get("character")).get("name")));
        assertTrue(found, actor + " as " + character + " in " + cast.stream().map(c -> ((Map<?, ?>) c.get("person")).get("name") + "/" + ((Map<?, ?>) c.get("character")).get("name")).toList());
    }

    @Then("the first person found is {string} born on {string}")
    public void theFirstPersonFoundIsBornOn(String name, String birthday) {
        Response r = ctx.lastResponse();
        assertEquals(r.path("[0].person.name"), name);
        assertEquals(r.path("[0].person.birthday"), birthday);
    }

    @Then("the credits include the show {string}")
    public void theCreditsIncludeTheShow(String show) {
        List<String> shows = ctx.lastResponse().path("_embedded.show.name");
        assertFalse(shows.isEmpty(), "No credits");
        assertTrue(shows.contains(show), show + " in " + shows);
    }

    @Then("every credit embeds a show with a name")
    public void everyCreditEmbedsAShowWithAName() {
        List<String> shows = ctx.lastResponse().path("_embedded.show.name");
        assertFalse(shows.isEmpty(), "No credits");
        for (String s : shows) {
            assertTrue(s != null && !s.isBlank(), "Show name blank");
        }
    }
}
