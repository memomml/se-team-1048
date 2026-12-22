package th.ac.cdti.rottenpotatoes.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import th.ac.cdti.rottenpotatoes.domain.Moviegoer;

/** Form backing object for posting a community review on a movie page. */
public class ReviewForm {

  @NotBlank(message = "Display name is required")
  private String authorName;

  @NotBlank(message = "Email is required")
  @Email(message = "Please enter a valid email address")
  private String authorEmail;

  @NotNull(message = "Score is required")
  @Min(value = 1, message = "Score must be between 1 and 5")
  @Max(value = 5, message = "Score must be between 1 and 5")
  private Integer potatoes;

  @NotBlank(message = "Comment is required")
  @Size(max = 2000, message = "Comment must be at most 2000 characters")
  private String comment;

  /** Builds a validated {@link Moviegoer} from the submitted display name and email. */
  public Moviegoer toAuthor() {
    return new Moviegoer(authorName, authorEmail);
  }

  public String getAuthorName() {
    return authorName;
  }

  public void setAuthorName(String authorName) {
    this.authorName = authorName;
  }

  public String getAuthorEmail() {
    return authorEmail;
  }

  public void setAuthorEmail(String authorEmail) {
    this.authorEmail = authorEmail;
  }

  public Integer getPotatoes() {
    return potatoes;
  }

  public void setPotatoes(Integer potatoes) {
    this.potatoes = potatoes;
  }

  public String getComment() {
    return comment;
  }

  public void setComment(String comment) {
    this.comment = comment;
  }
}
