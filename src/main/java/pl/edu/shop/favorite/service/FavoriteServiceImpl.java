package pl.edu.shop.favorite.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.shop.catalog.product.domain.Product;
import pl.edu.shop.catalog.product.repository.ProductRepository;
import pl.edu.shop.exception.NotFoundException;
import pl.edu.shop.favorite.domain.Favorite;
import pl.edu.shop.favorite.dto.FavoriteItemResponse;
import pl.edu.shop.favorite.repository.FavoriteRepository;
import pl.edu.shop.user.domain.User;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final ProductRepository productRepository;

    public void addProductToFavorite(User user, Long productId) {
        if (favoriteRepository.findByUserIdAndProductId(user.getId(), productId).isPresent()) return;
        Product product = productRepository.findById(productId).orElseThrow(() -> new NotFoundException("Product not found"));
        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setProduct(product);
        favoriteRepository.save(favorite);
    }

    public void removeProductToFavorite(User user, Long productId) {
        favoriteRepository.findByUserIdAndProductId(user.getId(), productId).ifPresent(favoriteRepository::delete);
    }

    public List<FavoriteItemResponse> list(User user) {
        return favoriteRepository.findAllForUser(user.getId()).stream().map(favorite -> {
            Product product = favorite.getProduct();
            String main = product.getImages().isEmpty() ? null : product.getImages().get(0).getPath();
            return new FavoriteItemResponse(product.getId(), product.getName(), main);
        }).toList();
    }

}
