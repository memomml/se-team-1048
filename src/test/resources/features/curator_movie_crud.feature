Feature: Curator adds or edits a movie
  As a Catalog Curator
  So that the movie catalog stays complete and accurate
  I want to add new movies and edit existing movie details

  Background:
    Given a movie "Aladdin" rated "G" released in 1992 is in the catalog

  Scenario: Happy path - curator adds a valid movie
    When the curator adds a movie "Man In Black" rated "PG-13" released in 1997 with description "Sci-fi comedy"
    Then the status message should be "Movie saved!"
    And the catalog should contain "Man In Black" rated "PG-13" released in 1997

  Scenario: Happy path - curator edits an existing movie
    When the curator edits "Aladdin" to "Aladdin (Special Edition)" rated "PG" released in 1992 with description "Remastered"
    Then the status message should be "Movie saved!"
    And the catalog should contain "Aladdin (Special Edition)" rated "PG" released in 1992

  Scenario: Sad path - curator tries to add a movie with a blank title
    When the curator tries to add a movie "" rated "PG-13" released in 1997
    Then the curator error should be "title must not be blank"
    And the catalog size should be 1

  Scenario: Sad path - curator tries to add a movie released before 1930
    When the curator tries to add a movie "Silent Film" rated "G" released in 1920
    Then the curator error should be "release year must be 1930 or later"
    And the catalog size should be 1
