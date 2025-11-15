package com.shop.service.stats;

import com.shop.dto.stats.RevenueByDateDTO;
import com.shop.dto.stats.TopProductDTO;

import java.math.BigDecimal;
import java.util.List;

public interface StatisticalService {
    List<RevenueByDateDTO> getDailyRevenueLast30Days();
    List<TopProductDTO> getTopSellingProducts(int limit);
}