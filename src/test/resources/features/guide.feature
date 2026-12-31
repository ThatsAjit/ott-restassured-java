@guide
Feature: Show index, people, seasons and the dated guide (TVMaze)
  Beyond search, an OTT catalogue pages through the full show index, shows who made a series,
  lists a season's episodes and builds the guide for any given date.

  Scenario: The show index lists shows in id order
    When I fetch page 0 of the show index
    Then the response status is 200
    And at least 200 shows are listed
    And the first show listed is "Under the Dome" with id 1
    And the show ids are in ascending order

  Scenario: A page past the end of the index returns 404
    When I fetch page 99999 of the show index
    Then the response status is 404

  Scenario: A person can be fetched by id
    When I fetch person 14245
    Then the response status is 200
    And the response contains the fields:
      | id           | 14245          |
      | name         | Bryan Cranston |
      | birthday     | 1956-03-07     |
      | country.code | US             |

  Scenario: An unknown person returns 404
    When I fetch person 999999999
    Then the response status is 404
    And the response contains the fields:
      | name   | Not Found |
      | status | 404       |

  Scenario: Crew credits name the role and the show
    When I fetch the crew credits of person 14245
    Then the response status is 200
    And every crew credit has a role and embeds a show with a name
    And the crew credits include "Sneaky Pete" as "Creator"

  Scenario: A season lists its own episodes
    When I fetch the episodes of season 307
    Then the response status is 200
    And at least 10 episodes are returned, all in season 1
    And the first episode listed is "Winter is Coming"

  Scenario: Episodes of an unknown season return 404
    When I fetch the episodes of season 999999999
    Then the response status is 404

  Scenario: An episode can be fetched by id with its show embedded
    When I fetch episode 4952 with its show
    Then the response status is 200
    And the response contains the fields:
      | name                 | Winter is Coming |
      | season               | 1                |
      | number               | 1                |
      | type                 | regular          |
      | _embedded.show.name  | Game of Thrones  |

  Scenario: An unknown episode returns 404
    When I fetch episode 999999999 with its show
    Then the response status is 404

  Scenario: Episodes can be found by the date they aired
    When I fetch the episodes of show 82 aired on "2011-04-17"
    Then the response status is 200
    And 1 episodes are returned
    And the first episode listed is "Winter is Coming"
    When I fetch the episodes of show 82 aired on "2011-04-18"
    Then the response status is 404

  Scenario: A badly formed air date is rejected
    When I fetch the episodes of show 82 aired on "nonsense"
    Then the response status is 422
    And the response contains the fields:
      | name    | Unprocessable entity |
      | message | Not a valid ISO date |

  Scenario: The guide for a past date lists only that day's broadcasts
    When I fetch the schedule for "US" on "2014-12-01"
    Then the response status is 200
    And every broadcast aired on "2014-12-01" on a "US" network

  Scenario: The update feed maps show ids to timestamps
    When I fetch the shows updated in the last "day"
    Then the response status is 200
    And the updates map show ids to timestamps
