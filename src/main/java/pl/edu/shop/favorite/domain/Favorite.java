package pl.edu.shop.favorite.domain;

import jakarta.persistence.*;
import lombok.Data;
import pl.edu.shop.catalog.product.domain.Product;
import pl.edu.shop.user.domain.User;

@Entity
@Table(name = "favorites",
        uniqueConstraints = @UniqueConstraint(name="uq_fav_user_product", columnNames={"user_id","product_id"}))
@Data
public class Favorite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;
}
