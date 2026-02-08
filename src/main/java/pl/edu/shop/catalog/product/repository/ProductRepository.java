package pl.edu.shop.catalog.product.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.edu.shop.catalog.product.domain.Product;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
              select p from Product p
              join fetch p.category c
              left join fetch p.images i
              where p.id = :id
            """)
    Product findByIdWithAll(@Param("id") Long id);

    @Query("""
              select p from Product p
              join p.category c
              where (:q is null or lower(p.name) like lower(concat('%', :q, '%')))
                and (:categorySlug is null or c.slug = :categorySlug)
                and p.active = true
            """)
    Page<Product> search(@Param("q") String q, @Param("categorySlug") String categorySlug, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id in :ids")
    List<Product> findAllByIdForUpdate(@Param("ids") List<Long> ids);
}
