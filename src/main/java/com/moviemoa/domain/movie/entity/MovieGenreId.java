package com.moviemoa.domain.movie.entity;

import java.io.Serializable;
import lombok.*;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class MovieGenreId implements Serializable {
    private Long movie;
    private Long genre;
}
