package th.ac.cdti.rottenpotatoes.domain;

import java.time.LocalDate;
import java.util.Objects;

/** Movie domain entity with title, MPAA rating, description, and release date. */
public record Movie(String title, Rating rating, String description, LocalDate releaseDate)
    implements Comparable<Movie> {

  /** Validates and normalizes movie fields. */
  public Movie {
    Objects.requireNonNull(title, "title");
    Objects.requireNonNull(rating, "rating");
    Objects.requireNonNull(releaseDate, "releaseDate");
    if (title.isBlank()) {
      throw new IllegalArgumentException("title must not be blank");
    }
    if (releaseDate.getYear() < 1930) {
      throw new IllegalArgumentException("release year must be 1930 or later");
    }
    title = title.strip();
    description = description == null ? "" : description;
  }

  @Override
  public int compareTo(Movie other) {
    return title.compareToIgnoreCase(other.title);
  }
}
