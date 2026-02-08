package pl.edu.shop.favorite.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.edu.shop.favorite.domain.Favorite;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    Optional<Favorite> findByUser_IdAndProduct_Id(Long userId, Long productId);

    @Query("""
              select f from Favorite f
              join fetch f.product p
              left join fetch p.images i
              where f.user.id = :uid
            """)
    List<Favorite> findAllForUser(@Param("uid") Long userId);
}
