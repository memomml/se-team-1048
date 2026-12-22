package th.ac.cdti.rottenpotatoes.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;

/** In-memory catalog of movies and their community reviews. */
public final class MovieCatalog {

  private final List<Movie> movies;
  private final List<Review> reviews = new ArrayList<>();

  /** Creates a catalog from an initial list of movies. */
  public MovieCatalog(List<Movie> movies) {
    this.movies = new ArrayList<>(movies);
  }

  /** Adds a movie to the catalog. */
  public void addMovie(Movie movie) {
    movies.add(movie);
  }

  /** Replaces an existing movie matching {@code existingTitle} (case-insensitive). */
  public void updateMovie(String existingTitle, Movie updated) {
    for (int i = 0; i < movies.size(); i++) {
      if (movies.get(i).title().equalsIgnoreCase(existingTitle)) {
        movies.set(i, updated);
        return;
      }
    }
    throw new IllegalArgumentException("movie not found: " + existingTitle);
  }

  /** Returns movies matching the given rating, sorted by title. */
  public List<Movie> byRating(Rating rating) {
    return movies.stream()
        .filter(movie -> movie.rating() == rating)
        .sorted()
        .toList();
  }

  /** Searches movies whose title contains the query (case-insensitive), sorted by title. */
  public List<Movie> searchByTitle(String query) {
    if (query == null || query.isBlank()) {
      return List.of();
    }
    String needle = query.strip().toLowerCase(Locale.ROOT);
    return movies.stream()
        .filter(movie -> movie.title().toLowerCase(Locale.ROOT).contains(needle))
        .sorted()
        .toList();
  }

  /** Returns movie titles sorted alphabetically. */
  public List<String> titlesSorted() {
    return movies.stream().sorted().map(Movie::title).toList();
  }

  /** Returns up to {@code limit} movies sorted newest release first. */
  public List<Movie> newestFirst(int limit) {
    return movies.stream()
        .sorted(Comparator.comparing(Movie::releaseDate).reversed())
        .limit(limit)
        .toList();
  }

  /** Finds a movie by exact title (case-insensitive). */
  public Optional<Movie> findByTitle(String title) {
    return movies.stream()
        .filter(movie -> movie.title().equalsIgnoreCase(title))
        .findFirst();
  }

  /** Adds a review to the catalog, rejecting duplicate reviews by the same email per movie. */
  public void addReview(Review review) {
    boolean alreadyReviewed = reviews.stream()
        .anyMatch(existing -> existing.movie().title().equalsIgnoreCase(review.movie().title())
            && existing.author().email().equalsIgnoreCase(review.author().email()));
    if (alreadyReviewed) {
      throw new IllegalArgumentException("You have already reviewed this movie");
    }
    reviews.add(review);
  }

  /** Returns all reviews for the given movie title (case-insensitive). */
  public List<Review> reviewsFor(String title) {
    return reviews.stream()
        .filter(review -> review.movie().title().equalsIgnoreCase(title))
        .toList();
  }

  /** Returns the average potato score for the given movie title, or empty if no reviews exist. */
  public OptionalDouble averageScore(String title) {
    return reviewsFor(title).stream()
        .mapToInt(Review::potatoes)
        .average();
  }
}
