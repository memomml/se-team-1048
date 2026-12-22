package th.ac.cdti.rottenpotatoes.persistence;

import th.ac.cdti.rottenpotatoes.domain.Movie;

/** Pairs a persisted movie id with its validated domain {@link Movie} record. */
public record StoredMovie(long id, Movie movie) {}
