package th.ac.cdti.rottenpotatoes.service;

import java.util.List;
import java.util.OptionalDouble;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Moviegoer;
import th.ac.cdti.rottenpotatoes.domain.Rating;
import th.ac.cdti.rottenpotatoes.persistence.MovieEntity;
import th.ac.cdti.rottenpotatoes.persistence.MovieRepository;
import th.ac.cdti.rottenpotatoes.persistence.ReviewEntity;
import th.ac.cdti.rottenpotatoes.persistence.StoredMovie;
import th.ac.cdti.rottenpotatoes.persistence.StoredReview;

/** Application service for listing, searching, adding, editing, and removing movies. */
@Service
@Transactional(readOnly = true)
public class MovieService {

  private final MovieRepository repository;

  /** Constructs the service with its JPA repository. */
  public MovieService(MovieRepository repository) {
    this.repository = repository;
  }

  /** Lists all movies sorted alphabetically by title. */
  public List<StoredMovie> all() {
    return repository.findAllByOrderByTitleAsc().stream().map(MovieService::toStored).toList();
  }

  /** Lists movies matching the requested rating, sorted by title. */
  public List<StoredMovie> byRating(Rating rating) {
    return repository.findByRatingOrderByTitleAsc(rating).stream()
        .map(MovieService::toStored)
        .toList();
  }

  /** Searches movies whose title contains {@code query} (case-insensitive). */
  public List<StoredMovie> searchByTitle(String query) {
    if (query == null || query.isBlank()) {
      return all();
    }
    return repository.findByTitleContainingIgnoreCaseOrderByTitleAsc(query.strip()).stream()
        .map(MovieService::toStored)
        .toList();
  }

  /** Fetches a single movie or throws {@link MovieNotFoundException}. */
  public StoredMovie get(long id) {
    return toStored(findEntity(id));
  }

  /** Persists a new movie record. */
  @Transactional
  public StoredMovie add(Movie movie) {
    return toStored(repository.save(new MovieEntity(movie)));
  }

  /** Updates an existing movie record. */
  @Transactional
  public StoredMovie update(long id, Movie updated) {
    MovieEntity entity = findEntity(id);
    entity.updateFrom(updated);
    return toStored(entity);
  }

  /** Removes a movie record (and cascades to its reviews). */
  @Transactional
  public void delete(long id) {
    repository.delete(findEntity(id));
  }

  /** Lists reviews for a movie without exposing reviewer emails. */
  public List<StoredReview> reviewsFor(long movieId) {
    return findEntity(movieId).getReviews().stream().map(MovieService::toStoredReview).toList();
  }

  /** Returns the average potato score for a movie, or empty when it has no reviews. */
  public OptionalDouble averageScore(long movieId) {
    return findEntity(movieId).getReviews().stream().mapToInt(ReviewEntity::getPotatoes).average();
  }

  /** Adds a review to a movie, rejecting duplicate reviews by the same email. */
  @Transactional
  public StoredReview addReview(long movieId, Moviegoer author, int potatoes, String comment) {
    MovieEntity entity = findEntity(movieId);
    boolean alreadyReviewed = entity.getReviews().stream()
        .anyMatch(r -> r.getAuthorEmail().equalsIgnoreCase(author.email()));
    if (alreadyReviewed) {
      throw new DuplicateReviewException();
    }
    ReviewEntity review = new ReviewEntity(author, potatoes, comment);
    entity.addReview(review);
    repository.save(entity);
    return toStoredReview(review);
  }

  private MovieEntity findEntity(long id) {
    return repository.findById(id).orElseThrow(() -> new MovieNotFoundException(id));
  }

  private static StoredMovie toStored(MovieEntity entity) {
    return new StoredMovie(entity.getId(), entity.toDomain());
  }

  private static StoredReview toStoredReview(ReviewEntity entity) {
    long reviewId = entity.getId() == null ? 0L : entity.getId();
    return new StoredReview(reviewId, entity.getAuthorName(), entity.getPotatoes(),
        entity.getComment());
  }
}
