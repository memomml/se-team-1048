package th.ac.cdti.rottenpotatoes.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import th.ac.cdti.rottenpotatoes.domain.Rating;

/** Spring Data JPA repository for {@link MovieEntity}. */
public interface MovieRepository extends JpaRepository<MovieEntity, Long> {

  /** Finds all movies with the given rating. */
  List<MovieEntity> findByRating(Rating rating);
}
