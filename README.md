# OTT Platform API Automation (REST Assured + Java, Cucumber BDD, AI-assisted)

[![API tests](https://github.com/ThatsAjit/ott-restassured-java/actions/workflows/api-tests.yml/badge.svg)](https://github.com/ThatsAjit/ott-restassured-java/actions/workflows/api-tests.yml)

REST Assured / Cucumber-JVM / TestNG framework (Java 17, Maven) for the public **TVMaze API**
(https://www.tvmaze.com/api), used here as a streaming catalogue backend: show search (scored results and
best match), show details with genres and ratings, episode and season lists, and the daily broadcast
schedule. No API key is needed; responses are validated against JSON schemas.

The framework carries the same AI layer as [ai-assisted-restassured-java](https://github.com/ThatsAjit/ai-assisted-restassured-java),
built on the Anthropic Java SDK: self-healing response field paths (when an expected JSON path no longer
resolves, the value's intent, the broken path and the response body go to Claude, the proposal is verified,
cached and logged), failure triage written from the HTTP transcript, and a scenario drafter that writes
Gherkin from a plain-English requirement using only existing steps. Without an `ANTHROPIC_API_KEY` it runs
offline with a name-matching heuristic, so CI stays green.

Scenarios are written in Gherkin under `src/test/resources/features`. Step definitions call a service class
and share a per-scenario `ScenarioContext` through PicoContainer. Every scenario's HTTP transcript is
attached to the Cucumber report.

Matching UI frameworks for the OTT domain: `ott-selenium-java` and `ott-playwright-dotnet`.

## Features and scenarios (38)

| Feature (tag) | Scenario |
|---|---|
| shows (`@shows`) | Searching shows returns the best match first, ordered by score |
| shows | The best-match lookup returns the show's core fields |
| shows | A show can be fetched by id with genres and rating |
| shows | An unknown show id returns 404 |
| shows | A search with no matches returns an empty list |
| shows | The show endpoint answers within ten seconds |
| episodes (`@episodes`) | A series lists all its episodes in order |
| episodes | A series lists its seasons |
| episodes | Episodes of an unknown show return 404 |
| episodes | Today's schedule lists broadcasts with their shows |
| cast (`@cast`) | The cast of a show lists its lead actors with their characters |
| cast | People search finds an actor with their birthday |
| cast | An actor's cast credits link to the shows they appeared in |
| cast | The cast of an unknown show returns 404 |
| ai-assisted (`@ai`) | A show name read through a legacy path is healed from the intent |
| ai-assisted | Two nested legacy paths are healed and the values still match the show |
| ai-assisted | A healed path is cached and reused instead of being healed again |
| lookups (`@lookups`) | A show can be looked up by its IMDb id |
| lookups | A show can be looked up by its TheTVDB id |
| lookups | An unknown IMDb id returns 404 |
| lookups | Alternative titles name the country they are used in |
| lookups | The crew names the show's creators |
| lookups | Every show image has an original resolution |
| lookups | An episode can be fetched by season and number |
| lookups | Episodes and cast can be embedded in the show itself |
| guide (`@guide`) | The show index lists shows in id order |
| guide | A page past the end of the index returns 404 |
| guide | A person can be fetched by id |
| guide | An unknown person returns 404 |
| guide | Crew credits name the role and the show |
| guide | A season lists its own episodes |
| guide | Episodes of an unknown season return 404 |
| guide | An episode can be fetched by id with its show embedded |
| guide | An unknown episode returns 404 |
| guide | Episodes can be found by the date they aired |
| guide | A badly formed air date is rejected |
| guide | The guide for a past date lists only that day's broadcasts |
| guide | The update feed maps show ids to timestamps |

Offline, the legacy paths heal to `name`, `network.name`, `rating.average` and `premiered`; the nested
cases are why the heuristic matches the whole normalised path before the leaf key alone.

## Running

Requirements: JDK 17 or newer and Maven 3.9.

```powershell
mvn test
```

By tag, with Claude, or drafting a scenario:

```powershell
mvn test "-Dcucumber.filter.tags=@episodes"
$env:ANTHROPIC_API_KEY = "<your key>"; mvn test "-Dcucumber.filter.tags=@ai"
mvn -q compile exec:java "-Dai.requirement=The show Better Call Saul has more than 50 episodes across 6 seasons"
```

| Setting | Property / env var | Default |
|---|---|---|
| Base URL | `-Dbase.url` / `BASE_URL` | `https://api.tvmaze.com` |
| Timeout | `-Dtimeout.seconds` / `TIMEOUT_SECONDS` | `30` |
| AI on/off, model, effort | `-Dai.enabled`, `-Dai.model`, `-Dai.effort` | `true`, `claude-opus-5-5`, `low` |

Reports: `target/cucumber-reports/cucumber.html` (transcript, self-healing log, triage and AI usage per
scenario) and `target/ai/field-heals.json`.

## Continuous integration

`.github/workflows/api-tests.yml` runs the suite on every push and pull request to `main`, passes the
`ANTHROPIC_API_KEY` secret when configured, and uploads the reports.

## Layout

```
pom.xml
src/main/java/com/streambox/api/
  ai/                              AiAssistant, SelfHealingFields, FailureTriage, ScenarioDrafter
  config/ConfigReader.java         config.properties + system property / env overrides
  client/ApiClient.java            base request specification (base URL, JSON, timeouts, log filter)
  client/TrafficLogFilter.java     records requests and responses for the report
  services/ShowService.java        search, single search, show, episodes, seasons, schedule
src/test/java/com/streambox/api/bdd/
  hooks/Hooks.java                 transcript, heal log, triage on failure, AI usage line
  steps/                           CommonSteps, ShowSteps, AiSteps
  support/ScenarioContext.java     service and last response
  runners/TestRunner.java          Cucumber + TestNG runner
src/test/resources/
  features/                        shows, episodes, cast, ai-assisted
  schemas/                         show, episode-list
  config.properties
```
