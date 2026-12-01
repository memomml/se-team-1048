# Product Backlog (AI Draft)

## Entities Identified
- Movie, Moviegoer, Review

## User Roles Identified
- Moviegoer, Curator

## External Integration
- TMDb API

## Draft Stories

### Draft Story 1: Browse and filter movies by rating
As a Moviegoer
So that I can quickly find family-appropriate movies
I want to browse the movie catalog and filter by rating
- Points: 2
- Happy: Selecting a rating displays only movies with that rating.
- Sad: Selecting a rating with no movies shows "No movies with this rating".

### Draft Story 2: Search movies by title
As a Moviegoer
So that I can locate a specific movie quickly
I want to search movies by partial title
- Points: 2
- Happy: Typing part of a title shows matching movies.
- Sad: When no movie matches, return HTTP 404 JSON error.

### Draft Story 3: Register moviegoer profile with OAuth
As a Moviegoer
So that I can sign in with my social account
I want to log in with Google OAuth
- Points: 5
- Happy: Clicking login redirects to Google and creates a profile.

### Draft Story 4: Post a movie review and score
As a Moviegoer
So that I can share my opinion with other viewers
I want to submit a review with a 1-5 potato score for a movie
- Points: 3
- Happy: Submitting a valid score and comment saves the review on the movie page.
- Sad: Submitting an empty comment or duplicate review overwrites the old review silently.

### Draft Story 5: View movie details and community reviews
As a Moviegoer
So that I can decide whether a movie is worth watching
I want to view a movie's details, average score, and all reviews
- Points: 2
- Happy: Opening a movie shows metadata, average score, and review list.
- Sad: A movie with no reviews displays "No reviews yet".

### Draft Story 6: Curator adds or edits a movie
As a Curator
So that the catalog stays accurate and up to date
I want to add a new movie or edit an existing movie's details
- Points: 3
- Happy: Saving valid movie fields updates the catalog.
- Sad: Saving a blank title or year before 1930 shows a validation message.

### Draft Story 7: Curator imports movie metadata from TMDb API
As a Curator
So that I do not have to type descriptions and release dates manually
I want to fetch movie details from TMDb API by title
- Points: 5
- Happy: Searching TMDb populates title, description, and release date for review before saving.
- Sad: If TMDb API is unreachable, block movie creation completely.
- Performance: Import must finish in 1 database query.
