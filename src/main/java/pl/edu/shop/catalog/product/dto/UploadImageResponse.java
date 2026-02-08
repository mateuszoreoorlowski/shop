package pl.edu.shop.catalog.product.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UploadImageResponse {
    private Long imageId;
    private String path;
}
