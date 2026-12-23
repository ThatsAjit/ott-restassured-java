@lookups
Feature: Show lookups and extra show data
  Shows can be found by their IMDb or TheTVDB ids, and a show carries alternative titles,
  crew, images and episodes that can be fetched alone or embedded in one call.

  Scenario: A show can be looked up by its IMDb id
    When I look up the show with IMDb id "tt0944947"
    Then the response status is 200
    And the response matches the schema "show.json"
    And the response contains the fields:
      | id              | 82              |
      | name            | Game of Thrones |
      | externals.imdb  | tt0944947       |

  Scenario: A show can be looked up by its TheTVDB id
    When I look up the show with TheTVDB id 121361
    Then the response status is 200
    And the response contains the fields:
      | id   | 82              |
      | name | Game of Thrones |

  Scenario: An unknown IMDb id returns 404
    When I look up the show with IMDb id "tt0000000"
    Then the response status is 404

  Scenario: Alternative titles name the country they are used in
    When I fetch the alternative titles of show 82
    Then the response status is 200
    And there are at least 10 alternative titles
    And the alternative title in country "PT" is "A Guerra dos Tronos"

  Scenario: The crew names the show's creators
    When I fetch the crew of show 82
    Then the response status is 200
    And every crew member has a role and a name
    And the crew includes "David Benioff" as "Creator"
    And the crew includes "D.B. Weiss" as "Creator"

  Scenario: Every show image has an original resolution
    When I fetch the images of show 82
    Then the response status is 200
    And every image has an original resolution with a url, width and height
    And the image types include:
      | poster     |
      | background |
      | banner     |

  Scenario: An episode can be fetched by season and number
    When I fetch episode 1 of season 1 of show 82
    Then the response status is 200
    And the response contains the fields:
      | name    | Winter is Coming |
      | season  | 1                |
      | number  | 1                |
      | airdate | 2011-04-17       |
    When I fetch episode 1 of season 99 of show 82
    Then the response status is 404

  Scenario: Episodes and cast can be embedded in the show itself
    When I fetch show 82 with its episodes and cast embedded
    Then the response status is 200
    And the embedded episodes number 73
    And the embedded cast has at least 10 members
