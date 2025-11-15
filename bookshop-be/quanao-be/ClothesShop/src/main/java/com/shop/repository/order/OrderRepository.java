package com.shop.repository.order;

import com.shop.entity.Order;
import com.shop.entity.User;
import com.shop.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Dùng cho API "Lịch sử đơn hàng"
    List<Order> findByUserOrderByOrderDateDesc(User user);

    // Dùng cho Admin xem tất cả đơn hàng
    List<Order> findAllByOrderByOrderDateDesc();

    // Tìm đơn hàng của user, lọc theo trạng thái, và hỗ trợ phân trang
    // 1. Dùng @EntityGraph để tải order items (items) cùng lúc với order
    @EntityGraph(attributePaths = {"items"})
    Page<Order> findByUserAndStatusOrderByOrderDateDesc(User user, OrderStatus status, Pageable pageable);

    // Tìm đơn hàng của user, chỉ phân trang (nếu status = ALL)
    @EntityGraph(attributePaths = {"items"})
    Page<Order> findByUserOrderByOrderDateDesc(User user, Pageable pageable);


    @Query("SELECT FUNCTION('DATE', o.deliveryDate) as date, SUM(o.totalPrice) as totalRevenue " +
            "FROM Order o " +
            "WHERE o.status = 'DELIVERED' AND o.deliveryDate >= :startDate " + // Lọc theo status VÀ deliveryDate
            "GROUP BY FUNCTION('DATE', o.deliveryDate) " +
            "ORDER BY date")
    List<Object[]> getDailyRevenue(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT oi.productId, oi.productName, SUM(oi.quantity) as totalSold " +
            "FROM OrderItem oi JOIN Order o ON oi.order.id = o.id " +
            "WHERE o.status != 'CANCELLED' " + // Không tính đơn hàng đã hủy
            "GROUP BY oi.productId, oi.productName " +
            "ORDER BY totalSold DESC")
    List<Object[]> findTopSellingProducts(Pageable pageable);
}