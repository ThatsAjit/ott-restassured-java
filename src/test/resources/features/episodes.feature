@episodes
Feature: Episodes, seasons and schedule (TVMaze)
  As an OTT catalogue integrator
  I want episode lists, seasons and the broadcast schedule
  So that series pages and the guide are complete

  Scenario: A series lists all its episodes in order
    When I fetch the episodes of show 169
    Then the response status is 200
    And 62 episodes are returned
    And the first episode is "Pilot", season 1 episode 1
    And the episodes span 5 seasons
    And the response matches the schema "episode-list.json"

  Scenario: A series lists its seasons
    When I fetch the seasons of show 169
    Then the response status is 200
    And 5 seasons are returned

  Scenario: Episodes of an unknown show return 404
    When I fetch the episodes of show 999999999
    Then the response status is 404

  Scenario: Today's schedule lists broadcasts with their shows
    When I fetch today's schedule for "US"
    Then the response status is 200
    And every episode has an air date and a show name
