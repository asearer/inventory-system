<template>
  <div class="min-h-screen bg-gray-50">
    <Navbar />
    <Sidebar :is-open="sidebarOpen" @close="sidebarOpen = false" />
    
    <div class="lg:pl-64 flex flex-col min-h-screen">
      <!-- Mobile header or top bar could go here -->
      <header class="bg-white shadow lg:hidden">
        <div class="px-4 py-3 flex justify-between items-center">
            <button @click="sidebarOpen = true" class="text-gray-500 hover:text-gray-600">
                <svg class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16" />
                </svg>
            </button>
            <span class="font-bold text-lg">Inventory</span>
        </div>
      </header>

      <main class="flex-1">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import Navbar from './Navbar.vue'
import Sidebar from './Sidebar.vue'

const sidebarOpen = ref(false)
</script>
