<template>
  <div class="product-detail-page container" v-if="product">
    
    <div class="gallery-section">
      <div class="main-image">
        <img :src="currentImage" alt="Main Product" />
      </div>
      <div class="thumbnails">
        <img 
          v-for="(img, index) in product.imageUrls" 
          :key="index" 
          :src="img" 
          @click="currentImage = img"
          :class="{ active: currentImage === img }"
        />
      </div>
    </div>

    <div class="info-section">
      <p class="category-tag">{{ product.category }}</p>
      <h1 class="product-title">{{ product.name }}</h1>
      <p class="product-price">{{ formatPrice(product.price) }}</p>
      
      <div class="book-meta">
        <p v-if="product.author"><strong>Tác giả:</strong> {{ product.author }}</p>
        <p v-if="product.publisher"><strong>Nhà xuất bản:</strong> {{ product.publisher }}</p>
        <p v-if="product.isbn"><strong>ISBN:</strong> {{ product.isbn }}</p>
        <p v-if="product.publicationYear"><strong>Năm xuất bản:</strong> {{ product.publicationYear }}</p>
        <p v-if="product.pageCount"><strong>Số trang:</strong> {{ product.pageCount }}</p>
        <p v-if="product.language"><strong>Ngôn ngữ:</strong> {{ product.language }}</p>
      </div>
      
      <div class="divider"></div>

      <p class="desc">{{ product.description }}</p>

      <div class="variant-selector">
        <label>ĐỊNH DẠNG:</label>
        <div class="options">
          <button 
            v-for="color in uniqueColors" 
            :key="color"
            :class="{ selected: selectedColor === color }"
            @click="selectColor(color)"
          >
            {{ color }}
          </button>
        </div>
      </div>

      <div class="variant-selector" v-if="selectedColor">
        <label>ẤN BẢN:</label>
        <div class="options">
          <button 
            v-for="size in availableSizes" 
            :key="size"
            :class="{ selected: selectedSize === size }"
            @click="selectedSize = size"
          >
            {{ size }}
          </button>
        </div>
      </div>

      <div v-if="selectedVariant" class="stock-info">
        <span v-if="selectedVariant.stockQuantity > 0" class="in-stock">
          <i class="fa-solid fa-check"></i> Còn {{ selectedVariant.stockQuantity }} sản phẩm
        </span>
        <span v-else class="out-stock">
          <i class="fa-solid fa-xmark"></i> Hết hàng
        </span>
      </div>

      <div class="actions">
        <div class="quantity-box">
          <button @click="quantity > 1 ? quantity-- : null">-</button>
          <input type="number" v-model="quantity" readonly />
          <button @click="quantity++">+</button>
        </div>
        
        <button 
          class="add-to-cart-btn" 
          :disabled="!canAddToCart"
          @click="handleAddToCart"
        >
          {{ adding ? 'ĐANG THÊM...' : 'THÊM VÀO GIỎ' }}
        </button>
      </div>

      <div v-if="errorMsg" class="error-msg">{{ errorMsg }}</div>

    </div>
  </div>
  <div v-else class="loading">Đang tải sản phẩm...</div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import productService from '@/services/productService.js';
import cartService from '@/services/cartService.js';
import { useAuthStore } from '@/stores/authStore.js';
import { useCartStore } from '@/stores/cartStore.js'; // <--- IMPORT MỚI
import router from '@/router';

const route = useRoute();
const authStore = useAuthStore();
const cartStore = useCartStore(); // <--- KHỞI TẠO STORE

const product = ref(null);
const currentImage = ref('');
const selectedColor = ref(null);
const selectedSize = ref(null);
const quantity = ref(1);
const adding = ref(false);
const errorMsg = ref('');

// 1. Lấy danh sách màu duy nhất
const uniqueColors = computed(() => {
  if (!product.value?.variants) return [];
  const colors = product.value.variants.map(v => v.color);
  return [...new Set(colors)]; 
});

// 2. Lấy danh sách size dựa trên màu đã chọn
const availableSizes = computed(() => {
  if (!selectedColor.value || !product.value?.variants) return [];
  return product.value.variants
    .filter(v => v.color === selectedColor.value)
    .map(v => v.size);
});

// 3. Tìm Variant cụ thể (Màu + Size)
const selectedVariant = computed(() => {
  if (!selectedColor.value || !selectedSize.value) return null;
  return product.value.variants.find(
    v => v.color === selectedColor.value && v.size === selectedSize.value
  );
});

// 4. Điều kiện để được bấm nút Mua
const canAddToCart = computed(() => {
  return selectedVariant.value && selectedVariant.value.stockQuantity > 0;
});

// === CÁC HÀM XỬ LÝ ===

const selectColor = (color) => {
  selectedColor.value = color;
  selectedSize.value = null; // Reset size khi đổi màu
};

const fetchProduct = async () => {
  try {
    const res = await productService.getProductById(route.params.id);
    product.value = res.data;
    if (product.value.imageUrls?.length) {
      currentImage.value = product.value.imageUrls[0];
    }
  } catch (err) {
    console.error(err);
  }
};

const handleAddToCart = async () => {
  // Kiểm tra đăng nhập
  if (!authStore.isAuthenticated) {
    alert("Vui lòng đăng nhập để mua hàng!");
    router.push('/login');
    return;
  }

  adding.value = true;
  errorMsg.value = '';

  try {
    // Gọi API thêm vào giỏ
    await cartService.addToCart({
      variantId: selectedVariant.value.id,
      quantity: quantity.value
    });
    
    // === CẬP NHẬT SỐ LƯỢNG TRÊN HEADER NGAY LẬP TỨC ===
    await cartStore.fetchCartCount(); 
    // ===================================================
    
    alert("Đã thêm vào giỏ hàng!");
    
  } catch (err) {
    errorMsg.value = err.response?.data?.message || "Lỗi khi thêm vào giỏ.";
  } finally {
    adding.value = false;
  }
};

const formatPrice = (val) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);

onMounted(() => fetchProduct());
</script>

<style scoped>
/* ========================= */
/*     PAGE LAYOUT           */
/* ========================= */

.product-detail-page {
  padding: 110px 20px 90px;
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 60px;
  max-width: 1280px;
  margin: 0 auto;
  animation: fadeIn 0.7s ease;
  font-family: "Inter", system-ui, sans-serif;
}

/* ========================= */
/*         GALLERY           */
/* ========================= */

.gallery-section {
  width: 100%;
}

.main-image {
  width: 100%;
  height: 560px;
  background: #f6f6f6;
  border-radius: 14px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10px 35px rgba(0,0,0,0.07);
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: contain;
  animation: fadeInSoft 0.4s ease;
}

.thumbnails {
  margin-top: 18px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(90px, 1fr));
  gap: 12px;
}

.thumbnails img {
  width: 100%;
  height: 85px;
  object-fit: cover;
  border-radius: 10px;
  cursor: pointer;
  border: 2px solid transparent;
  transition: 0.25s ease;
  background: #fafafa;
}

.thumbnails img:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.08);
}

.thumbnails img.active {
  border-color: #000;
  box-shadow: 0 6px 16px rgba(0,0,0,0.12);
}

/* ========================= */
/*       INFO SECTION        */
/* ========================= */

.info-section {
  display: flex;
  flex-direction: column;
}

.category-tag {
  font-size: 0.75rem;
  letter-spacing: 2px;
  color: #666;
  text-transform: uppercase;
  margin-bottom: 8px;
  font-weight: 600;
}

.product-title {
  font-family: "Oswald", sans-serif;
  font-size: 2.8rem;
  letter-spacing: 1px;
  text-transform: uppercase;
  margin-bottom: 12px;
  line-height: 1.2;
}

.product-price {
  font-size: 1.9rem;
  color: #d0021b;
  font-weight: 800;
  margin-bottom: 20px;
}

.divider {
  height: 1px;
  width: 100%;
  background: #ddd;
  margin: 30px 0;
}

.desc {
  color: #444;
  font-size: 0.95rem;
  line-height: 1.7;
  margin-bottom: 35px;
}

/* ========================= */
/*        VARIANT BOX        */
/* ========================= */

.variant-selector {
  margin-bottom: 25px;
}

.variant-selector label {
  display: block;
  font-weight: 700;
  margin-bottom: 10px;
  font-size: 0.85rem;
  letter-spacing: 1px;
}

.options {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.options button {
  padding: 9px 22px;
  border-radius: 999px;
  border: 1px solid #ddd;
  background: white;
  cursor: pointer;
  font-weight: 600;
  font-size: 0.85rem;
  transition: 0.2s;
}

.options button:hover {
  border-color: #555;
}

.options button.selected {
  background: #000;
  border-color: #000;
  color: #fff;
}

/* ========================= */
/*       STOCK INFO          */
/* ========================= */

.stock-info {
  margin-top: 4px;
  font-size: 0.9rem;
  font-weight: 600;
}

.in-stock {
  color: #1c8c36;
}

.out-stock {
  color: #d63031;
}

/* ========================= */
/*      ACTIONS (BUY)        */
/* ========================= */

.actions {
  display: flex;
  align-items: center;
  gap: 22px;
  margin-top: 35px;
}

.quantity-box {
  display: flex;
  border: 1px solid #ccc;
  border-radius: 6px;
  overflow: hidden;
  height: 50px;
}

.quantity-box button {
  width: 40px;
  font-size: 1.3rem;
  border: none;
  background: #f9f9f9;
  cursor: pointer;
  transition: 0.2s;
}

.quantity-box button:hover {
  background: #eee;
}

.quantity-box input {
  width: 55px;
  font-size: 1rem;
  border: none;
  text-align: center;
  outline: none;
  background: white;
}

.add-to-cart-btn {
  flex: 1;
  height: 50px;
  background: #111;
  color: #fff;
  border: none;
  border-radius: 6px;
  text-transform: uppercase;
  font-size: 0.95rem;
  font-weight: 800;
  cursor: pointer;
  letter-spacing: 1px;
  transition: 0.25s ease;
}

.add-to-cart-btn:hover {
  background: #333;
}

.add-to-cart-btn:disabled {
  background: #bbb;
  cursor: not-allowed;
}

/* ERROR MESSAGE */
.error-msg {
  margin-top: 12px;
  color: #ff4d4f;
  font-weight: 600;
}

/* ========================= */
/*       LOADING TEXT        */
/* ========================= */

.loading {
  padding: 120px;
  font-size: 1.2rem;
  text-align: center;
  letter-spacing: 1px;
  opacity: 0.6;
}

/* ========================= */
/*       ANIMATIONS          */
/* ========================= */

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to   { opacity: 1; transform: translateY(0); }
}

@keyframes fadeInSoft {
  from { opacity: 0; }
  to   { opacity: 1; }
}

/* ========================= */
/*      RESPONSIVE MOBILE    */
/* ========================= */

@media (max-width: 1050px) {
  .product-detail-page {
    grid-template-columns: 1fr;
    gap: 40px;
  }
  .main-image { height: 480px; }
}

@media (max-width: 768px) {
  .product-detail-page {
    padding: 90px 20px;
  }
  .main-image { height: 380px; }
  .product-title { font-size: 2.2rem; }
}

@media (max-width: 480px) {
  .main-image { height: 310px; }
  .product-title { font-size: 1.9rem; }
  .options button {
    padding: 7px 16px;
  }
  .product-img-box { height: 200px; }
}


.book-meta {
  margin: 12px 0 16px;
  font-size: 0.95rem;
  color: #374151;
}
.book-meta p {
  margin: 2px 0;
}
</style>