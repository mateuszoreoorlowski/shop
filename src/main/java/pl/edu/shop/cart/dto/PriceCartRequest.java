package pl.edu.shop.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class PriceCartRequest {
    @NotNull
    private List<Item> items;
    private String couponCode;

    @Data
    public static class Item {
        @NotNull
        private Long productId;

        @Min(1)
        private int quantity;
    }
}
