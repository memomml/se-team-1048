package th.ac.cdti.rottenpotatoes.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import th.ac.cdti.rottenpotatoes.service.MovieNotFoundException;

/** Maps domain and service exceptions to RFC 9457 Problem Details responses. */
@RestControllerAdvice
public class ApiExceptionHandler {

  /** Handles missing movie identifiers with HTTP 404. */
  @ExceptionHandler(MovieNotFoundException.class)
  public ProblemDetail handleMovieNotFound(MovieNotFoundException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
  }

  /** Handles invalid domain inputs with HTTP 400. */
  @ExceptionHandler(IllegalArgumentException.class)
  public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
  }
}
