<template>
  <div class="shop-page container">
    
    <section class="shop-header">
      <h1 class="title">{{ categoryTitle }}</h1>
      <p class="subtitle" v-if="totalElements > 0">{{ totalElements }} sản phẩm</p>
    </section>

    <div class="toolbar">
      
      <div class="category-filter-box">
        <label for="category-select" class="label"><i class="fa-solid fa-tags"></i> Danh mục:</label>
        <select id="category-select" v-model="selectedCategoryName" @change="handleCategoryFilterChange">
          <option value="">Tất cả danh mục</option>
          <option v-for="cat in categories" :key="cat.id" :value="cat.name.toLowerCase()">
            {{ cat.name }}
          </option>
        </select>
      </div>

      <div class="sort-options">
        <span class="label"><i class="fa-solid fa-arrow-down-wide-short"></i> Sắp xếp:</span>

        <button 
          class="filter-chip" 
          :class="{ active: sortOption === 'createdAt,desc' }"
          @click="applySort('createdAt,desc')"
        >Mới nhất</button>

        <button 
          class="filter-chip" 
          :class="{ active: sortOption === 'price,asc' }"
          @click="applySort('price,asc')"
        >Giá thấp → cao</button>

        <button 
          class="filter-chip" 
          :class="{ active: sortOption === 'price,desc' }"
          @click="applySort('price,desc')"
        >Giá cao → thấp</button>
      </div>
    </div>

    <div v-if="loading" class="loading-text">
      <i class="fa-solid fa-spinner fa-spin"></i> Đang tải sản phẩm...
    </div>

    <div v-else-if="products.length === 0" class="empty-msg">
      <i class="fa-solid fa-box-open empty-icon"></i>
      <p>Không tìm thấy sản phẩm phù hợp.</p>
    </div>

    <div v-else>
      <div class="product-grid">
        <div v-for="product in products" :key="product.id" class="product-card" @click="router.push(`/product/${product.id}`)">

          <div class="image-wrapper">
            <RouterLink :to="`/product/${product.id}`">
              <img :src="product.imageUrls?.[0] || 'https://via.placeholder.com/300x420'"
                   :alt="product.name" />
            </RouterLink>
            <div class="hover-actions">
              <RouterLink :to="`/product/${product.id}`" class="btn-view">Xem chi tiết</RouterLink>
            </div>
          </div>

          <div class="product-info">
            <h3 class="name">{{ product.name }}</h3>
            <p class="category">{{ product.category }}</p>
            <p class="price">{{ formatPrice(product.price) }}</p>
          </div>

        </div>
      </div>

      <div v-if="totalPages > 1" class="pagination-container">
        <button :disabled="currentPage <= 1" @click="changePage(currentPage - 1)">
          &larr; Trang trước
        </button>
        <span class="page-info">Trang {{ currentPage }} / {{ totalPages }}</span>
        <button :disabled="currentPage >= totalPages" @click="changePage(currentPage + 1)">
          Trang sau &rarr;
        </button>
      </div>
    </div>

  </div>
</template>


<script setup>
import { ref, computed, onMounted, watch } from 'vue';
import { useRoute, useRouter, RouterLink } from 'vue-router';
import productService from '@/services/productService.js';
import categoryService from '@/services/categoryService.js';

const route = useRoute();
const router = useRouter();

const products = ref([]);
const loading = ref(true);
const error = ref(null);

const currentPage = ref(1);
const totalPages = ref(1);
const totalElements = ref(0);
const pageSize = 12;

const sortOption = ref("createdAt,desc");
const categories = ref([]);
const selectedCategoryName = ref('');

// Tiêu đề
const categoryTitle = computed(() => {
  const cat = selectedCategoryName.value;
  return cat ? cat.toUpperCase() : "TẤT CẢ SẢN PHẨM";
});

// Lấy danh mục
const fetchCategories = async () => {
  try {
    const res = await categoryService.getAllPublicCategories();
    categories.value = res.data;
  } catch (err) {
    console.error("Lỗi tải danh mục:", err);
  }
};

const fetchProducts = async () => {
  loading.value = true;
  error.value = null;

  const categoryForApi = selectedCategoryName.value;

  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize,
      category: categoryForApi,
      sort: sortOption.value
    };

    const res = await productService.getAllProducts(params);

    products.value = res.data.content;
    totalPages.value = res.data.totalPages;
    totalElements.value = res.data.totalElements;

    currentPage.value = res.data.currentPage + 1;

    // ===========================
    // FE SORT – FIX CHUẨN CHO ANH
    // ===========================
    if (sortOption.value === "price,asc") {
      products.value.sort((a, b) => a.price - b.price);
    }

    if (sortOption.value === "price,desc") {
      products.value.sort((a, b) => b.price - a.price);
    }

    if (sortOption.value === "createdAt,desc") {
      products.value.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));
    }

  } catch (err) {
    console.error("Lỗi tải sản phẩm:", err);
    error.value = "Không thể tải sản phẩm. Vui lòng thử lại sau.";
    products.value = [];
  } finally {
    loading.value = false;
  }
};


// Sort
const applySort = (newSortOption) => {
  sortOption.value = newSortOption;
  currentPage.value = 1;
  fetchProducts();
};

// Đổi category từ select
const handleCategoryFilterChange = () => {
  currentPage.value = 1;
  fetchProducts();
};

// Phân trang
const changePage = (pageNumber) => {
  if (pageNumber >= 1 && pageNumber <= totalPages.value) {
    currentPage.value = pageNumber;
    fetchProducts();
  }
};

// Đồng bộ URL ?cat -> state + luôn fetchProducts (kể cả lần đầu)
watch(
  () => route.query.cat,
  (newCat) => {
    const categorySlug = newCat ? newCat.toLowerCase() : '';
    selectedCategoryName.value = categorySlug;
    currentPage.value = 1;
    fetchProducts();  // ✅ luôn gọi, không if nữa
  },
  { immediate: true }
);

// Lần đầu chỉ cần load danh mục, sản phẩm đã được watcher gọi
onMounted(() => {
  fetchCategories();
});

const formatPrice = (val) =>
  new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(val);
</script>


<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Oswald:wght@400;700&family=Inter:wght@300;400;500;600;700&display=swap');

/* BASE */
.shop-page {
  padding: 110px 20px 80px;
  max-width: 1300px;
  margin: auto;
  font-family: "Inter", sans-serif;
  animation: fadeIn 0.4s ease;
}

/* HEADER */
.shop-header {
  text-align: center;
  margin-bottom: 40px;
}
.shop-header .title {
  font-size: 3rem;
  font-family: "Oswald", sans-serif;
  letter-spacing: 2px;
  font-weight: 900;
  text-transform: uppercase;
}
.shop-header .subtitle {
  margin-top: 6px;
  color: #6b7280;
}

/* TOOLBAR (Danh mục + Sort) */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 35px;
  background: #ffffff;
  padding: 14px 20px;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
  box-shadow: 0 4px 18px rgba(0,0,0,0.06);
  flex-wrap: wrap;
  gap: 15px;
}

/* LEFT: CATEGORY SELECT */
.category-filter-box {
  display: flex;
  align-items: center;
  gap: 8px;
}
.category-filter-box .label {
  font-weight: 600;
  color: #111827;
  display: flex;
  align-items: center;
  gap: 5px;
}
.category-filter-box i {
  color: #ef4444;
}
.category-filter-box select {
  padding: 8px 12px;
  border-radius: 6px;
  border: 1px solid #d1d5db;
  font-size: 0.9rem;
  background-color: #fff;
  cursor: pointer;
  outline: none;
  min-width: 180px;
}
.category-filter-box select:focus {
  border-color: #111827;
}

/* RIGHT: SORT OPTIONS */
.sort-options {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.sort-options .label {
  font-weight: 600;
  color: #111827;
  display: flex;
  align-items: center;
  gap: 5px;
}
.sort-options i {
  color: #4b5563;
}

.filter-chip {
  background: #f3f4f6;
  border-radius: 999px;
  padding: 6px 14px;
  border: none;
  cursor: pointer;
  font-size: 0.85rem;
  font-weight: 600;
  transition: 0.2s;
  text-transform: uppercase;
  white-space: nowrap;
}
.filter-chip:hover {
  background: #e5e7eb;
}
.filter-chip.active {
  background: #111827;
  color: #ffffff;
}

/* GRID */
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 32px;
  padding: 0 25px;
}

/* CARD */
.product-card {
  background: #ffffff;
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0,0,0,0.08);
  transition: 0.3s ease;
  cursor: pointer;
}
.product-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 16px 40px rgba(0,0,0,0.16);
}

/* IMAGE */
.image-wrapper {
  position: relative;
  height: 360px;
  overflow: hidden;
  background: #f8f8f8;
}
.image-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: 0.5s ease;
}
.product-card:hover img {
  transform: scale(1.12);
}

/* OVERLAY ACTION */
.hover-actions {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  opacity: 0;
  transition: 0.3s ease;
}
.product-card:hover .hover-actions {
  opacity: 1;
}
.btn-view {
  background: #ffffff;
  padding: 10px 26px;
  border-radius: 999px;
  font-size: 0.8rem;
  font-weight: 700;
  text-decoration: none;
  color: #111827;
  letter-spacing: 1px;
  box-shadow: 0 6px 20px rgba(0,0,0,0.15);
}
.btn-view:hover {
  background: #f3f4f6;
}

/* INFO */
.product-info {
  text-align: center;
  padding: 18px;
}
.name {
  font-size: 1.05rem;
  font-weight: 700;
  margin-bottom: 4px;
  text-transform: uppercase;
  color: #111827;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.category {
  font-size: 0.75rem;
  color: #6b7280;
  margin-bottom: 6px;
}
.price {
  font-weight: 900;
  font-size: 1.05rem;
  color: #d0021b;
}

/* PAGINATION */
.pagination-container {
  margin-top: 45px;
  display: flex;
  justify-content: center;
  gap: 22px;
}
.pagination-container button {
  padding: 10px 22px;
  border: 1px solid #111827;
  background: #ffffff;
  font-weight: 700;
  cursor: pointer;
  transition: 0.2s;
  border-radius: 6px;
}
.pagination-container button:hover:not(:disabled) {
  background: #111827;
  color: #ffffff;
}
.pagination-container button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
.page-info {
  font-weight: 600;
  color: #374151;
}

/* EMPTY / LOADING */
.empty-msg {
  margin-top: 80px;
  text-align: center;
  color: #777;
  font-size: 1rem;
  letter-spacing: 0.5px;
}
.empty-icon {
  font-size: 4rem;
  margin-bottom: 20px;
  color: #ccc;
}
.loading-text {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

/* ANIMATION */
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to   { opacity: 1; transform: translateY(0); }
}

/* RESPONSIVE */
@media (max-width: 992px) {
  .toolbar {
    flex-direction: column;
    align-items: flex-start;
  }
}

@media (max-width: 768px) {
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 18px;
    padding: 0 10px;
  }
  .image-wrapper {
    height: 220px;
  }
  .name {
    font-size: 0.9rem;
  }
  .price {
    font-size: 1rem;
  }
  .shop-header .title {
    font-size: 2.2rem;
  }
}
</style>
