package th.ac.cdti.rottenpotatoes.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.MovieCatalog;
import th.ac.cdti.rottenpotatoes.domain.Moviegoer;
import th.ac.cdti.rottenpotatoes.domain.Rating;
import th.ac.cdti.rottenpotatoes.domain.Review;

/** Step definitions for filter, search, movie reviews, and curator movie CRUD. */
public class MovieSteps {

  private final List<Movie> movies = new ArrayList<>();
  private final List<Review> pendingReviews = new ArrayList<>();
  private List<String> shown = List.of();
  private List<Review> shownReviews = List.of();
  private OptionalDouble averageScore = OptionalDouble.empty();
  private String statusMessage = "";
  private String errorMessage = "";

  /** Adds a movie to the catalog. */
  @Given("a movie {string} rated {string} released in {int} is in the catalog")
  public void addMovieToTheCatalog(String title, String label, int year) {
    movies.add(new Movie(title, Rating.fromLabel(label), "", LocalDate.of(year, 1, 1)));
  }

  /** Adds a community review for an existing movie. */
  @Given("a review for {string} by {string} with score {int} and comment {string}")
  public void addReview(String title, String authorName, int score, String comment) {
    Movie movie = new MovieCatalog(movies).findByTitle(title).orElseThrow();
    Moviegoer author = new Moviegoer(authorName, authorName.toLowerCase() + "@example.com");
    pendingReviews.add(new Review(movie, author, score, comment));
  }

  /** Filters movies by rating. */
  @When("I filter movies by rating {string}")
  public void filterMoviesByRating(String label) {
    shown = new MovieCatalog(movies).byRating(Rating.fromLabel(label)).stream()
        .map(Movie::title)
        .toList();
    statusMessage = shown.isEmpty() ? "No movies with this rating" : "";
  }

  /** Searches movies by partial title. */
  @When("I search movies by title {string}")
  public void searchMoviesByTitle(String query) {
    shown = new MovieCatalog(movies).searchByTitle(query).stream()
        .map(Movie::title)
        .toList();
    statusMessage = shown.isEmpty() ? "No movies found" : "";
  }

  /** Views movie details, average score, and reviews. */
  @When("I view details for {string}")
  public void viewMovieDetails(String title) {
    MovieCatalog catalog = new MovieCatalog(movies);
    pendingReviews.forEach(catalog::addReview);
    shownReviews = catalog.reviewsFor(title);
    averageScore = catalog.averageScore(title);
    statusMessage = shownReviews.isEmpty() ? "No reviews yet" : "";
  }

  /** Asserts that a movie title is shown. */
  @Then("I should see {string}")
  public void shouldSee(String title) {
    assertThat(shown).contains(title);
  }

  /** Asserts that a movie title is not shown. */
  @Then("I should not see {string}")
  public void shouldNotSee(String title) {
    assertThat(shown).doesNotContain(title);
  }

  /** Asserts that no movies are shown. */
  @Then("I should see no movies")
  public void shouldSeeNoMovies() {
    assertThat(shown).isEmpty();
  }

  /** Asserts the displayed status message. */
  @Then("the status message should be {string}")
  public void statusMessageShouldBe(String expected) {
    assertThat(statusMessage).isEqualTo(expected);
  }

  /** Asserts the average potato score. */
  @Then("the average score should be {double}")
  public void averageScoreShouldBe(double expected) {
    assertThat(averageScore).hasValue(expected);
  }

  /** Asserts that a review comment is shown. */
  @Then("I should see review comment {string}")
  public void shouldSeeReviewComment(String comment) {
    assertThat(shownReviews).extracting(Review::comment).contains(comment);
  }

  /** Asserts that no reviews are shown. */
  @Then("I should see no reviews")
  public void shouldSeeNoReviews() {
    assertThat(shownReviews).isEmpty();
  }

  /** Adds a valid movie as a curator. */
  @When(
      "the curator adds a movie {string} rated {string} released in {int} "
          + "with description {string}")
  public void curatorAddsMovie(String title, String label, int year, String description) {
    MovieCatalog catalog = new MovieCatalog(movies);
    Movie movie = new Movie(title, Rating.fromLabel(label), description, LocalDate.of(year, 1, 1));
    catalog.addMovie(movie);
    syncMovies(catalog);
    statusMessage = "Movie saved!";
    errorMessage = "";
  }

  /** Edits an existing movie as a curator. */
  @When(
      "the curator edits {string} to {string} rated {string} released in {int} "
          + "with description {string}")
  public void curatorEditsMovie(
      String existingTitle, String newTitle, String label, int year, String description) {
    MovieCatalog catalog = new MovieCatalog(movies);
    Movie updated =
        new Movie(newTitle, Rating.fromLabel(label), description, LocalDate.of(year, 1, 1));
    catalog.updateMovie(existingTitle, updated);
    syncMovies(catalog);
    statusMessage = "Movie saved!";
    errorMessage = "";
  }

  /** Attempts to add a movie and captures any validation error message. */
  @When("the curator tries to add a movie {string} rated {string} released in {int}")
  public void curatorTriesToAddMovie(String title, String label, int year) {
    try {
      curatorAddsMovie(title, label, year, "");
    } catch (IllegalArgumentException ex) {
      errorMessage = ex.getMessage();
      statusMessage = "";
    }
  }

  /** Asserts that the catalog contains a movie with matching title, rating, and year. */
  @Then("the catalog should contain {string} rated {string} released in {int}")
  public void catalogShouldContain(String title, String label, int year) {
    MovieCatalog catalog = new MovieCatalog(movies);
    Movie found = catalog.findByTitle(title).orElseThrow();
    assertThat(found.rating()).isEqualTo(Rating.fromLabel(label));
    assertThat(found.releaseDate().getYear()).isEqualTo(year);
  }

  /** Asserts the validation error captured during a curator action. */
  @Then("the curator error should be {string}")
  public void curatorErrorShouldBe(String expected) {
    assertThat(errorMessage).isEqualTo(expected);
  }

  /** Asserts the total number of movies in the catalog. */
  @Then("the catalog size should be {int}")
  public void catalogSizeShouldBe(int expected) {
    assertThat(movies).hasSize(expected);
  }

  /** Records an existing review by a moviegoer for a movie. */
  @Given(
      "moviegoer {string} with email {string} has already reviewed {string} "
          + "with score {int} and comment {string}")
  public void moviegoerAlreadyReviewed(
      String name, String email, String title, int score, String comment) {
    Movie movie = new MovieCatalog(movies).findByTitle(title).orElseThrow();
    pendingReviews.add(new Review(movie, new Moviegoer(name, email), score, comment));
  }

  /** Posts a review as a moviegoer and captures any rejection message. */
  @When(
      "moviegoer {string} with email {string} posts a score {int} review {string} for {string}")
  public void moviegoerPostsReview(
      String name, String email, int score, String comment, String title) {
    MovieCatalog catalog = new MovieCatalog(movies);
    pendingReviews.forEach(catalog::addReview);
    Movie movie = catalog.findByTitle(title).orElseThrow();
    try {
      Review review = new Review(movie, new Moviegoer(name, email), score, comment);
      catalog.addReview(review);
      pendingReviews.add(review);
      errorMessage = "";
    } catch (IllegalArgumentException ex) {
      errorMessage = ex.getMessage();
    }
  }

  /** Asserts that at least one review was saved for the given movie. */
  @Then("the review is saved for {string}")
  public void reviewIsSavedFor(String title) {
    assertThat(errorMessage).isEmpty();
    MovieCatalog catalog = new MovieCatalog(movies);
    pendingReviews.forEach(catalog::addReview);
    assertThat(catalog.reviewsFor(title)).isNotEmpty();
  }

  /** Asserts the movie's average potato score. */
  @Then("{string} has average score {double}")
  public void movieHasAverageScore(String title, double expected) {
    MovieCatalog catalog = new MovieCatalog(movies);
    pendingReviews.forEach(catalog::addReview);
    assertThat(catalog.averageScore(title)).hasValue(expected);
  }

  /** Asserts the review rejection error message. */
  @Then("the review is rejected with message {string}")
  public void reviewIsRejectedWithMessage(String expected) {
    assertThat(errorMessage).isEqualTo(expected);
  }

  /** Asserts how many reviews are stored for the given movie. */
  @Then("{string} still has {int} review")
  public void movieStillHasReviewCount(String title, int expected) {
    MovieCatalog catalog = new MovieCatalog(movies);
    pendingReviews.forEach(catalog::addReview);
    assertThat(catalog.reviewsFor(title)).hasSize(expected);
  }

  private void syncMovies(MovieCatalog catalog) {
    movies.clear();
    movies.addAll(catalog.newestFirst(Integer.MAX_VALUE));
  }
}
