package com.shop.service.cart;

import com.shop.dto.cart.AddToCartRequestDTO;
import com.shop.dto.cart.CartResponseDTO;

public interface CartService {

    /**
     * Lấy giỏ hàng của user hiện tại
     */
    CartResponseDTO getCartForCurrentUser();

    /**
     * Thêm sản phẩm vào giỏ hàng
     */
    CartResponseDTO addProductToCart(AddToCartRequestDTO requestDTO);

    /**
     * Xóa 1 sản phẩm khỏi giỏ hàng
     * @param cartItemId ID của CartItem (KHÔNG phải ProductID)
     */
    CartResponseDTO removeProductFromCart(Long cartItemId);

    /**
     * Cập nhật số lượng của 1 sản phẩm trong giỏ
     * @param cartItemId ID của CartItem
     * @param quantity Số lượng mới
     */
    CartResponseDTO updateProductQuantity(Long cartItemId, int quantity);
}