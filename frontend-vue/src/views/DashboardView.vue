<template>
  <div class="container mx-auto px-4 py-8">
    <h1 class="text-3xl font-bold mb-6">Dashboard</h1>
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
      <div class="bg-white rounded-lg shadow p-6">
        <h3 class="text-gray-500 text-sm font-medium uppercase">Total Products</h3>
        <p class="text-3xl font-bold mt-2">124</p>
      </div>
      <div class="bg-white rounded-lg shadow p-6">
        <h3 class="text-gray-500 text-sm font-medium uppercase">Low Stock Alerts</h3>
        <p class="text-3xl font-bold mt-2 text-red-600">5</p>
      </div>
      <div class="bg-white rounded-lg shadow p-6">
        <h3 class="text-gray-500 text-sm font-medium uppercase">Total Inventory Value</h3>
        <p class="text-3xl font-bold mt-2">$45,230</p>
      </div>
      <div class="bg-white rounded-lg shadow p-6">
        <h3 class="text-gray-500 text-sm font-medium uppercase">Pending Orders</h3>
        <p class="text-3xl font-bold mt-2">3</p>
      </div>
    </div>
  </div>
</template>

<script setup>
</script>
