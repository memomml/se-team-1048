package th.ac.cdti.rottenpotatoes.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Moviegoer;
import th.ac.cdti.rottenpotatoes.domain.Rating;

/** JPA slice tests for MovieEntity, ReviewEntity (1:N), and Flyway V1-V2 migrations. */
@DataJpaTest
class MoviePersistenceTest {

  @Autowired
  private MovieRepository movies;

  @Autowired
  private TestEntityManager em;

  @Test
  void findByRatingReturnsMatchingMoviesOnly() {
    movies.save(new MovieEntity(new Movie("Aladdin", Rating.G, "", LocalDate.of(1992, 11, 25))));
    movies.save(new MovieEntity(new Movie("Alien", Rating.R, "", LocalDate.of(1979, 5, 25))));

    assertThat(movies.findByRating(Rating.R))
        .extracting(MovieEntity::getTitle)
        .containsExactly("Alien");
    assertThat(movies.findByRating(Rating.NC17)).isEmpty();
  }

  @Test
  void movieSavedWithTwoReviewsReadsBackBoth() {
    MovieEntity alien =
        new MovieEntity(new Movie("Alien", Rating.R, "", LocalDate.of(1979, 5, 25)));
    alien.addReview(new ReviewEntity(new Moviegoer("Alice", "alice@example.com"), 5, "Great!"));
    alien.addReview(new ReviewEntity(new Moviegoer("Bob", "bob@example.com"), 4, "Classic."));

    Long id = movies.save(alien).getId();
    em.flush();
    em.clear();

    MovieEntity reloaded = movies.findById(id).orElseThrow();
    assertThat(reloaded.getReviews())
        .extracting(ReviewEntity::getPotatoes)
        .containsExactly(5, 4);
    assertThat(reloaded.getReviews())
        .extracting(ReviewEntity::getAuthorName)
        .containsExactly("Alice", "Bob");
  }

  @Test
  void deletingMovieCascadesToItsReviews() {
    MovieEntity alien =
        new MovieEntity(new Movie("Alien", Rating.R, "", LocalDate.of(1979, 5, 25)));
    alien.addReview(new ReviewEntity(new Moviegoer("Alice", "alice@example.com"), 5, "Great!"));
    Long id = movies.save(alien).getId();
    em.flush();
    em.clear();

    movies.deleteById(id);
    em.flush();

    Long count = em.getEntityManager()
        .createQuery("select count(r) from ReviewEntity r", Long.class)
        .getSingleResult();
    assertThat(count).isZero();
  }

  @Test
  void duplicateReviewBySameEmailIsRejected() {
    MovieEntity alien =
        new MovieEntity(new Movie("Alien", Rating.R, "", LocalDate.of(1979, 5, 25)));
    alien.addReview(new ReviewEntity(new Moviegoer("Alice", "alice@example.com"), 5, "Great!"));
    alien.addReview(new ReviewEntity(new Moviegoer("Alice", "alice@example.com"), 4, "Again."));

    assertThatThrownBy(() -> {
      movies.save(alien);
      em.flush();
    }).isInstanceOf(DataIntegrityViolationException.class);
  }
}
