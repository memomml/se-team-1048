package th.ac.cdti.rottenpotatoes.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Unit tests for MovieCatalog filtering, searching, and review aggregation. */
class MovieCatalogTest {

  private final Movie mib =
      new Movie("Men In Black", Rating.PG13, "Aliens", LocalDate.of(1997, 7, 2));
  private final Movie alien =
      new Movie("Alien", Rating.R, "Space", LocalDate.of(1979, 5, 25));
  private final Movie aladdin =
      new Movie("Aladdin", Rating.G, "Genie", LocalDate.of(1992, 11, 25));

  @Test
  void filtersByRatingAndHandlesEmptyMatch() {
    MovieCatalog catalog = new MovieCatalog(List.of(mib, alien, aladdin));

    assertThat(catalog.byRating(Rating.PG13)).containsExactly(mib);
    assertThat(catalog.byRating(Rating.NC17)).isEmpty();
  }

  @Test
  void searchesByPartialTitleCaseInsensitively() {
    MovieCatalog catalog = new MovieCatalog(List.of(mib, alien, aladdin));

    assertThat(catalog.searchByTitle("al")).containsExactly(aladdin, alien);
    assertThat(catalog.searchByTitle("unknown")).isEmpty();
    assertThat(catalog.searchByTitle("  ")).isEmpty();
  }

  @Test
  void computesReviewsAndAverageScore() {
    MovieCatalog catalog = new MovieCatalog(List.of(mib, alien));
    Moviegoer alice = new Moviegoer("Alice", "alice@example.com");
    Moviegoer bob = new Moviegoer("Bob", "bob@example.com");

    catalog.addReview(new Review(mib, alice, 5, "Fun sci-fi"));
    catalog.addReview(new Review(mib, bob, 3, "Good classic"));

    assertThat(catalog.reviewsFor("Men In Black")).hasSize(2);
    assertThat(catalog.averageScore("Men In Black")).hasValue(4.0);
    assertThat(catalog.reviewsFor("Alien")).isEmpty();
    assertThat(catalog.averageScore("Alien")).isEmpty();
  }

  @Test
  void validatesMovieAndReviewRules() {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new Movie(" ", Rating.G, "", LocalDate.of(2000, 1, 1)));
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new Movie("Old", Rating.G, "", LocalDate.of(1920, 1, 1)));
    assertThatIllegalArgumentException().isThrownBy(() -> Rating.fromLabel("X"));
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new Moviegoer("Alice", "invalid-email"));
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new Review(mib, new Moviegoer("A", "a@b.c"), 6, "Too high"));
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new Review(mib, new Moviegoer("A", "a@b.c"), 4, " "));
  }

  @Test
  void rejectsDuplicateReviewBySameEmailForSameMovie() {
    MovieCatalog catalog = new MovieCatalog(List.of(aladdin));
    catalog.addReview(
        new Review(aladdin, new Moviegoer("Alice", "alice@example.com"), 5, "Great family film"));

    assertThatIllegalArgumentException()
        .isThrownBy(() -> catalog.addReview(
            new Review(aladdin, new Moviegoer("Alice", "ALICE@example.com"), 4, "Second review")))
        .withMessage("You have already reviewed this movie");
  }
}
