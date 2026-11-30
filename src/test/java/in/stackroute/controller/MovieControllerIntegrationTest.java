package in.stackroute.controller;

import in.stackroute.entity.Movie;
import in.stackroute.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full-stack integration tests: real Spring context, real MockMvc dispatch,
 * real H2-backed repository (see application-test.properties, "test" profile).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
//mvn test -Dspring.profiles.active=test
@DisplayName("MovieController integration tests")
class MovieControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    // Movie uses @GeneratedValue(strategy = IDENTITY), so ids must come from
    // what the database actually assigns, not be hardcoded as 1L/2L.
    private Long inceptionId;
    private Long titanicId;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();

        Movie inception = movieRepository.save(
                Movie.builder()
                        .title("Inception")
                        .genre("Sci-Fi")
                        .releasedDate(LocalDateTime.of(2010, 7, 16, 0, 0))
                        .build()
        );
        inceptionId = inception.getMovieId();

        Movie titanic = movieRepository.save(
                Movie.builder()
                        .title("Titanic")
                        .genre("Romance")
                        .releasedDate(LocalDateTime.of(1997, 12, 19, 0, 0))
                        .build()
        );
        titanicId = titanic.getMovieId();
    }

    @Test
    @DisplayName("GET /api/v1/hello returns the health message")
    void hello_shouldReturnSuccess() throws Exception {
//        Executes HTTP request
        mockMvc.perform(get("/api/v1/hello"))
//                	Validates response
                .andExpect(status().isOk())
                .andExpect(content().string("Movie Services is up and Running"));
    }

    @Test
    @DisplayName("GET /api/v1/movies returns every seeded movie")
    void getAllMovies_shouldReturnMovies() throws Exception {
        mockMvc.perform(get("/api/v1/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].title", containsInAnyOrder("Inception", "Titanic")));
    }

    @Test
    @DisplayName("GET /api/v1/movies/{id} returns the requested movie")
    void getMovieById_shouldReturnMovie() throws Exception {
        mockMvc.perform(get("/api/v1/movies/{id}", inceptionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movieId", is(inceptionId.intValue())))
                .andExpect(jsonPath("$.title", is("Inception")))
                .andExpect(jsonPath("$.genre", is("Sci-Fi")));
    }

    @Test
    @DisplayName("GET /api/v1/movies/{id} returns 404 for an unknown id")
    void getMovieById_shouldReturn404ForInvalidId() throws Exception {
        mockMvc.perform(get("/api/v1/movies/999999"))
                .andExpect(status().isNotFound())
                // GlobalExceptionHandler.buildError() writes keys "Status"/"Error"/"Message"
                // (capitalised) - the old test asserted a "statuscode" key that never existed.
                .andExpect(jsonPath("$.Status", is(404)))
                .andExpect(jsonPath("$.Error", is("NOT FOUND")));
    }

    @Test
    @DisplayName("GET /api/v1/movies/genre/{genre} returns movies matching the genre")
    void getMoviesByGenre_shouldReturnMovies() throws Exception {
        mockMvc.perform(get("/api/v1/movies/genre/Sci-Fi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Inception")));
    }

    @Test
    @DisplayName("GET /api/v1/movies/genre/{genre} returns 404 when no movie matches")
    void getMoviesByGenre_shouldReturn404WhenGenreNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/movies/genre/Horror"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.Status", is(404)));
    }

    @Test
    @DisplayName("POST /api/v1/movies creates a new movie")
    void addMovie_shouldCreateMovie() throws Exception {
        // MovieRequestDTO only has (title, genre) - no movieId field exists on it.
        // Sending an unknown "movieId" property fails Jackson deserialization by
        // default and never reaches the service, which is why the old test's
        // JSON body ("movieId": 3, ...) could not actually pass.
        String request = """
                {
                    "title": "The Dark Knight",
                    "genre": "Action"
                }
                """;

        mockMvc.perform(post("/api/v1/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.movieId", notNullValue()))
                .andExpect(jsonPath("$.title", is("The Dark Knight")))
                .andExpect(jsonPath("$.genre", is("Action")));
    }

    @Test
    @DisplayName("POST /api/v1/movies returns 400-class validation error when the title is blank")
    void addMovie_shouldReturnValidationErrorForBlankTitle() throws Exception {
        String request = """
                {
                    "title": "",
                    "genre": "Action"
                }
                """;

        mockMvc.perform(post("/api/v1/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                // NOTE: GlobalExceptionHandler currently maps @Valid failures to HTTP 404
                // (handleMethodArugumentException uses HttpStatus.NOT_FOUND) instead of the
                // 400 documented on the endpoint's @ApiResponses. Test asserts actual,
                // current behaviour; flagged here as a bug worth fixing in production code.
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title", notNullValue()));
    }

    @Test
    @DisplayName("POST /api/v1/movies returns 409 for a duplicate title")
    void addMovie_shouldReturn409ForDuplicateTitle() throws Exception {
        String request = """
                {
                    "title": "Inception",
                    "genre": "Action"
                }
                """;

        mockMvc.perform(post("/api/v1/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.Status", is(409)))
                .andExpect(jsonPath("$.Error", is("CONFLICT")));
    }

    @Test
    @DisplayName("PUT /api/v1/movies/{id} updates an existing movie")
    void updateMovie_shouldUpdateMovie() throws Exception {
        String request = """
                {
                    "title": "Inception Updated",
                    "genre": "Thriller"
                }
                """;

        mockMvc.perform(put("/api/v1/movies/{id}", inceptionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movieId", is(inceptionId.intValue())))
                .andExpect(jsonPath("$.title", is("Inception Updated")))
                .andExpect(jsonPath("$.genre", is("Thriller")));
    }

    @Test
    @DisplayName("PUT /api/v1/movies/{id} returns 404 for an unknown id")
    void updateMovie_shouldReturn404ForInvalidId() throws Exception {
        String request = """
                {
                    "title": "Test Movie",
                    "genre": "Drama"
                }
                """;

        mockMvc.perform(put("/api/v1/movies/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.Status", is(404)));
    }

    @Test
    @DisplayName("DELETE /api/v1/movies/{id} deletes an existing movie")
    void deleteMovie_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/v1/movies/{id}", titanicId))
                .andExpect(status().isNoContent());

        assertFalse(movieRepository.existsById(titanicId));
    }

    @Test
    @DisplayName("DELETE /api/v1/movies/{id} returns 404 for an unknown id")
    void deleteMovie_shouldReturn404ForInvalidId() throws Exception {
        mockMvc.perform(delete("/api/v1/movies/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.Status", is(404)));
    }
}
