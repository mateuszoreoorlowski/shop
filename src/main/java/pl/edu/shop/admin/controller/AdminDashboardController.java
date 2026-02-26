package pl.edu.shop.admin.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.edu.shop.admin.dto.DashboardResponse;
import pl.edu.shop.admin.service.DashboardService;

@RestController
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final DashboardService service;

    @GetMapping
    public DashboardResponse get() {
        return service.getDashboardData();
    }
}
