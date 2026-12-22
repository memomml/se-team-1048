package th.ac.cdti.rottenpotatoes.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import th.ac.cdti.rottenpotatoes.domain.Rating;

/** Spring Data JPA repository for {@link MovieEntity}. */
public interface MovieRepository extends JpaRepository<MovieEntity, Long> {

  /** Finds all movies with the given rating. */
  List<MovieEntity> findByRating(Rating rating);

  /** Finds all movies ordered alphabetically by title. */
  List<MovieEntity> findAllByOrderByTitleAsc();

  /** Finds all movies with the given rating ordered alphabetically by title. */
  List<MovieEntity> findByRatingOrderByTitleAsc(Rating rating);

  /** Finds movies whose title contains {@code titlePart} (case-insensitive), sorted by title. */
  List<MovieEntity> findByTitleContainingIgnoreCaseOrderByTitleAsc(String titlePart);
}
