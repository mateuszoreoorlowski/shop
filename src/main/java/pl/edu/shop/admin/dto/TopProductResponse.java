package pl.edu.shop.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TopProductResponse {
    private Long productId;
    private String name;
    private long quantity;
}
