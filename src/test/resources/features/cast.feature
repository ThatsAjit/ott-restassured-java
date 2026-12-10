@cast
Feature: Cast and people (TVMaze)
  As an OTT catalogue integrator
  I want cast lists and people lookups
  So that title pages show who is in them and link to their other work

  Scenario: The cast of a show lists its lead actors with their characters
    When I fetch the cast of show 169
    Then the response status is 200
    And the cast has at least 5 members
    And the cast includes "Bryan Cranston" as "Walter White"
    And the cast includes "Aaron Paul" as "Jesse Pinkman"

  Scenario: People search finds an actor with their birthday
    When I search people for "bryan cranston"
    Then the response status is 200
    And the first person found is "Bryan Cranston" born on "1956-03-07"

  Scenario: An actor's cast credits link to the shows they appeared in
    When I search people for "bryan cranston"
    And I remember the first person found
    And I fetch that person's cast credits
    Then the response status is 200
    And every credit embeds a show with a name
    And the credits include the show "Breaking Bad"

  Scenario: The cast of an unknown show returns 404
    When I fetch the cast of show 999999999
    Then the response status is 404
