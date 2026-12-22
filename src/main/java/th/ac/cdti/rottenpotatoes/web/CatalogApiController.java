package th.ac.cdti.rottenpotatoes.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Rating;
import th.ac.cdti.rottenpotatoes.persistence.StoredMovie;
import th.ac.cdti.rottenpotatoes.service.MovieService;

/** REST API for browsing, searching, creating, and updating movies. */
@RestController
@RequestMapping("/api/movies")
public class CatalogApiController {

  private final MovieService movieService;

  /** Creates the controller with the movie application service. */
  public CatalogApiController(MovieService movieService) {
    this.movieService = movieService;
  }

  /** Lists movies, optionally filtered by MPAA rating or title substring. */
  @GetMapping
  public List<MovieDto> listMovies(
      @RequestParam(required = false) Rating rating,
      @RequestParam(required = false) String q) {
    List<StoredMovie> entries;
    if (rating != null) {
      entries = movieService.byRating(rating);
    } else if (q != null && !q.isBlank()) {
      entries = movieService.searchByTitle(q);
    } else {
      entries = movieService.all();
    }
    return entries.stream().map(MovieDto::from).toList();
  }

  /** Returns a single movie by its identifier. */
  @GetMapping("/{id}")
  public MovieDto getMovie(@PathVariable long id) {
    return MovieDto.from(movieService.get(id));
  }

  /** Creates a new movie and returns HTTP 201 with its Location header. */
  @PostMapping
  public ResponseEntity<MovieDto> createMovie(@Valid @RequestBody MoviePayload payload) {
    StoredMovie created = movieService.add(payload.toDomain());
    return ResponseEntity.created(URI.create("/api/movies/" + created.id()))
        .body(MovieDto.from(created));
  }

  /** Replaces an existing movie's metadata and returns HTTP 200. */
  @PutMapping("/{id}")
  public MovieDto updateMovie(
      @PathVariable long id, @Valid @RequestBody MoviePayload payload) {
    return MovieDto.from(movieService.update(id, payload.toDomain()));
  }

  /** Validated JSON request payload for creating or updating a movie. */
  public record MoviePayload(
      @NotBlank(message = "Title cannot be blank") String title,
      @NotNull(message = "Rating is required") Rating rating,
      String description,
      @NotNull(message = "Release year is required")
          @Min(value = 1930, message = "Year must be >= 1930")
          Integer releaseYear) {

    /** Converts this request payload into a domain {@link Movie}. */
    public Movie toDomain() {
      return new Movie(
          title,
          rating,
          description == null ? "" : description,
          LocalDate.of(releaseYear, 1, 1));
    }
  }

  /** JSON response representation of a stored movie. */
  public record MovieDto(
      long id,
      String title,
      Rating rating,
      String ratingLabel,
      String description,
      int releaseYear) {

    /** Builds a response DTO from a {@link StoredMovie}. */
    public static MovieDto from(StoredMovie stored) {
      Movie movie = stored.movie();
      return new MovieDto(
          stored.id(),
          movie.title(),
          movie.rating(),
          movie.rating().label(),
          movie.description(),
          movie.releaseDate().getYear());
    }
  }
}
