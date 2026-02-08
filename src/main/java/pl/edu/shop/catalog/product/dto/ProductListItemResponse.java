package pl.edu.shop.catalog.product.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ProductListItemResponse {
    private Long id;
    private String name;
    private BigDecimal price;
    private int stock;
    private String categorySlug;
    private String mainImage;
}
