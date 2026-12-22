package th.ac.cdti.rottenpotatoes.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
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
import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import th.ac.cdti.rottenpotatoes.domain.Movie;
import th.ac.cdti.rottenpotatoes.domain.Moviegoer;
import th.ac.cdti.rottenpotatoes.domain.Rating;
import th.ac.cdti.rottenpotatoes.persistence.StoredMovie;
import th.ac.cdti.rottenpotatoes.persistence.StoredReview;
import th.ac.cdti.rottenpotatoes.service.DuplicateReviewException;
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

  @Test
  void showDetailsDisplaysReviewsAndHidesEmail() throws Exception {
    when(movieService.get(1L)).thenReturn(stored(1L, "Aladdin", Rating.G, 1992));
    when(movieService.reviewsFor(1L))
        .thenReturn(List.of(new StoredReview(1L, "Alice", 5, "Great family film")));
    when(movieService.averageScore(1L)).thenReturn(OptionalDouble.of(5.0));

    mockMvc.perform(get("/movies/1"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/show"))
        .andExpect(content().string(containsString("5.0")))
        .andExpect(content().string(containsString("Alice")))
        .andExpect(content().string(containsString("Great family film")))
        .andExpect(content().string(not(containsString("@"))));
  }

  @Test
  void postReviewValidRedirectsWithFlashNotice() throws Exception {
    when(movieService.addReview(
        eq(1L), any(Moviegoer.class), eq(5), eq("Great family film")))
        .thenReturn(new StoredReview(1L, "Alice", 5, "Great family film"));

    mockMvc.perform(post("/movies/1/reviews")
            .param("authorName", "Alice")
            .param("authorEmail", "alice@example.com")
            .param("potatoes", "5")
            .param("comment", "Great family film"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/movies/1"))
        .andExpect(flash().attributeExists("notice"));

    verify(movieService).addReview(
        eq(1L), eq(new Moviegoer("Alice", "alice@example.com")), eq(5), eq("Great family film"));
  }

  @Test
  void postReviewInvalidRedisplaysFormWithoutSaving() throws Exception {
    when(movieService.get(1L)).thenReturn(stored(1L, "Aladdin", Rating.G, 1992));
    when(movieService.reviewsFor(1L)).thenReturn(List.of());
    when(movieService.averageScore(1L)).thenReturn(OptionalDouble.empty());

    mockMvc.perform(post("/movies/1/reviews")
            .param("authorName", " ")
            .param("authorEmail", "not-an-email")
            .param("potatoes", "6")
            .param("comment", ""))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/show"))
        .andExpect(model().attributeHasFieldErrors(
            "reviewForm", "authorName", "authorEmail", "potatoes", "comment"));

    verify(movieService, never()).addReview(any(Long.class), any(), anyInt(), anyString());
  }

  @Test
  void postReviewDuplicateShowsErrorMessageWithoutRedirect() throws Exception {
    when(movieService.get(1L)).thenReturn(stored(1L, "Aladdin", Rating.G, 1992));
    when(movieService.reviewsFor(1L))
        .thenReturn(List.of(new StoredReview(1L, "Alice", 5, "Great family film")));
    when(movieService.averageScore(1L)).thenReturn(OptionalDouble.of(5.0));
    when(movieService.addReview(
        eq(1L), any(Moviegoer.class), eq(4), eq("Second review")))
        .thenThrow(new DuplicateReviewException());

    mockMvc.perform(post("/movies/1/reviews")
            .param("authorName", "Alice")
            .param("authorEmail", "alice@example.com")
            .param("potatoes", "4")
            .param("comment", "Second review"))
        .andExpect(status().isOk())
        .andExpect(view().name("movies/show"))
        .andExpect(content().string(containsString("You have already reviewed this movie")));
  }
}
