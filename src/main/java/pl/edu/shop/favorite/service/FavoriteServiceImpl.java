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

    private final FavoriteRepository favRepo;
    private final ProductRepository productRepo;

    public void add(User user, Long productId) {
        if (favRepo.findByUser_IdAndProduct_Id(user.getId(), productId).isPresent()) return;
        Product p = productRepo.findById(productId).orElseThrow(() -> new NotFoundException("Product not found"));
        Favorite f = new Favorite();
        f.setUser(user);
        f.setProduct(p);
        favRepo.save(f);
    }

    public void remove(User user, Long productId) {
        favRepo.findByUser_IdAndProduct_Id(user.getId(), productId).ifPresent(favRepo::delete);
    }

    public List<FavoriteItemResponse> list(User user) {
        return favRepo.findAllForUser(user.getId()).stream().map(f -> {
            var p = f.getProduct();
            String main = p.getImages().isEmpty() ? null : p.getImages().get(0).getPath();
            return new FavoriteItemResponse(p.getId(), p.getName(), main);
        }).toList();
    }

}
