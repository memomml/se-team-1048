package th.ac.cdti.rottenpotatoes.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Rating;
import th.ac.cdti.rottenpotatoes.persistence.StoredMovie;
import th.ac.cdti.rottenpotatoes.service.MovieNotFoundException;
import th.ac.cdti.rottenpotatoes.service.MovieService;

/** Web MVC slice tests for {@link CatalogApiController} and {@link ApiExceptionHandler}. */
@WebMvcTest({CatalogApiController.class, ApiExceptionHandler.class})
class CatalogApiTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private MovieService movieService;

  private static StoredMovie stored(long id, String title, Rating rating, int year) {
    return new StoredMovie(id, new Movie(title, rating, "Desc", LocalDate.of(year, 1, 1)));
  }

  @Test
  void listMoviesReturnsJsonArray() throws Exception {
    when(movieService.all()).thenReturn(List.of(stored(1L, "Aladdin", Rating.G, 1992)));

    mockMvc.perform(get("/api/movies"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].title").value("Aladdin"))
        .andExpect(jsonPath("$[0].ratingLabel").value("G"));
  }

  @Test
  void listMoviesFiltersByRating() throws Exception {
    when(movieService.byRating(Rating.PG13))
        .thenReturn(List.of(stored(2L, "Men In Black", Rating.PG13, 1997)));

    mockMvc.perform(get("/api/movies").param("rating", "PG13"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].title").value("Men In Black"))
        .andExpect(jsonPath("$[0].ratingLabel").value("PG-13"));
  }

  @Test
  void listMoviesSearchesByTitle() throws Exception {
    when(movieService.searchByTitle("al"))
        .thenReturn(List.of(stored(1L, "Aladdin", Rating.G, 1992)));

    mockMvc.perform(get("/api/movies").param("q", "al"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].title").value("Aladdin"));
  }

  @Test
  void getMovieReturnsSingleDto() throws Exception {
    when(movieService.get(1L)).thenReturn(stored(1L, "Aladdin", Rating.G, 1992));

    mockMvc.perform(get("/api/movies/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.ratingLabel").value("G"))
        .andExpect(jsonPath("$.releaseYear").value(1992));
  }

  @Test
  void getMissingMovieReturnsNotFoundProblemDetail() throws Exception {
    when(movieService.get(99L)).thenThrow(new MovieNotFoundException(99L));

    mockMvc.perform(get("/api/movies/99"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.detail").exists());
  }

  @Test
  void createMovieReturnsCreatedWithLocation() throws Exception {
    when(movieService.add(any(Movie.class)))
        .thenReturn(stored(1L, "Men In Black", Rating.PG13, 1997));

    mockMvc.perform(post("/api/movies")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"title":"Men In Black","rating":"PG13","description":"Sci-fi","releaseYear":1997}
                """))
        .andExpect(status().isCreated())
        .andExpect(header().string("Location", "/api/movies/1"))
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.title").value("Men In Black"));
  }

  @Test
  void createMovieRejectsInvalidPayload() throws Exception {
    mockMvc.perform(post("/api/movies")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"title":"","rating":"PG13","description":"","releaseYear":1920}
                """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void updateMovieReturnsUpdatedDto() throws Exception {
    when(movieService.update(eq(1L), any(Movie.class)))
        .thenReturn(stored(1L, "Aladdin (Special)", Rating.PG, 1992));

    mockMvc.perform(put("/api/movies/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"title":"Aladdin (Special)","rating":"PG","description":"New","releaseYear":1992}
                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Aladdin (Special)"))
        .andExpect(jsonPath("$.ratingLabel").value("PG"));
  }

  @Test
  void updateMissingMovieReturnsNotFound() throws Exception {
    when(movieService.update(eq(99L), any(Movie.class)))
        .thenThrow(new MovieNotFoundException(99L));

    mockMvc.perform(put("/api/movies/99")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"title":"Ghost","rating":"PG13","description":"","releaseYear":1990}
                """))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.detail").exists());
  }
}
