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

/** Step definitions for Issues 1-3: filter, search, and movie reviews. */
public class MovieSteps {

  private final List<Movie> movies = new ArrayList<>();
  private final List<Review> pendingReviews = new ArrayList<>();
  private List<String> shown = List.of();
  private List<Review> shownReviews = List.of();
  private OptionalDouble averageScore = OptionalDouble.empty();
  private String statusMessage = "";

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
}
