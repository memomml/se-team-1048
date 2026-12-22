package th.ac.cdti.rottenpotatoes.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Rating;

/**
 * JPA entity for a row in the {@code movies} table ({@code V1__create_movies.sql}).
 * Owns the inverse side of the 1:N association with {@link ReviewEntity}.
 */
@Entity
@Table(name = "movies")
public class MovieEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String title;

  @Enumerated(EnumType.STRING)
  @Column(length = 10)
  private Rating rating;

  @Column(nullable = false, length = 2000)
  private String description;

  @Column(name = "release_date", nullable = false)
  private LocalDate releaseDate;

  @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("id")
  private List<ReviewEntity> reviews = new ArrayList<>();

  /** For JPA only. */
  protected MovieEntity() {}

  /** Creates a new entity from a domain {@link Movie}. */
  public MovieEntity(Movie movie) {
    updateFrom(movie);
  }

  /** Copies fields from a domain {@link Movie}. */
  public void updateFrom(Movie movie) {
    this.title = movie.title();
    this.rating = movie.rating();
    this.description = movie.description();
    this.releaseDate = movie.releaseDate();
  }

  /** Converts this row back into a validated domain {@link Movie}. */
  public Movie toDomain() {
    return new Movie(title, rating, description, releaseDate);
  }

  /** Adds a review and links both sides of the 1:N association. */
  public void addReview(ReviewEntity review) {
    reviews.add(review);
    review.attachTo(this);
  }

  /** Returns the movie's reviews in id order. */
  public List<ReviewEntity> getReviews() {
    return Collections.unmodifiableList(reviews);
  }

  public Long getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public Rating getRating() {
    return rating;
  }

  public String getDescription() {
    return description;
  }

  public LocalDate getReleaseDate() {
    return releaseDate;
  }

  @Override
  public boolean equals(Object other) {
    return this == other
        || (other instanceof MovieEntity that && id != null && id.equals(that.id));
  }

  @Override
  public int hashCode() {
    return MovieEntity.class.hashCode();
  }
}
