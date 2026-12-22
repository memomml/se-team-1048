package th.ac.cdti.rottenpotatoes.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Rating;
import th.ac.cdti.rottenpotatoes.persistence.StoredMovie;
import th.ac.cdti.rottenpotatoes.service.MovieService;

/** Web MVC slice tests for {@link MoviesController}. */
@WebMvcTest(MoviesController.class)
class CatalogPagesTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private MovieService movieService;

  private static StoredMovie stored(long id, String title, Rating rating, int year) {
    return new StoredMovie(id, new Movie(title, rating, "Desc", LocalDate.of(year, 1, 1)));
  }

  @Test
  void rootRedirectsToMovies() throws Exception {
    mockMvc.perform(get("/"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/movies"));
  }

  @Test
  void listMoviesRendersCatalogTable() throws Exception {
    when(movieService.all()).thenReturn(List.of(stored(1L, "Aladdin", Rating.G, 1992)));

    mockMvc.perform(get("/movies"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/index"))
        .andExpect(content().string(containsString("Aladdin")));
  }

  @Test
  void filterByRatingShowsEmptyMessageWhenNoneMatch() throws Exception {
    when(movieService.byRating(Rating.PG13)).thenReturn(List.of());

    mockMvc.perform(get("/movies").param("rating", "PG13"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/index"))
        .andExpect(content().string(containsString("No movies with this rating")));
  }

  @Test
  void searchByTitleShowsEmptyMessageWhenNoneMatch() throws Exception {
    when(movieService.searchByTitle("zzz")).thenReturn(List.of());

    mockMvc.perform(get("/movies").param("q", "zzz"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/index"))
        .andExpect(content().string(containsString("No movies found")));
  }

  @Test
  void showCreateFormRendersNewTemplate() throws Exception {
    mockMvc.perform(get("/movies/new"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/new"))
        .andExpect(model().attributeExists("movieForm", "ratings"));
  }

  @Test
  void createMovieValidRedirectsWithFlashNotice() throws Exception {
    when(movieService.add(any(Movie.class)))
        .thenReturn(stored(10L, "Men In Black", Rating.PG13, 1997));

    mockMvc.perform(post("/movies")
            .param("title", "Men In Black")
            .param("rating", "PG13")
            .param("releaseYear", "1997")
            .param("description", "Sci-fi"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/movies"))
        .andExpect(flash().attributeExists("notice"));

    verify(movieService).add(any(Movie.class));
  }

  @Test
  void createMovieInvalidRedisplaysFormWithoutSaving() throws Exception {
    mockMvc.perform(post("/movies")
            .param("title", "")
            .param("rating", "PG13")
            .param("releaseYear", "1920"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/new"))
        .andExpect(model().attributeHasFieldErrors("movieForm", "title", "releaseYear"));

    verify(movieService, never()).add(any(Movie.class));
  }

  @Test
  void showDetailsRendersMoviePage() throws Exception {
    when(movieService.get(1L)).thenReturn(stored(1L, "Aladdin", Rating.G, 1992));

    mockMvc.perform(get("/movies/1"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/show"))
        .andExpect(content().string(containsString("Aladdin")));
  }

  @Test
  void showEditFormPopulatesExistingMovie() throws Exception {
    when(movieService.get(1L)).thenReturn(stored(1L, "Aladdin", Rating.G, 1992));

    mockMvc.perform(get("/movies/1/edit"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/edit"))
        .andExpect(model().attribute("movieId", 1L))
        .andExpect(model().attributeExists("movieForm"));
  }

  @Test
  void updateMovieValidRedirectsToDetails() throws Exception {
    when(movieService.update(eq(1L), any(Movie.class)))
        .thenReturn(stored(1L, "Aladdin (Special)", Rating.PG, 1992));

    mockMvc.perform(post("/movies/1")
            .param("title", "Aladdin (Special)")
            .param("rating", "PG")
            .param("releaseYear", "1992")
            .param("description", "Remastered"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/movies/1"))
        .andExpect(flash().attributeExists("notice"));

    verify(movieService).update(eq(1L), any(Movie.class));
  }

  @Test
  void updateMovieInvalidRedisplaysEditFormWithId() throws Exception {
    mockMvc.perform(post("/movies/1")
            .param("title", " ")
            .param("rating", "PG")
            .param("releaseYear", "1910"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/edit"))
        .andExpect(model().attribute("movieId", 1L))
        .andExpect(model().attributeHasFieldErrors("movieForm", "title", "releaseYear"));

    verify(movieService, never()).update(eq(1L), any(Movie.class));
  }
}
