<template>
  <div class="container mx-auto px-4 py-8">
    <div class="flex justify-between items-center mb-6">
      <h1 class="text-2xl font-bold">Products</h1>
      <button class="bg-indigo-600 text-white px-4 py-2 rounded hover:bg-indigo-700">Add Product</button>
    </div>
    
    <div class="bg-white shadow rounded-lg overflow-hidden">
      <table class="min-w-full divide-y divide-gray-200">
        <thead class="bg-gray-50">
          <tr>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Name</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">SKU</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Price</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Stock</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
          </tr>
        </thead>
        <tbody class="bg-white divide-y divide-gray-200">
          <!-- TODO: Iterate over products -->
          <tr v-if="loading">
             <td colspan="5" class="px-6 py-4 text-center">Loading...</td>
          </tr>
          <tr v-else-if="products.length === 0">
             <td colspan="5" class="px-6 py-4 text-center">No products found.</td>
          </tr>
          <tr v-for="product in products" :key="product.id">
            <td class="px-6 py-4 whitespace-nowrap">{{ product.name }}</td>
            <td class="px-6 py-4 whitespace-nowrap">{{ product.sku }}</td>
            <td class="px-6 py-4 whitespace-nowrap">${{ product.unit_price }}</td>
            <td class="px-6 py-4 whitespace-nowrap">{{ product.stock_level || 0 }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-indigo-600 hover:text-indigo-900 cursor-pointer">Edit</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { useToast } from 'vue-toastification'

const products = ref([])
const loading = ref(true)
const toast = useToast()

onMounted(async () => {
  try {
    const response = await axios.get(`${import.meta.env.VITE_API_URL || 'http://localhost:8000/api/v1'}/products`)
    products.value = response.data.data // Assuming paginated response structure
  } catch (error) {
    toast.error('Failed to load products')
  } finally {
    loading.value = false
  }
})
</script>
