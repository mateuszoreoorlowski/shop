package pl.edu.shop.review.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pl.edu.shop.review.dto.CreateReviewRequest;
import pl.edu.shop.review.dto.ReviewResponse;
import pl.edu.shop.review.service.ReviewService;
import pl.edu.shop.security.UserPrincipal;
import pl.edu.shop.user.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final UserService userService;

    @GetMapping("/product/{productId}")
    public List<ReviewResponse> list(@PathVariable Long productId) {
        return reviewService.listForProduct(productId);
    }

    @PostMapping
    public ReviewResponse createReview(Authentication auth, @Valid @RequestBody CreateReviewRequest request) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        return reviewService.createReview(userService.getByEmail(principal.getEmail()), request);
    }
}
