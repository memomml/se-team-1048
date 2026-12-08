# Backlog draft 2 (assistant, unedited)

## Draft story 6a: Curator searches TMDb by title (points:3)

As a Curator
So that I can find the right movie before entering it
I want to search TMDb by title and see the matching results

**Entities:** Movie
**Role:** Curator
**External Integration:** TMDb API

**Acceptance Criteria:**
- **Happy path:** Searching TMDb with a title lists the matching movies with their title and release year.

## Sad paths
- When TMDb returns no match, display `No results from TMDb` and keep the manual entry form open.
- When TMDb API is unavailable, display a warning message and keep the manual entry form open.

Split from #6 (points:5).

## Draft story 6b: Curator fills the movie form from a TMDb result (points:2)

As a Curator
So that I do not have to type descriptions and release dates manually
I want to pick one TMDb result and have it pre-fill the movie form for me to check before saving

**Entities:** Movie
**Role:** Curator
**External Integration:** TMDb API

**Acceptance Criteria:**
- **Happy path:** Picking a TMDb result pre-fills title, description, and release date; saving adds the movie to the catalog.

## Sad paths
- When the TMDb result has no release date, leave the field empty and ask the Curator to fill it in before saving.
- When a movie with the same title is already in the catalog, display `This movie is already in the catalog` and do not save.

Split from #6 (points:5).

## Draft story 7: Curator removes a movie (points:2)

As a Curator
So that the catalog only lists movies we still want to show
I want to remove a movie from the catalog

**Entities:** Movie, Review
**Role:** Curator

**Acceptance Criteria:**
- **Happy path:** Removing a movie takes it off the movie list and the search results.

## Sad paths
- When the movie no longer exists (removed by another curator), display `Movie not found`.
- When the movie already has reviews: **ask the customer proxy** whether the reviews are removed too or the removal is refused.

## Draft story 8: Moviegoer edits their own review (points:2)

As a Moviegoer
So that I can correct my score or comment after posting
I want to edit a review I wrote

**Entities:** Moviegoer, Review
**Role:** Moviegoer

**Acceptance Criteria:**
- **Happy path:** Changing the score (1-5) or comment of my own review updates it on the movie page and the average score.

## Sad paths
- An out-of-range score or empty comment is rejected with a clear error message and the old review is kept.
- Editing a review written with a different email is rejected.

## Draft story 9: Moviegoer deletes their own review (points:1)

As a Moviegoer
So that I can take back an opinion I no longer hold
I want to delete a review I wrote

**Entities:** Moviegoer, Review
**Role:** Moviegoer

**Acceptance Criteria:**
- **Happy path:** Deleting my review removes it from the movie page and updates the average score.

## Sad paths
- Deleting a review written with a different email is rejected and the review is kept.

## Draft story 10: Sort movies by average potato score (points:2)

As a Moviegoer
So that I can see the best-liked movies first
I want to sort the movie list by average potato score

**Entities:** Movie, Review
**Role:** Moviegoer

**Acceptance Criteria:**
- **Happy path:** Choosing "sort by score" lists movies from the highest to the lowest average score.

## Sad paths
- Movies with no reviews: **ask the customer proxy** whether they go last or show `No score yet`.

## Draft story 11: Moviegoer sees all reviews they have written (points:2)

As a Moviegoer
So that I can keep track of the movies I have already reviewed
I want to see a list of all my reviews with the movie title and score

**Entities:** Moviegoer, Review, Movie
**Role:** Moviegoer

**Acceptance Criteria:**
- **Happy path:** Entering my email shows every review I wrote, each with the movie title, score, and comment.

## Sad paths
- When I have not written any review yet, display `You have not reviewed any movie yet`.
- An invalid email is rejected with a clear error message.

## Draft story 12: Show the review count on the movie list (points:1)

As a Moviegoer
So that I can tell which movies many people have reviewed
I want to see how many reviews each movie has in the movie list

**Entities:** Movie, Review
**Role:** Moviegoer

**Acceptance Criteria:**
- **Happy path:** Each row of the movie list shows the number of reviews, for example `3 reviews`.

## Sad paths
- A movie with no reviews shows `0 reviews` instead of an empty cell.
