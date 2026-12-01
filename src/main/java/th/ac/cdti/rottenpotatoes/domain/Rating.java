package th.ac.cdti.rottenpotatoes.domain;

/** MPAA film ratings supported by Rotten Potatoes. */
public enum Rating {
  G("G"),
  PG("PG"),
  PG13("PG-13"),
  R("R"),
  NC17("NC-17");

  private final String label;

  Rating(String label) {
    this.label = label;
  }

  /** Returns the display label for this rating. */
  public String label() {
    return label;
  }

  /** Parses a rating from its display label. */
  public static Rating fromLabel(String label) {
    for (Rating rating : values()) {
      if (rating.label.equals(label)) {
        return rating;
      }
    }
    throw new IllegalArgumentException("unknown rating: " + label);
  }
}
