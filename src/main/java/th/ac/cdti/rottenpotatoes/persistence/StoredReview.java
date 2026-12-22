package th.ac.cdti.rottenpotatoes.persistence;

/** Public view of a stored review; omits author email so it is never exposed to web views. */
public record StoredReview(long id, String authorName, int potatoes, String comment) {}
