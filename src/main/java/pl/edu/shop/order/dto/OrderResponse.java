package pl.edu.shop.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import pl.edu.shop.order.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private OrderStatus status;
    private BigDecimal total;
    private BigDecimal discount;
    private BigDecimal finalTotal;
    private Instant createdAt;
    private String fullName;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String postalCode;
    private String country;
    private List<Item> items;

    @Data
    @AllArgsConstructor
    public static class Item {
        private Long productId;
        private String name;
        private BigDecimal price;
        private int quantity;
    }
}
