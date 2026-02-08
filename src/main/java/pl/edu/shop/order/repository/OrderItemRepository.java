package pl.edu.shop.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.edu.shop.order.domain.OrderItem;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("""
              select count(oi) > 0 from OrderItem oi
              join oi.order o
              where o.user.id = :uid and oi.product.id = :pid
            """)
    boolean userPurchasedProduct(@Param("uid") Long userId, @Param("pid") Long productId);
}
