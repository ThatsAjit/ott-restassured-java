@shows
Feature: Show catalogue (TVMaze)
  As an OTT catalogue integrator
  I want to search shows and read their details
  So that the catalogue screens show correct metadata

  Scenario: Searching shows returns the best match first, ordered by score
    When I search shows for "breaking bad"
    Then the response status is 200
    And the response content type is JSON
    And the first search result is the show "Breaking Bad"
    And the search results are ordered by score

  Scenario: The best-match lookup returns the show's core fields
    When I look up the best match for "breaking bad"
    Then the response status is 200
    And the response contains the fields:
      | name         | Breaking Bad |
      | premiered    | 2008-01-20   |
      | status       | Ended        |
      | network.name | AMC          |
    And the response matches the schema "show.json"

  Scenario: A show can be fetched by id with genres and rating
    When I fetch show 169
    Then the response status is 200
    And the response contains the fields:
      | id   | 169          |
      | name | Breaking Bad |
    And the show's genres include "Drama"
    And the show's average rating is above 9.0

  Scenario: An unknown show id returns 404
    When I fetch show 999999999
    Then the response status is 404

  Scenario: A search with no matches returns an empty list
    When I search shows for "zzqqxxyy nothing"
    Then the response status is 200
    And the search results are empty

  Scenario: The show endpoint answers within ten seconds
    When I fetch show 169
    Then the response arrives within 10 seconds
