import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'

// === THÊM 2 DÒNG NÀY ===
import 'bootstrap/dist/css/bootstrap.min.css'
import 'bootstrap/dist/js/bootstrap.bundle.min.js'
// =======================

import './assets/main.css' // CSS tự viết của bạn (để dưới để đè lên Bootstrap khi cần)

const app = createApp(App)

app.use(createPinia())
app.use(router)

app.mount('#app')