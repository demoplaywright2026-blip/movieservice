package in.stackroute.service;

import in.stackroute.dto.MovieRequestDTO;
import in.stackroute.dto.MovieResponseDTO;
import in.stackroute.entity.Movie;
import in.stackroute.exception.MovieAlreadyExistException;
import in.stackroute.exception.MovieNotFoundException;
import in.stackroute.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Pure unit tests for {@link MovieServiceImpl}.
 * <p>
 * The repository is mocked so these tests exercise only the service's
 * business logic (existence checks, mapping, exception translation) and
 * never touch a database. Repository/HTTP concerns are covered separately
 * by {@code MovieRepositoryTest} and {@code MovieControllerIntegrationTest}.
 */
@DisplayName("MovieServiceImpl unit tests")
//Integrates Mockito with JUnit 5
@ExtendWith(MockitoExtension.class)
class MovieServiceImplTest {

//    Creates a mock object
    @Mock
    private MovieRepository movieRepository;
//Injects mocks into the tested class
    @InjectMocks
    private MovieServiceImpl movieService;

    private Movie movie1;
    private Movie movie2;
    private MovieRequestDTO requestDTO1;
    private MovieRequestDTO requestDTO2;

    @BeforeEach
    void setUp() {
        movie1 = Movie.builder()
                .movieId(1L)
                .title("Kantara")
                .genre("Action")
                .releasedDate(LocalDateTime.of(2022, 9, 30, 0, 0))
                .build();

        movie2 = Movie.builder()
                .movieId(2L)
                .title("777 Charlie")
                .genre("Adventure")
                .releasedDate(LocalDateTime.of(2022, 6, 10, 0, 0))
                .build();

        // MovieRequestDTO is a record with exactly (title, genre) - no id/director fields exist.
        requestDTO1 = new MovieRequestDTO("Kantara", "Action");
        requestDTO2 = new MovieRequestDTO("777 Charlie", "Adventure");
    }

    @Nested
    @DisplayName("addMovie")
    class AddMovie {

        @Test
        @DisplayName("creates a movie when the title does not already exist")
        void addMovie_shouldCreateMovieSuccessfully() throws MovieAlreadyExistException {

//            Defines mock behaviour
            when(movieRepository.existsByTitle("Kantara"))
//                    	Defines the return value
                    .thenReturn(false);
            when(movieRepository.save(any(Movie.class)))
                    .thenReturn(movie1);

            MovieResponseDTO response = movieService.addMovie(requestDTO1);

            assertNotNull(response);
            assertEquals(1L, response.movieId());
            assertEquals("Kantara", response.title());
            assertEquals("Action", response.genre());


//
//            ArgumentCaptor is a Mockito utility that lets you grab the actual argument a mock was called with,
//                    so you can inspect it after the fact — useful when the return value alone doesn't tell you enough.
//
//            Why you need it: when(...).thenReturn(...) and verify(...) let you check that a method was called and what it returned,
//            but not always the internal state of the object passed in. If the code under test
//            builds or mutates an object before passing it to the mock, you often want to assert on that object's fields
//
//
//            Here's what's happening:
//
//            any(Movie.class) in the stub is a wildcard matcher — it says "match any Movie," but it doesn't let you see which Movie was actually passed.
//            ArgumentCaptor.forClass(Movie.class) creates a captor that can hold onto whatever Movie object gets passed to save(...).
//            movieCaptor.capture() is used inside verify(...) in place of a matcher — it tells Mockito "record the argument here instead of just matching it."
//            movieCaptor.getValue() then gives you that captured object, so you can assert on its internal state.
////
//           The mock's return value (movie1 from the test fixture) doesn't prove the service actually stamped a releasedDate before saving
//— that assertion could pass even if the service forgot to call setReleasedDate. Capturing the argument to save(...)
//            and checking getReleasedDate() != null on it directly verifies the service did that step, rather than just trusting the stubbed return.
//
//            Rule of thumb: use a plain matcher (any(), eq()) when you only care that a call happened with roughly the right shape of argument.
//                    Reach for ArgumentCaptor when you need to assert something specific about the argument's contents after the call.




            ArgumentCaptor<Movie> movieCaptor = ArgumentCaptor.forClass(Movie.class);
            verify(movieRepository).save(movieCaptor.capture());
            assertEquals("Kantara", movieCaptor.getValue().getTitle());
            assertNotNull(movieCaptor.getValue().getReleasedDate(),
                    "service should stamp a released date before saving");

            verify(movieRepository,times(1)).existsByTitle("Kantara");
        }

        @Test
        @DisplayName("maps a second, independent movie correctly")
        void addMovie_shouldCreateSecondMovieIndependently() throws MovieAlreadyExistException {
            when(movieRepository.existsByTitle("777 Charlie")).thenReturn(false);
            when(movieRepository.save(any(Movie.class))).thenReturn(movie2);

            MovieResponseDTO response = movieService.addMovie(requestDTO2);

            assertNotNull(response);
            assertEquals(2L, response.movieId());
            assertEquals("777 Charlie", response.title());
            assertEquals("Adventure", response.genre());
        }

        @Test
        @DisplayName("throws MovieAlreadyExistException when the title already exists")
        void addMovie_shouldThrowExceptionWhenMovieAlreadyExists() {


            when(movieRepository.existsByTitle("Kantara")).thenReturn(true);

            MovieAlreadyExistException ex = assertThrows(
                    MovieAlreadyExistException.class,
                    () -> movieService.addMovie(requestDTO1)
            );

            assertTrue(ex.getMessage().contains("Kantara"));
//            	Verifies method invocation
            verify(movieRepository).existsByTitle("Kantara");
            verify(movieRepository, never()).save(any(Movie.class));
        }
    }

    @Nested
    @DisplayName("getAll")
    class GetAll {

        @Test
        @DisplayName("returns every movie mapped to a response DTO")
        void getAll_shouldReturnAllMovies() {
            when(movieRepository.findAll()).thenReturn(List.of(movie1, movie2));

            List<MovieResponseDTO> result = movieService.getAll();

            assertEquals(2, result.size());
            assertEquals("Kantara", result.get(0).title());
            assertEquals("777 Charlie", result.get(1).title());
            verify(movieRepository).findAll();
        }

        @Test
        @DisplayName("returns an empty list when no movies exist")
        void getAll_shouldReturnEmptyListWhenNoMoviesExist() {
            when(movieRepository.findAll()).thenReturn(List.of());

            List<MovieResponseDTO> result = movieService.getAll();

            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(movieRepository).findAll();
        }
    }

    @Nested
    @DisplayName("getMovieById")
    class GetMovieById {

        @Test
        @DisplayName("returns the movie when the id exists")
        void getMovieById_shouldReturnMovie() throws MovieNotFoundException {
            when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));

            MovieResponseDTO result = movieService.getMovieById(1L);

            assertNotNull(result);
            assertEquals(1L, result.movieId());
            assertEquals("Kantara", result.title());
            verify(movieRepository).findById(1L);
        }

        @Test
        @DisplayName("throws MovieNotFoundException when the id does not exist")
        void getMovieById_shouldThrowExceptionWhenMovieNotFound() {
            when(movieRepository.findById(100L)).thenReturn(Optional.empty());

            assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(100L));
            verify(movieRepository).findById(100L);
        }
    }

    @Nested
    @DisplayName("getMovieByGenre")
    class GetMovieByGenre {

        @Test
        @DisplayName("returns movies matching the genre")
        void getMovieByGenre_shouldReturnMatchingMovies() throws MovieNotFoundException {
            when(movieRepository.getMoviesByGenre("Action")).thenReturn(List.of(movie1));

            List<MovieResponseDTO> result = movieService.getMovieByGenre("Action");

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("Action", result.get(0).genre());
            verify(movieRepository).getMoviesByGenre("Action");
        }

        @Test
        @DisplayName("throws MovieNotFoundException when no movie matches the genre")
        void getMovieByGenre_shouldThrowExceptionWhenNoMovieFound() {
            when(movieRepository.getMoviesByGenre("Horror")).thenReturn(List.of());

            assertThrows(MovieNotFoundException.class, () -> movieService.getMovieByGenre("Horror"));
            verify(movieRepository).getMoviesByGenre("Horror");
        }
    }

//    fineMovieByTitle(String title)


    @Nested
    @DisplayName("getMovieByTitle")
    class GetMovieByTitle {

        @Test
        @DisplayName("returns movies matching the title")
        void getMovieByGenre_shouldReturnMatchingMovies() throws MovieNotFoundException {
            when(movieRepository.findByTitle("Kantara")).thenReturn(Optional.ofNullable(movie1));

            MovieResponseDTO result = movieService.getMovieByTitle("Kantara");

            assertNotNull(result);
            assertEquals("Kantara", result.title());
            verify(movieRepository).findByTitle("Kantara");
        }
    }







    @Nested
    @DisplayName("updateMovie")
    class UpdateMovie {

        @Test
        @DisplayName("updates title and genre when the movie exists")
        void updateMovie_shouldUpdateMovie() throws MovieNotFoundException {
            MovieRequestDTO updateRequest = new MovieRequestDTO("KGF: Chapter 2", "Action Thriller");

            when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));
            when(movieRepository.save(any(Movie.class))).thenAnswer(invocation -> invocation.getArgument(0));

            MovieResponseDTO result = movieService.updateMovie(1L, updateRequest);

            assertNotNull(result);
            assertEquals(1L, result.movieId());
            assertEquals("KGF: Chapter 2", result.title());
            assertEquals("Action Thriller", result.genre());

            verify(movieRepository).findById(1L);
            verify(movieRepository).save(movie1);
        }

        @Test
        @DisplayName("throws MovieNotFoundException when updating a movie that does not exist")
        void updateMovie_shouldThrowExceptionWhenMovieNotFound() {
            when(movieRepository.findById(100L)).thenReturn(Optional.empty());

            MovieRequestDTO updateRequest = new MovieRequestDTO("Test Movie", "Drama");

            assertThrows(MovieNotFoundException.class,
                    () -> movieService.updateMovie(100L, updateRequest));
//never() is used with verify() to ensure that a particular method was never called during the execution of a test.
            verify(movieRepository, never()).save(any(Movie.class));
        }
    }

    @Nested
    @DisplayName("deleteMovie")
    class DeleteMovie {

        @Test
        @DisplayName("deletes the movie by id when it exists")
        void deleteMovie_shouldDeleteMovie() throws MovieNotFoundException {
            when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));
            // MovieServiceImpl deletes via deleteById(movie.getMovieId()), not delete(entity).
            doNothing().when(movieRepository).deleteById(1L);

            movieService.deleteMovie(1L);

            verify(movieRepository).findById(1L);
            verify(movieRepository).deleteById(1L);
        }

        @Test
        @DisplayName("throws MovieNotFoundException when deleting a movie that does not exist")
        void deleteMovie_shouldThrowExceptionWhenMovieNotFound() {
            when(movieRepository.findById(100L)).thenReturn(Optional.empty());

            assertThrows(MovieNotFoundException.class, () -> movieService.deleteMovie(100L));

            verify(movieRepository, never()).deleteById(anyLong());
        }
    }
}
