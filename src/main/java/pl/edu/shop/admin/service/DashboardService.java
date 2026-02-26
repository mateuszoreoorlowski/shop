package pl.edu.shop.admin.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.shop.admin.dto.DashboardResponse;
import pl.edu.shop.admin.dto.SalesPoint;
import pl.edu.shop.admin.dto.TopProductResponse;
import pl.edu.shop.admin.repository.DashboardRepositoryImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DashboardRepositoryImpl dashboardRepository;

    public DashboardResponse getDashboardData() {
        long orders = dashboardRepository.ordersLast30Days();

        List<SalesPoint> revenue = dashboardRepository.revenueLast30Days().stream().map(r -> {
            LocalDate day = ((java.sql.Date) r[0]).toLocalDate();
            BigDecimal rev = (BigDecimal) r[1];
            return new SalesPoint(day, rev);
        }).toList();

        List<TopProductResponse> top = dashboardRepository.topProductsLast30Days().stream().map(r -> {
            Long pid = ((Number) r[0]).longValue();
            String name = (String) r[1];
            long qty = ((Number) r[2]).longValue();
            return new TopProductResponse(pid, name, qty);
        }).toList();

        return new DashboardResponse(orders, revenue, top);
    }
}
