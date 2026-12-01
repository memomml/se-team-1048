Feature: View movie details and community reviews
  As a Moviegoer
  So that I can decide whether a movie is worth watching
  I want to view a movie's details, average score, and all reviews

  Background:
    Given a movie "Men In Black" rated "PG-13" released in 1997 is in the catalog
    And a movie "Alien" rated "R" released in 1979 is in the catalog

  Scenario: Happy path - movie details include average score and reviews
    Given a review for "Men In Black" by "Alice" with score 5 and comment "Great sci-fi"
    And a review for "Men In Black" by "Bob" with score 3 and comment "Fun classic"
    When I view details for "Men In Black"
    Then the average score should be 4.0
    And I should see review comment "Great sci-fi"

  Scenario: Sad path - movie with no reviews displays empty message
    When I view details for "Alien"
    Then I should see no reviews
    And the status message should be "No reviews yet"
