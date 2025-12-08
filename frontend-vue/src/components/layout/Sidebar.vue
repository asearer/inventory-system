<template>
  <div class="hidden lg:fixed lg:inset-y-0 lg:flex lg:w-64 lg:flex-col lg:border-r lg:border-gray-200 lg:bg-gray-100 lg:pt-5 lg:pb-4">
    <div class="flex flex-shrink-0 items-center px-6">
       <span class="text-2xl font-bold text-indigo-600">Inventory</span>
    </div>
    <div class="mt-5 flex flex-1 flex-col overflow-y-auto">
      <nav class="px-2 space-y-1">
        <router-link to="/" class="block px-3 py-2 rounded-md text-base font-medium text-gray-900 hover:bg-gray-50">Dashboard</router-link>
        <router-link to="/products" class="block px-3 py-2 rounded-md text-base font-medium text-gray-900 hover:bg-gray-50">Products</router-link>
        <router-link to="/inventory" class="block px-3 py-2 rounded-md text-base font-medium text-gray-900 hover:bg-gray-50">Inventory</router-link>
        <router-link to="/suppliers" class="block px-3 py-2 rounded-md text-base font-medium text-gray-900 hover:bg-gray-50">Suppliers</router-link>
        <router-link to="/locations" class="block px-3 py-2 rounded-md text-base font-medium text-gray-900 hover:bg-gray-50">Locations</router-link>
      </nav>
    </div>
  </div>
</template>

<script setup>
defineProps({
  isOpen: Boolean
})
</script>
