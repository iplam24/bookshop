package com.shop.service.order;

import com.shop.dto.order.CheckoutRequestDTO;
import com.shop.dto.order.OrderResponseDTO;
import com.shop.dto.response.PageResponseDTO;
import com.shop.entity.*;
import com.shop.enums.OrderStatus;
import com.shop.enums.PaymentMethod;
import com.shop.enums.PaymentStatus;
import com.shop.exception.ResourceNotFoundException;
import com.shop.mapper.order.OrderMapper;

import com.shop.repository.address.AddressRepository;
import com.shop.repository.cart.CartRepository;
import com.shop.repository.order.OrderRepository;
import com.shop.repository.product.ProductRepository;
import com.shop.repository.product.ProductVariantRepository;
import com.shop.repository.user.UserRepository;
import com.shop.service.order.OrderService;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // <-- RẤT QUAN TRỌNG

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;
    private final ProductVariantRepository productVariantRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<OrderResponseDTO> getOrderHistoryForCurrentUser(
            int page, int size, String status
    ) {
        User currentUser = getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());

        Page<Order> orderPage;

        // Logic lọc theo trạng thái
        if (status != null && !status.isEmpty()) {
            try {
                OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
                // Dùng hàm có lọc status (bạn cần đảm bảo OrderRepository có hàm này)
                orderPage = orderRepository.findByUserAndStatusOrderByOrderDateDesc(
                        currentUser, orderStatus, pageable
                );
            } catch (IllegalArgumentException e) {
                // Nếu status gửi lên không hợp lệ, trả về tất cả
                orderPage = orderRepository.findByUserOrderByOrderDateDesc(currentUser, pageable);
            }
        } else {
            // Lấy tất cả (không lọc status)
            orderPage = orderRepository.findByUserOrderByOrderDateDesc(currentUser, pageable);
        }

        // Map Entity Page sang DTO PageResponseDTO
        List<OrderResponseDTO> dtoList = orderMapper.toDTOList(orderPage.getContent());

        return new PageResponseDTO<>(
                dtoList,
                orderPage.getTotalPages(),
                orderPage.getTotalElements(),
                orderPage.getNumber() + 1, // Trả về 1-indexed
                orderPage.getSize()
        );
    }

    @Override
    @Transactional // Rất quan trọng
    public OrderResponseDTO createOrder(CheckoutRequestDTO requestDTO) {
        // 1. Lấy thông tin User và Giỏ hàng
        User currentUser = getCurrentUser();
        Cart cart = cartRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giỏ hàng."));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Giỏ hàng của bạn đang rỗng.");
        }

        // 2. Lấy địa chỉ giao hàng
        Address shippingAddress = addressRepository.findById(requestDTO.getAddressId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy địa chỉ."));

        // 3. Kiểm tra bảo mật
        if (!shippingAddress.getUser().getId().equals(currentUser.getId())) {
            throw new SecurityException("Địa chỉ giao hàng không hợp lệ.");
        }
        String formattedAddress = formatAddress(shippingAddress);

        // 4. Tạo đối tượng Order
        Order newOrder = Order.builder()
                .user(currentUser)
                .shippingAddress(formattedAddress)
                .status(OrderStatus.PENDING)
                .totalPrice(BigDecimal.ZERO)
                .paymentMethod(PaymentMethod.valueOf(requestDTO.getPaymentMethod()))
                .paymentStatus(PaymentStatus.UNPAID)
                .build();

        BigDecimal runningTotal = BigDecimal.ZERO;

        // 5. Xử lý từng món hàng
        for (CartItem cartItem : cart.getItems()) {
            // Lấy ID của variant từ giỏ hàng để chuẩn bị khóa
            Long variantId = cartItem.getVariant().getId();

            // 6. KHÓA VARIANT

            ProductVariant lockedVariant = productVariantRepository.findById(variantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại hoặc đã bị xóa."));

            Product product = lockedVariant.getProduct(); // Lấy thông tin sản phẩm cha

            // Kiểm tra tồn kho trên đối tượng ĐÃ KHÓA (lockedVariant)
            if (lockedVariant.getStockQuantity() < cartItem.getQuantity()) {
                throw new RuntimeException("Sản phẩm " + product.getName() +
                        " (" + lockedVariant.getColor() + " - " + lockedVariant.getSize() + ") không đủ tồn kho.");
            }

            // 7. TRỪ TỒN KHO
            lockedVariant.setStockQuantity(lockedVariant.getStockQuantity() - cartItem.getQuantity());
            productVariantRepository.save(lockedVariant); // Lưu lại tồn kho mới

            // 8. Tạo OrderItem
            OrderItem orderItem = OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .color(lockedVariant.getColor()) // Lưu màu
                    .size(lockedVariant.getSize())   // Lưu size
                    .quantity(cartItem.getQuantity())
                    .priceAtPurchase(product.getPrice()) // Giá tại thời điểm mua
                    .build();

            newOrder.addItem(orderItem);

            // 9. Tính tổng tiền

            runningTotal = runningTotal.add(
                    product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()))
            );
        }

        newOrder.setTotalPrice(runningTotal);

        // 10. XÓA GIỎ HÀNG
        cart.getItems().clear();
        cartRepository.save(cart);

        // 11. LƯU ĐƠN HÀNG
        Order savedOrder = orderRepository.save(newOrder);

        return orderMapper.toDTO(savedOrder);
    }



    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAllOrders() {
        // (Sẽ cần kiểm tra Role ADMIN ở bước sau)
        List<Order> orders = orderRepository.findAllByOrderByOrderDateDesc();
        return orderMapper.toDTOList(orders);
    }

    @Override
    @Transactional
    public OrderResponseDTO updateOrderStatus(Long orderId, OrderStatus status) {
        // (Sẽ cần kiểm tra Role ADMIN ở bước sau)
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng."));

        order.setStatus(status);
        // (Nếu status là CANCELLED, bạn nên code logic cộng lại tồn kho ở đây)

        Order updatedOrder = orderRepository.save(order);
        return orderMapper.toDTO(updatedOrder);
    }

    // === HÀM HỖ TRỢ ===

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user: " + username));
    }

    // Chuyển Address Entity thành 1 String
    private String formatAddress(Address address) {
        return String.format("%s, %s, %s, %s",
                address.getStreet(),
                address.getCity(),
                address.getState(),
                address.getCountry());
    }



    @Override
    @Transactional
    public OrderResponseDTO cancelOrder(Long orderId) {
        User currentUser = getCurrentUser();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng."));

        // 1. Kiểm tra quyền: Chỉ chủ đơn hàng mới được hủy
        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new SecurityException("Bạn không có quyền hủy đơn hàng này.");
        }

        // 2. Kiểm tra trạng thái: Chỉ cho hủy khi đang PENDING
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Đơn hàng đã được xử lý hoặc đang giao, không thể hủy.");
        }

        // 3. HOÀN TRẢ TỒN KHO (Logic quan trọng)
        for (OrderItem item : order.getItems()) {
            // Tìm sản phẩm gốc
            Product product = productRepository.findById(item.getProductId())
                    .orElse(null); // Nếu sản phẩm bị xóa cứng thì bỏ qua

            if (product != null) {

                product.getVariants().stream()
                        .filter(v -> v.getColor().equals(item.getColor()) && v.getSize().equals(item.getSize()))
                        .findFirst()
                        .ifPresent(variant -> {
                            variant.setStockQuantity(variant.getStockQuantity() + item.getQuantity());

                        });
            }
        }

        // 4. Cập nhật trạng thái
        order.setStatus(OrderStatus.CANCELLED);



        return orderMapper.toDTO(orderRepository.save(order));
    }

    @Override
    @Transactional
    public void confirmPayment(Long orderId, PaymentStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + orderId));

        order.setPaymentStatus(status);
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public OrderResponseDTO confirmDelivery(Long orderId) {
        User currentUser = getCurrentUser();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng."));

        // 1. Kiểm tra quyền sở hữu
        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new SecurityException("Bạn không có quyền xác nhận đơn hàng này.");
        }

        // 2. Kiểm tra trạng thái: Chỉ được xác nhận khi đang SHIPPED
        if (order.getStatus() != OrderStatus.SHIPPED) {
            throw new RuntimeException("Chỉ có thể xác nhận đơn hàng đang trong trạng thái Đang giao.");
        }

        // 3. Cập nhật trạng thái
        order.setStatus(OrderStatus.DELIVERED);

        // === LƯU NGÀY GIAO HÀNG (QUAN TRỌNG CHO THỐNG KÊ) ===
        order.setDeliveryDate(LocalDateTime.now());
        // ==================================================
        // (Tùy chọn: Ghi lại ngày giao hàng hoàn tất)

        return orderMapper.toDTO(orderRepository.save(order));
    }

}