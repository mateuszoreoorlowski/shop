package pl.edu.shop.catalog.product.service;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import pl.edu.shop.catalog.product.dto.*;

public interface ProductService {
        Page<ProductListItemResponse> search(String q, String categorySlug, int page, int size, String sort);

        ProductResponse getProduct(Long id);

        ProductResponse createProduct(CreateProductRequest request);

        ProductResponse updateProduct(Long id, UpdateProductRequest request);

        ProductResponse updateStock(Long id, UpdateStockRequest request);

        UploadImageResponse uploadImage(Long productId, MultipartFile file);

        void deleteImage(Long productId, Long imageId);
}
