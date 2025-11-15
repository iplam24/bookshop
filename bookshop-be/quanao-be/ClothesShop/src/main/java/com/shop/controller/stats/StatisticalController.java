package com.shop.controller.stats;

import com.shop.dto.stats.RevenueByDateDTO;
import com.shop.dto.stats.TopProductDTO;
import com.shop.service.stats.StatisticalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stats") // Endpoint mới
@RequiredArgsConstructor
public class StatisticalController {

    private final StatisticalService statisticalService;

    @GetMapping("/daily-revenue")
    @PreAuthorize("hasRole('ADMIN')") // Chỉ Admin được xem thống kê
    public ResponseEntity<List<RevenueByDateDTO>> getDailyRevenue() {
        return ResponseEntity.ok(statisticalService.getDailyRevenueLast30Days());
    }


    @GetMapping("/top-selling")
    @PreAuthorize("hasRole('ADMIN')") // Chỉ Admin được xem thống kê
    public ResponseEntity<List<TopProductDTO>> getTopSelling(
            @RequestParam(defaultValue = "5") int limit
    ) {
        return ResponseEntity.ok(statisticalService.getTopSellingProducts(limit));
    }
}