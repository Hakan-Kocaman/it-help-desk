package com.hakan.webproject.domain.transfer;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RatingRequest {

    @Min(value = 1)
    @Max(value = 5)
    private int score;

    @Size(max = 500)
    private String comment;
}