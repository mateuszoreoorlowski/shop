package pl.edu.shop.review.service;

import pl.edu.shop.review.dto.CreateReviewRequest;
import pl.edu.shop.review.dto.ReviewResponse;
import pl.edu.shop.user.domain.User;

import java.util.List;

public interface ReviewService {

    List<ReviewResponse> listForProduct(Long productId);

    ReviewResponse createReview(User user, CreateReviewRequest req);
}
