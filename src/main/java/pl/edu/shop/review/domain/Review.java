package pl.edu.shop.review.domain;

import jakarta.persistence.*;
import lombok.Data;
import pl.edu.shop.catalog.product.domain.Product;
import pl.edu.shop.user.domain.User;

import java.time.Instant;

@Entity
@Table(name="reviews",
        uniqueConstraints = @UniqueConstraint(name="uq_review_user_product", columnNames={"user_id","product_id"}))
@Data
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name="user_id")
    private User user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name="product_id")
    private Product product;

    @Column(nullable = false)
    private int rating; // 1-5

    @Column(columnDefinition = "text")
    private String text;

    @Column(name="created_at", nullable = false)
    private Instant createdAt;
}
