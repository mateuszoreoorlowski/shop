package pl.edu.shop.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.edu.shop.order.domain.Order;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
              select o from Order o
              where o.user.id = :uid
              order by o.createdAt desc
            """)
    List<Order> findAllForUser(@Param("uid") Long userId);

    @Query("""
              select o from Order o
              join fetch o.items i
              join fetch i.product p
              where o.id = :id and o.user.id = :uid
            """)
    Optional<Order> findByIdForUserWithItems(@Param("id") Long id, @Param("uid") Long userId);

    @Query("""
              select o from Order o
              join fetch o.items i
              join fetch i.product p
              where o.id = :id
            """)
    Optional<Order> findByIdWithItems(@Param("id") Long id);
}
