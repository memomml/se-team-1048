package th.ac.cdti.rottenpotatoes.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Rating;

/** Form backing object for adding or editing a movie via Thymeleaf pages. */
public class MovieForm {

  @NotBlank(message = "Title cannot be blank")
  private String title = "";

  @NotNull(message = "Please choose a rating")
  private Rating rating;

  private String description = "";

  @NotNull(message = "Release year is required")
  @Min(value = 1930, message = "Year must be >= 1930")
  private Integer releaseYear;

  /** Populates a form instance from an existing domain movie. */
  public static MovieForm from(Movie movie) {
    MovieForm form = new MovieForm();
    form.setTitle(movie.title());
    form.setRating(movie.rating());
    form.setDescription(movie.description());
    form.setReleaseYear(movie.releaseDate().getYear());
    return form;
  }

  /** Converts this validated form to a domain {@link Movie}. */
  public Movie toDomain() {
    return new Movie(
        title,
        rating,
        description == null ? "" : description,
        LocalDate.of(releaseYear, 1, 1));
  }

  /** Returns the submitted title. */
  public String getTitle() {
    return title;
  }

  /** Sets the movie title. */
  public void setTitle(String title) {
    this.title = title;
  }

  /** Returns the selected rating. */
  public Rating getRating() {
    return rating;
  }

  /** Sets the movie rating. */
  public void setRating(Rating rating) {
    this.rating = rating;
  }

  /** Returns the movie description. */
  public String getDescription() {
    return description;
  }

  /** Sets the movie description. */
  public void setDescription(String description) {
    this.description = description;
  }

  /** Returns the release year. */
  public Integer getReleaseYear() {
    return releaseYear;
  }

  /** Sets the release year. */
  public void setReleaseYear(Integer releaseYear) {
    this.releaseYear = releaseYear;
  }
}
