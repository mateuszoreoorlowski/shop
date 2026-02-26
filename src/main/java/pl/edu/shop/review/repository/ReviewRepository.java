package pl.edu.shop.review.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.edu.shop.review.domain.Review;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    Optional<Review> findByUserIdAndProductId(Long userId, Long productId);

    @Query("""
              select r from Review r
              join fetch r.user u
              where r.product.id = :pid
              order by r.createdAt desc
            """)
    List<Review> findAllForProduct(@Param("pid") Long productId);
}
