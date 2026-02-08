package pl.edu.shop.catalog.product.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class UpdateStockRequest {

    @Min(0)
    private int stock;
}
