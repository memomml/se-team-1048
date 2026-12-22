package th.ac.cdti.rottenpotatoes.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Moviegoer;
import th.ac.cdti.rottenpotatoes.domain.Rating;
import th.ac.cdti.rottenpotatoes.persistence.MovieEntity;
import th.ac.cdti.rottenpotatoes.persistence.MovieRepository;
import th.ac.cdti.rottenpotatoes.persistence.ReviewEntity;
import th.ac.cdti.rottenpotatoes.persistence.StoredMovie;
import th.ac.cdti.rottenpotatoes.persistence.StoredReview;

/** Unit tests for {@link MovieService}. */
@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

  @Mock
  private MovieRepository repository;

  @InjectMocks
  private MovieService service;

  private static MovieEntity entityWithId(long id, Movie movie) {
    MovieEntity entity = new MovieEntity(movie);
    ReflectionTestUtils.setField(entity, "id", id);
    return entity;
  }

  private static Movie sampleMovie(String title, Rating rating, int year) {
    return new Movie(title, rating, "Sample description", LocalDate.of(year, 1, 1));
  }

  @Test
  void allReturnsMappedStoredMovies() {
    MovieEntity entity = entityWithId(1L, sampleMovie("Aladdin", Rating.G, 1992));
    when(repository.findAllByOrderByTitleAsc()).thenReturn(List.of(entity));

    List<StoredMovie> result = service.all();

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().id()).isEqualTo(1L);
    assertThat(result.getFirst().movie().title()).isEqualTo("Aladdin");
  }

  @Test
  void byRatingFiltersThroughRepository() {
    MovieEntity entity = entityWithId(2L, sampleMovie("Men In Black", Rating.PG13, 1997));
    when(repository.findByRatingOrderByTitleAsc(Rating.PG13)).thenReturn(List.of(entity));

    List<StoredMovie> result = service.byRating(Rating.PG13);

    assertThat(result).extracting(m -> m.movie().title()).containsExactly("Men In Black");
  }

  @Test
  void searchByTitleDelegatesToAllWhenBlankOrNull() {
    MovieEntity entity = entityWithId(1L, sampleMovie("Aladdin", Rating.G, 1992));
    when(repository.findAllByOrderByTitleAsc()).thenReturn(List.of(entity));

    assertThat(service.searchByTitle("   ")).hasSize(1);
    assertThat(service.searchByTitle(null)).hasSize(1);
  }

  @Test
  void searchByTitleStripsQuery() {
    MovieEntity entity = entityWithId(1L, sampleMovie("Aladdin", Rating.G, 1992));
    when(repository.findByTitleContainingIgnoreCaseOrderByTitleAsc("al"))
        .thenReturn(List.of(entity));

    List<StoredMovie> result = service.searchByTitle("  al  ");

    assertThat(result).extracting(m -> m.movie().title()).containsExactly("Aladdin");
  }

  @Test
  void getReturnsStoredMovieWhenFound() {
    MovieEntity entity = entityWithId(3L, sampleMovie("Alien", Rating.R, 1979));
    when(repository.findById(3L)).thenReturn(Optional.of(entity));

    StoredMovie result = service.get(3L);

    assertThat(result.id()).isEqualTo(3L);
    assertThat(result.movie().title()).isEqualTo("Alien");
  }

  @Test
  void getThrowsWhenMissing() {
    when(repository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.get(99L))
        .isInstanceOf(MovieNotFoundException.class)
        .hasMessageContaining("99");
  }

  @Test
  void addSavesAndReturnsStoredMovie() {
    Movie movie = sampleMovie("Men In Black", Rating.PG13, 1997);
    MovieEntity saved = entityWithId(5L, movie);
    when(repository.save(any(MovieEntity.class))).thenReturn(saved);

    StoredMovie result = service.add(movie);

    assertThat(result.id()).isEqualTo(5L);
    assertThat(result.movie().title()).isEqualTo("Men In Black");
  }

  @Test
  void updateMutatesExistingEntity() {
    MovieEntity existing = entityWithId(1L, sampleMovie("Aladdin", Rating.G, 1992));
    when(repository.findById(1L)).thenReturn(Optional.of(existing));
    Movie updated = sampleMovie("Aladdin (Special)", Rating.PG, 1992);

    StoredMovie result = service.update(1L, updated);

    assertThat(result.id()).isEqualTo(1L);
    assertThat(result.movie().title()).isEqualTo("Aladdin (Special)");
    assertThat(result.movie().rating()).isEqualTo(Rating.PG);
  }

  @Test
  void updateThrowsWhenMissing() {
    when(repository.findById(77L)).thenReturn(Optional.empty());
    Movie updated = sampleMovie("Ghost", Rating.PG13, 1990);

    assertThatThrownBy(() -> service.update(77L, updated))
        .isInstanceOf(MovieNotFoundException.class);
  }

  @Test
  void deleteRemovesExistingEntity() {
    MovieEntity existing = entityWithId(1L, sampleMovie("Aladdin", Rating.G, 1992));
    when(repository.findById(1L)).thenReturn(Optional.of(existing));

    service.delete(1L);

    verify(repository).delete(existing);
  }

  @Test
  void deleteThrowsWhenMissing() {
    when(repository.findById(88L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.delete(88L))
        .isInstanceOf(MovieNotFoundException.class);
  }

  @Test
  void addReviewSavesReviewAndComputesAverage() {
    MovieEntity existing = entityWithId(1L, sampleMovie("Aladdin", Rating.G, 1992));
    when(repository.findById(1L)).thenReturn(Optional.of(existing));

    StoredReview saved = service.addReview(
        1L, new Moviegoer("Alice", "alice@example.com"), 5, "Great family film");

    assertThat(saved.authorName()).isEqualTo("Alice");
    assertThat(saved.potatoes()).isEqualTo(5);
    assertThat(saved.comment()).isEqualTo("Great family film");
    verify(repository).save(existing);
    assertThat(service.averageScore(1L)).hasValue(5.0);
    assertThat(service.reviewsFor(1L)).hasSize(1);
  }

  @Test
  void addReviewRejectsDuplicateEmailCaseInsensitively() {
    MovieEntity existing = entityWithId(1L, sampleMovie("Aladdin", Rating.G, 1992));
    existing.addReview(new ReviewEntity(
        new Moviegoer("Alice", "alice@example.com"), 5, "Great family film"));
    when(repository.findById(1L)).thenReturn(Optional.of(existing));

    assertThatThrownBy(() -> service.addReview(
        1L, new Moviegoer("Alice", "ALICE@example.com"), 4, "Second review"))
        .isInstanceOf(DuplicateReviewException.class)
        .hasMessage("You have already reviewed this movie");
  }

  @Test
  void reviewsForThrowsWhenMovieMissing() {
    when(repository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.reviewsFor(99L))
        .isInstanceOf(MovieNotFoundException.class);
  }
}
