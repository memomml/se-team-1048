package th.ac.cdti.rottenpotatoes.service;

/** Thrown when a requested movie identifier does not exist in the catalog. */
public class MovieNotFoundException extends RuntimeException {

  /** Creates the exception for the missing movie identifier. */
  public MovieNotFoundException(long movieId) {
    super("Movie not found: " + movieId);
  }
}
