package pl.edu.shop.review.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class ReviewResponse {
    private Long id;
    private Long productId;
    private String userEmail;
    private int rating;
    private String text;
    private Instant createdAt;
}
