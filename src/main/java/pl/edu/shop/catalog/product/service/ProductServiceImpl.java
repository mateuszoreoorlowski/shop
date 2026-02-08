package pl.edu.shop.catalog.product.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pl.edu.shop.catalog.category.service.CategoryService;
import pl.edu.shop.catalog.product.domain.Product;
import pl.edu.shop.catalog.product.domain.ProductImage;
import pl.edu.shop.catalog.product.dto.*;
import pl.edu.shop.catalog.product.repository.ProductImageRepository;
import pl.edu.shop.catalog.product.repository.ProductRepository;
import pl.edu.shop.exception.NotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService{

    private final ProductRepository productRepository;
    private final ProductImageRepository imageRepository;
    private final CategoryService categoryService;
    private final ImageStorageService storage;

    public Page<ProductListItemResponse> search(String q, String categorySlug, int page, int size, String sort) {
        Sort s = Sort.by("id").descending();
        if ("priceAsc".equals(sort)) s = Sort.by("price").ascending();
        if ("priceDesc".equals(sort)) s = Sort.by("price").descending();
        if ("nameAsc".equals(sort)) s = Sort.by("name").ascending();
        if ("nameDesc".equals(sort)) s = Sort.by("name").descending();

        Pageable pageable = PageRequest.of(page, size, s);
        return productRepository.search(q, categorySlug, pageable).map(p -> {
            String main = p.getImages().isEmpty() ? null : p.getImages().get(0).getPath();
            return new ProductListItemResponse(p.getId(), p.getName(), p.getPrice(), p.getStock(), p.getCategory().getSlug(), main);
        });
    }

    public ProductResponse get(Long id) {
        Product p = productRepository.findByIdWithAll(id);
        if (p == null) throw new NotFoundException("Product not found");
        return toResponse(p);
    }

    public ProductResponse create(CreateProductRequest req) {
        Product p = new Product();
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        p.setPrice(req.getPrice());
        p.setStock(req.getStock());
        p.setActive(req.getActive() == null || req.getActive());
        p.setCategory(categoryService.getEntity(req.getCategoryId()));
        productRepository.save(p);
        return get(p.getId());
    }

    public ProductResponse update(Long id, UpdateProductRequest req) {
        Product p = productRepository.findById(id).orElseThrow(() -> new NotFoundException("Product not found"));
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        p.setPrice(req.getPrice());
        p.setStock(req.getStock());
        p.setActive(req.getActive());
        p.setCategory(categoryService.getEntity(req.getCategoryId()));
        productRepository.save(p);
        return get(p.getId());
    }

    public ProductResponse updateStock(Long id, UpdateStockRequest req) {
        Product p = productRepository.findById(id).orElseThrow(() -> new NotFoundException("Product not found"));
        p.setStock(req.getStock());
        productRepository.save(p);
        return get(p.getId());
    }

    public UploadImageResponse uploadImage(Long productId, MultipartFile file) {
        Product p = productRepository.findById(productId).orElseThrow(() -> new NotFoundException("Product not found"));
        String path = storage.store(file);

        ProductImage img = new ProductImage();
        img.setProduct(p);
        img.setPath(path);
        img.setSortOrder(p.getImages().size());
        imageRepository.save(img);

        return new UploadImageResponse(img.getId(), img.getPath());
    }

    public void deleteImage(Long productId, Long imageId) {
        Product p = productRepository.findById(productId).orElseThrow(() -> new NotFoundException("Product not found"));
        ProductImage img = imageRepository.findById(imageId).orElseThrow(() -> new NotFoundException("Image not found"));
        if (!img.getProduct().getId().equals(p.getId())) throw new NotFoundException("Image not found");
        imageRepository.delete(img);
    }

    private ProductResponse toResponse(Product p) {
        List<String> imgs = p.getImages().stream().map(ProductImage::getPath).toList();
        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getPrice(),
                p.getStock(),
                p.isActive(),
                p.getCategory().getId(),
                p.getCategory().getSlug(),
                imgs
        );
    }

}
