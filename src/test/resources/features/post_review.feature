Feature: Post a movie review and score

  Background:
    Given a movie "Aladdin" rated "G" released in 1992 is in the catalog

  Scenario: Happy path - moviegoer posts a valid review
    When moviegoer "Alice" with email "alice@example.com" posts a score 5 review "Great family film" for "Aladdin"
    Then the review is saved for "Aladdin"
    And "Aladdin" has average score 5.0

  Scenario: Sad path - duplicate review by the same moviegoer is rejected
    Given moviegoer "Alice" with email "alice@example.com" has already reviewed "Aladdin" with score 5 and comment "Great family film"
    When moviegoer "Alice" with email "alice@example.com" posts a score 4 review "Second review" for "Aladdin"
    Then the review is rejected with message "You have already reviewed this movie"
    And "Aladdin" still has 1 review
