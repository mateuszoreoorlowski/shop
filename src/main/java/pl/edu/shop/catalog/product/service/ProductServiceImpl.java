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

    public ProductResponse getProduct(Long id) {
        Product product = productRepository.findByIdWithAll(id);
        if (product == null) throw new NotFoundException("Product not found");
        return toResponse(product);
    }

    public ProductResponse createProduct(CreateProductRequest request) {
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setActive(request.getActive() == null || request.getActive());
        product.setCategory(categoryService.getEntity(request.getCategoryId()));
        productRepository.save(product);
        return getProduct(product.getId());
    }

    public ProductResponse updateProduct(Long id, UpdateProductRequest request) {
        Product product = productRepository.findById(id).orElseThrow(() -> new NotFoundException("Product not found"));
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setActive(request.getActive());
        product.setCategory(categoryService.getEntity(request.getCategoryId()));
        productRepository.save(product);
        return getProduct(product.getId());
    }

    public ProductResponse updateStock(Long id, UpdateStockRequest request) {
        Product product = productRepository.findById(id).orElseThrow(() -> new NotFoundException("Product not found"));
        product.setStock(request.getStock());
        productRepository.save(product);
        return getProduct(product.getId());
    }

    public UploadImageResponse uploadImage(Long productId, MultipartFile file) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new NotFoundException("Product not found"));
        String path = storage.store(file);

        ProductImage img = new ProductImage();
        img.setProduct(product);
        img.setPath(path);
        img.setSortOrder(product.getImages().size());
        imageRepository.save(img);

        return new UploadImageResponse(img.getId(), img.getPath());
    }

    public void deleteImage(Long productId, Long imageId) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new NotFoundException("Product not found"));
        ProductImage img = imageRepository.findById(imageId).orElseThrow(() -> new NotFoundException("Image not found"));
        if (!img.getProduct().getId().equals(product.getId())) throw new NotFoundException("Image not found");
        imageRepository.delete(img);
    }

    private ProductResponse toResponse(Product product) {
        List<String> imgs = product.getImages().stream().map(ProductImage::getPath).toList();
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.isActive(),
                product.getCategory().getId(),
                product.getCategory().getSlug(),
                imgs
        );
    }

}
