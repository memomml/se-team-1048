package th.ac.cdti.rottenpotatoes.domain;

import java.util.Objects;

/** Community review with a 1-5 potato score and comment for a movie. */
public record Review(Movie movie, Moviegoer author, int potatoes, String comment) {

  /** Validates review fields. */
  public Review {
    Objects.requireNonNull(movie, "movie");
    Objects.requireNonNull(author, "author");
    Objects.requireNonNull(comment, "comment");
    if (potatoes < 1 || potatoes > 5) {
      throw new IllegalArgumentException("potatoes must be between 1 and 5");
    }
    if (comment.isBlank()) {
      throw new IllegalArgumentException("comment must not be blank");
    }
    comment = comment.strip();
  }
}
