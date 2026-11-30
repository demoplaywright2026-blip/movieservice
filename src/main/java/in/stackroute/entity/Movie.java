package in.stackroute.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
// Entity are used to represent Data

@Entity
@Table(name = "Movies")

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@Builder
public class Movie {

    @Id // to represent movieId as primary Key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "movie_id")
    private Long movieId;
//    @Column(name = "movie_title")

//    @NotBlank(message = "Movie Title cannot ve Left Blank")
//    @Size(min = 2, max = 50, message = "Movie Title should be minimun of 2 characters and max of 50 characters")
    private String title;


//    @NotBlank(message = "Movie Genre cannot ve Left Blank")
//    @Size(min = 2, max = 50, message = "Movie Genre should be minimun of 2 characters and max of 50 characters")

    private String genre;

//    @FutureOrPresent(message = "Released date should be a Present or Future Date")
    private LocalDateTime releasedDate;

    @CreationTimestamp
    private Instant createdAt;  // store when the record was created in a Table


//    public Movie(String title, String genre, LocalDateTime releaseDate) {
//        this.movieId = movieId;
//        this.title = title;
//        this.genre = genre;
//        this.releaseDate = releaseDate;
//    }

    public Movie(String title, String genre) {
        this.title = title;
        this.genre = genre;

    }


    public Movie(Long movieId, String title, String genre, LocalDateTime releaseDate) {
        this.movieId = movieId;
        this.title = title;
        this.genre = genre;
        this.releasedDate = releaseDate;
    }

//    public Long getMovieId() {
//        return movieId;
//    }
//
//    public String getTitle() {
//        return title;
//    }
//
//    public String getGenre() {
//        return genre;
//    }
//
//    public LocalDateTime getReleaseDate() {
//        return releaseDate;
//    }

}
