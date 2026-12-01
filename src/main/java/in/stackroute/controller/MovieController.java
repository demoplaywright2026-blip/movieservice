package in.stackroute.controller;


import in.stackroute.dto.MovieRequestDTO;
import in.stackroute.dto.MovieResponseDTO;
import in.stackroute.entity.Movie;
import in.stackroute.exception.MovieAlreadyExistException;
import in.stackroute.exception.MovieNotFoundException;
import in.stackroute.service.MovieService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
//import jakarta.ws.rs.Path;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(
        name = "Movies",
        description = "APIs for creating, retrieving, updating and deleting movies in the movie catalog."
)

//Controller handled Request and Response that flow between Client and Server(Service)
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

//
//    public MovieController(MovieService movieService) {
//        this.movieService = movieService;
//    }

    /**
     * Internal health check /test endpoint.
     * Hidden from Swagger because this is not a business API.
     */
    @Hidden
    @GetMapping("/health")
    public Map<String,String> server() {
        return Map.of("status","up",
                "message","Movie Services is up and Running");
    }


//    Add a Movie

    @PostMapping(
            value = "/movies"
    )

    public ResponseEntity<MovieResponseDTO> addMovie(
            @Valid @RequestBody MovieRequestDTO movie) throws MovieAlreadyExistException {
//    {
//        Movie newMovie=null;
//        try {
//            newMovie=movieService.addMovie(movie);
//        } catch (MovieAlreadyExistException e) {
//            return new ResponseEntity<String>(e.getMessage());
//        }
//        return new ResponseEntity<Movie>(newMovie);

        MovieResponseDTO newMovie = movieService.addMovie(movie);
        return ResponseEntity.status(HttpStatus.CREATED).body(newMovie);

    }

//    Getting all the Movie


    @GetMapping(
            value = "/movies"

    )

    public ResponseEntity<List<MovieResponseDTO>> getAll() {
        List<MovieResponseDTO> movies = movieService.getAll();
//        return ResponseEntity.ok(movies);
        return ResponseEntity.ok().body(movies);


    }
//    Getting Movie By Movie Id

    @GetMapping(
            value = "/movies/{id}"

    )// here id is a Path Parameter which is Attached to the URL

    public ResponseEntity<MovieResponseDTO> getMovieById(
            @PathVariable("id") Long movieId) throws MovieNotFoundException {
        return ResponseEntity.ok(movieService.getMovieById(movieId));
    }


    @GetMapping(
            value = "/movies/genre/{genre}"

    )    // here genre is a Path Parameter which is Attached to the URL

    public ResponseEntity<List<MovieResponseDTO>> getMovieByGenre(

            @PathVariable("genre") String genre) throws MovieNotFoundException {
        return ResponseEntity.ok(movieService.getMovieByGenre(genre));
    }



//    Update an existing movie

    @PutMapping(
            value = "/movies/{id}"

    )

    public ResponseEntity<MovieResponseDTO> updateMovie(

            @PathVariable("id") Long movieId,

            @Valid @RequestBody MovieRequestDTO movieToBeUpdated) throws MovieNotFoundException {
        return ResponseEntity.ok(movieService.updateMovie(movieId, movieToBeUpdated));

    }

//    Delete a movie

    @DeleteMapping("/movies/{id}")

    public ResponseEntity<Void> deleteMovie(
            @PathVariable("id") Long movieId) throws MovieNotFoundException {
        movieService.deleteMovie(movieId);
        return ResponseEntity.noContent().build();

    }

    @GetMapping(
            value = "/movies/title/{title}"

    )    // here genre is a Path Parameter which is Attached to the URL

    public ResponseEntity<MovieResponseDTO> getMovieByTitle(

            @PathVariable("title") String title) throws MovieNotFoundException {
        return ResponseEntity.ok(movieService.getMovieByTitle(title));
    }



}
