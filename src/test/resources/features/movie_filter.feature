Feature: Browse and filter movies by rating
  As a Moviegoer
  So that I can quickly find family-appropriate movies
  I want to browse the movie catalog and filter by rating

  Background:
    Given a movie "Men In Black" rated "PG-13" released in 1997 is in the catalog
    And a movie "Alien" rated "R" released in 1979 is in the catalog

  Scenario: Happy path - only the chosen rating is shown
    When I filter movies by rating "PG-13"
    Then I should see "Men In Black"
    And I should not see "Alien"

  Scenario: Sad path - no movie has the chosen rating
    When I filter movies by rating "G"
    Then I should see no movies
    And the status message should be "No movies with this rating"
