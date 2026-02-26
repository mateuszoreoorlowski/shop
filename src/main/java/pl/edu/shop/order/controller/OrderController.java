package pl.edu.shop.order.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pl.edu.shop.order.dto.CreateOrderRequest;
import pl.edu.shop.order.dto.OrderListItemResponse;
import pl.edu.shop.order.dto.OrderResponse;
import pl.edu.shop.order.service.OrderService;
import pl.edu.shop.security.UserPrincipal;
import pl.edu.shop.user.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    @PostMapping
    public OrderResponse createOrder(Authentication auth, @Valid @RequestBody CreateOrderRequest request) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        return orderService.createOrder(userService.getByEmail(principal.getEmail()), request);
    }

    @GetMapping
    public List<OrderListItemResponse> list(Authentication auth) {
        UserPrincipal p = (UserPrincipal) auth.getPrincipal();
        return orderService.listForUser(p.getId());
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(Authentication auth, @PathVariable Long id) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        return orderService.getForUser(principal.getId(), id);
    }
}
