package th.ac.cdti.rottenpotatoes.web;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import th.ac.cdti.rottenpotatoes.domain.Rating;
import th.ac.cdti.rottenpotatoes.persistence.StoredMovie;
import th.ac.cdti.rottenpotatoes.service.MovieService;

/** Serves HTML pages for browsing, searching, creating, and editing movies. */
@Controller
public class MoviesController {

  private final MovieService movieService;

  /** Creates the controller with the catalog service. */
  public MoviesController(MovieService movieService) {
    this.movieService = movieService;
  }

  /** Supplies all supported MPAA ratings to Thymeleaf views. */
  @ModelAttribute("ratings")
  public Rating[] availableRatings() {
    return Rating.values();
  }

  /** Redirects the home path to the catalog list. */
  @GetMapping("/")
  public String redirectRoot() {
    return "redirect:/movies";
  }

  /** Lists movies, optionally filtered by rating or partial title query. */
  @GetMapping("/movies")
  public String listCatalog(
      @RequestParam(required = false) Rating rating,
      @RequestParam(required = false) String q,
      Model model) {
    List<StoredMovie> entries;
    String emptyText = "No movies in the catalog yet";
    if (rating != null) {
      entries = movieService.byRating(rating);
      emptyText = "No movies with this rating";
    } else if (q != null && !q.isBlank()) {
      entries = movieService.searchByTitle(q);
      emptyText = "No movies found";
    } else {
      entries = movieService.all();
    }
    model.addAttribute("movies", entries);
    model.addAttribute("selectedRating", rating);
    model.addAttribute("query", q == null ? "" : q);
    model.addAttribute("emptyMessage", emptyText);
    return "movies/index";
  }

  /** Shows the blank creation form. */
  @GetMapping("/movies/new")
  public String showCreateForm(Model model) {
    model.addAttribute("movieForm", new MovieForm());
    return "movies/new";
  }

  /** Validates and stores a new movie submission. */
  @PostMapping("/movies")
  public String handleCreate(
      @Valid @ModelAttribute("movieForm") MovieForm form,
      BindingResult errors,
      RedirectAttributes flash) {
    if (errors.hasErrors()) {
      return "movies/new";
    }
    StoredMovie created = movieService.add(form.toDomain());
    flash.addFlashAttribute("notice", "Movie saved! Added '" + created.movie().title() + "'.");
    return "redirect:/movies";
  }

  /** Displays details for one movie. */
  @GetMapping("/movies/{id}")
  public String showDetails(@PathVariable long id, Model model) {
    model.addAttribute("movie", movieService.get(id));
    return "movies/show";
  }

  /** Displays the edit form pre-filled with the stored movie. */
  @GetMapping("/movies/{id}/edit")
  public String showEditForm(@PathVariable long id, Model model) {
    StoredMovie entry = movieService.get(id);
    model.addAttribute("movieId", id);
    model.addAttribute("movieForm", MovieForm.from(entry.movie()));
    return "movies/edit";
  }

  /** Validates and applies changes to an existing movie. */
  @PostMapping("/movies/{id}")
  public String handleUpdate(
      @PathVariable long id,
      @Valid @ModelAttribute("movieForm") MovieForm form,
      BindingResult errors,
      Model model,
      RedirectAttributes flash) {
    if (errors.hasErrors()) {
      model.addAttribute("movieId", id);
      return "movies/edit";
    }
    StoredMovie updated = movieService.update(id, form.toDomain());
    flash.addFlashAttribute("notice", "Movie saved! Updated '" + updated.movie().title() + "'.");
    return "redirect:/movies/" + id;
  }
}
