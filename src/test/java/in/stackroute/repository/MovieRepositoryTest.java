package in.stackroute.repository;

import in.stackroute.entity.Movie;
import in.stackroute.exception.MovieNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @DataJpaTest loads only the JPA slice against an embedded H2 database
 * (application-test.properties), so these are real persistence integration
 * tests rather than mocked unit tests.
 */
@DataJpaTest
@DisplayName("MovieRepository integration tests")
class MovieRepositoryTest {

    @Autowired
    private MovieRepository movieRepository;

    private Movie inception;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();

        inception = movieRepository.save(
                Movie.builder()
                        .title("Inception")
                        .genre("Sci-Fi")
                        .releasedDate(LocalDateTime.of(2010, 7, 16, 0, 0))
                        .build()
        );

        movieRepository.save(
                Movie.builder()
                        .title("Interstellar")
                        .genre("Sci-Fi")
                        .releasedDate(LocalDateTime.of(2014, 11, 7, 0, 0))
                        .build()
        );

        movieRepository.save(
                Movie.builder()
                        .title("Titanic")
                        .genre("Romance")
                        .releasedDate(LocalDateTime.of(1997, 12, 19, 0, 0))
                        .build()
        );
    }

    @Test
    @DisplayName("existsByTitle returns true for a saved title")
    void existsByTitle_shouldReturnTrue() {
        assertTrue(movieRepository.existsByTitle("Inception"));
    }

//    Get Movies By Title

    @Test
    @DisplayName("findByTile returns Movie based on the title")
    void findByTitle_shouldReturnMoviewhenValidTitleisGiven() {

        Optional<Movie>  movieOptional=movieRepository.findByTitle("Inception");

        assertTrue(movieOptional.isPresent());

        assertEquals("Inception",movieOptional.get().getTitle());


    }

    @Test
    @DisplayName("findByTile returns false when the movie title is give as empty")
    void findByTitle_shouldReturnMoviewhenTitleisGivenasEmpty() {

        Optional<Movie>  movieOptional=movieRepository.findByTitle("");

        assertTrue(movieOptional.isEmpty());




    }





    @Test
    @DisplayName("existsByTitle returns false for an unknown title")
    void existsByTitle_shouldReturnFalseForUnknownTitle() {
        assertFalse(movieRepository.existsByTitle("Unknown Movie"));
    }

    @Test
    @DisplayName("existsByTitle is case sensitive")
    void existsByTitle_shouldBeCaseSensitive() {
        assertFalse(movieRepository.existsByTitle("inception"));
    }

    @Test
    @DisplayName("getMoviesByGenre returns every movie for a matching genre")
    void getMoviesByGenre_shouldReturnMatchingMovies() {
        // getMoviesByGenre returns List<Movie>, not Optional<Movie> - the old test
        // assigned it to Optional<Movie>, which does not compile.
        List<Movie> movies = movieRepository.getMoviesByGenre("Sci-Fi");

        assertEquals(2, movies.size());
        assertTrue(movies.stream().anyMatch(m -> m.getTitle().equals("Inception")));
        assertTrue(movies.stream().anyMatch(m -> m.getTitle().equals("Interstellar")));
    }



    @Test
    @DisplayName("getMoviesByGenre returns an empty list when no movie matches")
    void getMoviesByGenre_shouldReturnEmptyListWhenNoMatch() {
        List<Movie> movies = movieRepository.getMoviesByGenre("Horror");

        assertNotNull(movies);
        assertTrue(movies.isEmpty());
    }

    @Test
    @DisplayName("save persists a movie and populates the generated id and created-at timestamp")
    void save_shouldPersistMovieAndPopulateGeneratedFields() {
        Movie saved = movieRepository.save(
                Movie.builder()
                        .title("Dune")
                        .genre("Sci-Fi")
                        .releasedDate(LocalDateTime.of(2021, 10, 22, 0, 0))
                        .build()
        );

        assertNotNull(saved.getMovieId());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    @DisplayName("findById returns the persisted movie")
    void findById_shouldReturnMovie() {
        Optional<Movie> found = movieRepository.findById(inception.getMovieId());

        assertTrue(found.isPresent());
        assertEquals("Inception", found.get().getTitle());
    }

    @Test
    @DisplayName("deleteById removes the movie")
    void deleteById_shouldRemoveMovie() {
        movieRepository.deleteById(inception.getMovieId());

        assertFalse(movieRepository.existsById(inception.getMovieId()));
        assertEquals(2, movieRepository.findAll().size());
    }
}
