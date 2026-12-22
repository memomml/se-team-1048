package th.ac.cdti.rottenpotatoes.service;

/** Thrown when a moviegoer tries to submit a second review for the same movie. */
public class DuplicateReviewException extends RuntimeException {

  public DuplicateReviewException() {
    super("You have already reviewed this movie");
  }
}
