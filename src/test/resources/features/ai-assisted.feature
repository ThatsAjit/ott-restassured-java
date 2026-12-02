@ai
Feature: AI-assisted execution
  As an automation engineer
  I want renamed or moved response fields resolved at run time and failures explained
  So that API contract drift costs less maintenance

  Background:
    When I look up the best match for "breaking bad"
    Then the response status is 200

  Scenario: A show name read through a legacy path is healed from the intent
    Then the "show name" read through the legacy path "showName" equals "Breaking Bad"
    And 1 field path was healed in this scenario
    And the healed path for "show name" was decided by Claude or the heuristic

  Scenario: Two nested legacy paths are healed and the values still match the show
    Then the "network name" read through the legacy path "network.title" equals "AMC"
    And the "rating average" read through the legacy path "rating.avg" is a positive number
    And 2 field paths were healed in this scenario

  Scenario: A healed path is cached and reused instead of being healed again
    Then the "when it premiered" read through the legacy path "premiereDate" equals "2008-01-20"
    And the "when it premiered" read through the legacy path "premiereDate" equals "2008-01-20"
    And at most 1 field path was healed in this scenario
    And the heal cache holds a replacement for the path "premiereDate"
