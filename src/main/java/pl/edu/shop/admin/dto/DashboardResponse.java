package pl.edu.shop.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class DashboardResponse {
    private long ordersLast30Days;
    private List<SalesPoint> revenueLast30Days;
    private List<TopProductResponse> topProductsLast30Days;
}
