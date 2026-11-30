package in.stackroute.repository;

import in.stackroute.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// Used to Perform DB Operation
//@Repository
public interface MovieRepository extends JpaRepository<Movie,Long> {

     boolean existsByTitle(String title);
     List<Movie> getMoviesByGenre(String genre);

     Optional<Movie> findByTitle(String title);


}
