package th.ac.cdti.rottenpotatoes.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import th.ac.cdti.rottenpotatoes.domain.Moviegoer;

/**
 * JPA entity for a row in the {@code reviews} table ({@code V2__add_reviews.sql}).
 * Owning side of the 1:N association with {@link MovieEntity}.
 */
@Entity
@Table(name = "reviews")
public class ReviewEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "movie_id", nullable = false)
  private MovieEntity movie;

  @Column(name = "author_name", nullable = false, length = 120)
  private String authorName;

  @Column(name = "author_email", nullable = false)
  private String authorEmail;

  @Column(nullable = false)
  private int potatoes;

  @Column(nullable = false, length = 2000)
  private String comment;

  /** For JPA only. */
  protected ReviewEntity() {}

  /** Creates a review to be attached via {@link MovieEntity#addReview(ReviewEntity)}. */
  public ReviewEntity(Moviegoer author, int potatoes, String comment) {
    if (potatoes < 1 || potatoes > 5) {
      throw new IllegalArgumentException("potatoes must be between 1 and 5");
    }
    if (comment == null || comment.isBlank()) {
      throw new IllegalArgumentException("comment must not be blank");
    }
    this.authorName = author.name();
    this.authorEmail = author.email();
    this.potatoes = potatoes;
    this.comment = comment.strip();
  }

  void attachTo(MovieEntity movie) {
    this.movie = movie;
  }

  public Long getId() {
    return id;
  }

  public MovieEntity getMovie() {
    return movie;
  }

  public String getAuthorName() {
    return authorName;
  }

  public String getAuthorEmail() {
    return authorEmail;
  }

  public int getPotatoes() {
    return potatoes;
  }

  public String getComment() {
    return comment;
  }

  @Override
  public boolean equals(Object other) {
    return this == other
        || (other instanceof ReviewEntity that && id != null && id.equals(that.id));
  }

  @Override
  public int hashCode() {
    return ReviewEntity.class.hashCode();
  }
}
