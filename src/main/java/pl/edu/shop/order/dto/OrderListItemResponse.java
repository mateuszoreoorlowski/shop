package pl.edu.shop.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import pl.edu.shop.order.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@AllArgsConstructor
public class OrderListItemResponse {
    private Long id;
    private OrderStatus status;
    private BigDecimal finalTotal;
    private Instant createdAt;
}
