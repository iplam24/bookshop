package com.shop.service.order;

import com.shop.dto.order.CheckoutRequestDTO;
import com.shop.dto.order.OrderResponseDTO;
import com.shop.dto.response.PageResponseDTO;
import com.shop.enums.OrderStatus;
import com.shop.enums.PaymentStatus;

import java.util.List;

public interface OrderService {

    /**
     * Xử lý checkout và tạo đơn hàng mới.
     */
    OrderResponseDTO createOrder(CheckoutRequestDTO requestDTO);

    /**
     * LẤY LỊCH SỬ ĐƠN HÀNG CÓ PHÂN TRANG VÀ LỌC (Hàm duy nhất)
     */
    PageResponseDTO<OrderResponseDTO> getOrderHistoryForCurrentUser(
            int page,
            int size,
            String status
    );

    /**
     * [Admin] Lấy tất cả đơn hàng của mọi người dùng (Hàm này vẫn trả về List).
     */
    List<OrderResponseDTO> getAllOrders();

    /**
     * [Admin] Cập nhật trạng thái của một đơn hàng.
     */
    OrderResponseDTO updateOrderStatus(Long orderId, OrderStatus status);

    /**
     * [Admin/User] Hủy đơn hàng.
     */
    OrderResponseDTO cancelOrder(Long orderId);

    /**
     * [Admin] Xác nhận thanh toán từ VNPay.
     */
    void confirmPayment(Long orderId, PaymentStatus status);

    OrderResponseDTO confirmDelivery(Long orderId);
}