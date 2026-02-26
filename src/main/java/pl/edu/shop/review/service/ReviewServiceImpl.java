package pl.edu.shop.review.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.shop.catalog.product.domain.Product;
import pl.edu.shop.catalog.product.repository.ProductRepository;
import pl.edu.shop.exception.BadRequestException;
import pl.edu.shop.exception.ConflictException;
import pl.edu.shop.exception.NotFoundException;
import pl.edu.shop.order.service.OrderService;
import pl.edu.shop.review.domain.Review;
import pl.edu.shop.review.dto.CreateReviewRequest;
import pl.edu.shop.review.dto.ReviewResponse;
import pl.edu.shop.review.repository.ReviewRepository;
import pl.edu.shop.user.domain.User;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final OrderService orderService;
    private final Clock clock;

    public List<ReviewResponse> listForProduct(Long productId) {
        return reviewRepository.findAllForProduct(productId).stream()
                .map(r -> new ReviewResponse(r.getId(), r.getProduct().getId(), r.getUser().getEmail(), r.getRating(), r.getText(), r.getCreatedAt()))
                .toList();
    }

    public ReviewResponse createReview(User user, CreateReviewRequest request) {
        Product product = productRepository.findById(request.getProductId()).orElseThrow(() -> new NotFoundException("Product not found"));

        if (!orderService.userPurchasedProduct(user.getId(), product.getId())) {
            throw new BadRequestException("You can review only purchased products");
        }

        if (reviewRepository.findByUserIdAndProductId(user.getId(), product.getId()).isPresent()) {
            throw new ConflictException("You already reviewed this product");
        }

        Review review = new Review();
        review.setUser(user);
        review.setProduct(product);
        review.setRating(request.getRating());
        review.setText(request.getText());
        review.setCreatedAt(Instant.now(clock));
        reviewRepository.save(review);

        return new ReviewResponse(review.getId(), product.getId(), user.getEmail(), review.getRating(), review.getText(), review.getCreatedAt());
    }

}
