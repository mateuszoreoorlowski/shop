package pl.edu.shop.catalog.product.service;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import pl.edu.shop.catalog.product.dto.*;

public interface ProductService {
        Page<ProductListItemResponse> search(String q, String categorySlug, int page, int size, String sort);

        ProductResponse get(Long id);

        ProductResponse create(CreateProductRequest req);

        ProductResponse update(Long id, UpdateProductRequest req);

        ProductResponse updateStock(Long id, UpdateStockRequest req);

        UploadImageResponse uploadImage(Long productId, MultipartFile file);

        void deleteImage(Long productId, Long imageId);
}
