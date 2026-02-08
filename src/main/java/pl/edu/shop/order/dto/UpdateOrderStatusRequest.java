package pl.edu.shop.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import pl.edu.shop.order.domain.OrderStatus;

@Data
public class UpdateOrderStatusRequest {
    @NotNull
    private OrderStatus status;
}
