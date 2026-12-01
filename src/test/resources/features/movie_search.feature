Feature: Search movies by title
  As a Moviegoer
  So that I can locate a specific movie quickly
  I want to search movies by partial title

  Background:
    Given a movie "Aladdin" rated "G" released in 1992 is in the catalog
    And a movie "Alien" rated "R" released in 1979 is in the catalog
    And a movie "Men In Black" rated "PG-13" released in 1997 is in the catalog

  Scenario: Happy path - partial title search returns matching movies
    When I search movies by title "al"
    Then I should see "Aladdin"
    And I should see "Alien"
    And I should not see "Men In Black"

  Scenario: Sad path - no movie matches the search query
    When I search movies by title "Matrix"
    Then I should see no movies
    And the status message should be "No movies found"
