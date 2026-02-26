package pl.edu.shop.order.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.edu.shop.order.dto.OrderListItemResponse;
import pl.edu.shop.order.dto.OrderResponse;
import pl.edu.shop.order.dto.UpdateOrderStatusRequest;
import pl.edu.shop.order.service.OrderService;

import java.util.List;

@RestController
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping
    public List<OrderListItemResponse> list() {
        return orderService.adminList();
    }

    @PatchMapping("/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest request) {
        return orderService.adminUpdateStatus(id, request.getStatus());
    }
}
