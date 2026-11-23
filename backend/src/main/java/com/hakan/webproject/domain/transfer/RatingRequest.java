package com.hakan.webproject.domain.transfer;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RatingRequest {
    private int score;
    private String comment;
}
