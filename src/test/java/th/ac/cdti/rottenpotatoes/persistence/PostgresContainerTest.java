package th.ac.cdti.rottenpotatoes.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Moviegoer;
import th.ac.cdti.rottenpotatoes.domain.Rating;

/**
 * Verifies Flyway V1-V2 migrations and JPA entities against real PostgreSQL 17 via Testcontainers.
 * Skipped locally without Docker; runs on GitHub Actions CI.
 */
@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
class PostgresContainerTest {

  @Container
  @ServiceConnection
  static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

  @Autowired
  private MovieRepository movies;

  @Test
  void migrationsAndEntitiesAgreeOnRealPostgres() {
    MovieEntity alien =
        new MovieEntity(new Movie("Alien", Rating.R, "", LocalDate.of(1979, 5, 25)));
    alien.addReview(new ReviewEntity(new Moviegoer("Alice", "alice@example.com"), 5, "Great!"));

    MovieEntity saved = movies.save(alien);

    assertThat(saved.getId()).isNotNull();
    assertThat(movies.findByRating(Rating.R)).containsExactly(saved);
  }
}
