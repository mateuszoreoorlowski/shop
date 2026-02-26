package pl.edu.shop.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class SalesPoint {
    private LocalDate day;
    private BigDecimal revenue;
}
