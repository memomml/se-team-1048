package th.ac.cdti.rottenpotatoes.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Rating;
import th.ac.cdti.rottenpotatoes.persistence.MovieEntity;
import th.ac.cdti.rottenpotatoes.persistence.MovieRepository;
import th.ac.cdti.rottenpotatoes.persistence.StoredMovie;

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

  private MovieEntity findEntity(long id) {
    return repository.findById(id).orElseThrow(() -> new MovieNotFoundException(id));
  }

  private static StoredMovie toStored(MovieEntity entity) {
    return new StoredMovie(entity.getId(), entity.toDomain());
  }
}
