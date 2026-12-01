package th.ac.cdti.rottenpotatoes.domain;

import java.util.Objects;

/** Moviegoer entity identified by display name and email. */
public record Moviegoer(String name, String email) {

  /** Validates and normalizes moviegoer fields. */
  public Moviegoer {
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(email, "email");
    if (name.isBlank()) {
      throw new IllegalArgumentException("name must not be blank");
    }
    if (!email.contains("@")) {
      throw new IllegalArgumentException("email must contain @");
    }
    name = name.strip();
    email = email.strip();
  }
}
