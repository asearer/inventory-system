<template>
  <div id="app" class="min-h-screen bg-gray-50">
    <!-- Loading overlay -->
    <div
      v-if="authStore.isLoading"
      class="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50"
    >
      <div class="flex items-center space-x-2 text-white">
        <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-white"></div>
        <span>Loading...</span>
      </div>
    </div>

    <!-- Main content -->
    <div v-else>
      <!-- Login page -->
      <div v-if="!authStore.isAuthenticated" class="min-h-screen flex items-center justify-center py-12 px-4 sm:px-6 lg:px-8">
        <Login />
      </div>

      <!-- Authenticated app -->
      <div v-else class="min-h-screen">
        <!-- Navigation -->
        <Navbar />

        <!-- Sidebar -->
        <Sidebar :is-open="sidebarOpen" @close="sidebarOpen = false" />

        <!-- Main content area -->
        <div class="lg:pl-64">
          <!-- Top bar with mobile menu button -->
          <div class="sticky top-0 z-40 lg:mx-auto lg:max-w-7xl lg:px-8">
            <div class="relative flex h-16 items-center justify-between border-b border-gray-200 bg-white px-4 sm:px-6 lg:px-0">
              <button
                type="button"
                class="border-r border-gray-200 px-4 text-gray-500 focus:outline-none focus:ring-2 focus:ring-inset focus:ring-indigo-500 lg:hidden"
                @click="sidebarOpen = true"
              >
                <span class="sr-only">Open sidebar</span>
                <Bars3Icon class="h-6 w-6" aria-hidden="true" />
              </button>

              <!-- Breadcrumbs -->
              <div class="flex flex-1 justify-between px-4 sm:px-6 lg:mx-auto lg:max-w-6xl lg:px-8">
                <div class="flex items-center">
                  <nav class="flex" aria-label="Breadcrumb">
                    <ol role="list" class="flex items-center space-x-4">
                      <li>
                        <div>
                          <router-link to="/dashboard" class="text-gray-400 hover:text-gray-500">
                            <HomeIcon class="h-5 w-5 flex-shrink-0" aria-hidden="true" />
                            <span class="sr-only">Home</span>
                          </router-link>
                        </div>
                      </li>
                      <li v-for="page in breadcrumbs" :key="page.name">
                        <div class="flex items-center">
                          <ChevronRightIcon class="h-5 w-5 flex-shrink-0 text-gray-300" aria-hidden="true" />
                          <router-link
                            v-if="page.href"
                            :to="page.href"
                            class="ml-4 text-sm font-medium text-gray-500 hover:text-gray-700"
                          >
                            {{ page.name }}
                          </router-link>
                          <span v-else class="ml-4 text-sm font-medium text-gray-900">{{ page.name }}</span>
                        </div>
                      </li>
                    </ol>
                  </nav>
                </div>
              </div>
            </div>
          </div>

          <!-- Page content -->
          <main class="flex-1 pb-8">
            <div class="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
              <div class="py-6">
                <router-view v-slot="{ Component }">
                  <transition
                    name="fade"
                    mode="out-in"
                    enter-active-class="transition-opacity duration-300"
                    leave-active-class="transition-opacity duration-200"
                    enter-from-class="opacity-0"
                    enter-to-class="opacity-100"
                    leave-from-class="opacity-100"
                    leave-to-class="opacity-0"
                  >
                    <component :is="Component" />
                  </transition>
                </router-view>
              </div>
            </div>
          </main>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import {
  Bars3Icon,
  HomeIcon,
  ChevronRightIcon,
} from '@heroicons/vue/24/outline'

// Components
import Login from '@/components/auth/Login.vue'
import Navbar from '@/components/layout/Navbar.vue'
import Sidebar from '@/components/layout/Sidebar.vue'

// Store
const authStore = useAuthStore()
const route = useRoute()

// State
const sidebarOpen = ref(false)

// Computed
const breadcrumbs = computed(() => {
  const routeParts = route.path.split('/').filter(part => part)
  const breadcrumbList = []

  let currentPath = ''

  routeParts.forEach((part, index) => {
    currentPath += `/${part}`

    // Skip the last part (current page) if it has parameters
    const isLast = index === routeParts.length - 1

    // Convert route part to readable name
    let name = part.charAt(0).toUpperCase() + part.slice(1)
    name = name.replace(/-/g, ' ')

    // Handle specific routes
    if (part === 'products') name = 'Products'
    else if (part === 'inventory') name = 'Inventory'
    else if (part === 'suppliers') name = 'Suppliers'
    else if (part === 'categories') name = 'Categories'
    else if (part === 'locations') name = 'Locations'
    else if (part === 'purchase-orders') name = 'Purchase Orders'
    else if (part === 'reports') name = 'Reports'
    else if (part === 'users') name = 'Users'
    else if (part === 'settings') name = 'Settings'

    breadcrumbList.push({
      name,
      href: isLast ? null : currentPath
    })
  })

  return breadcrumbList
})

// Methods
const initializeApp = async () => {
  try {
    // Check if user is already authenticated
    const token = localStorage.getItem('auth_token')
    if (token) {
      await authStore.verifyToken()
    }
  } catch (error) {
    console.error('Error initializing app:', error)
    authStore.logout()
  }
}

// Lifecycle
onMounted(() => {
  initializeApp()
})

// Watch for route changes to close sidebar on mobile
watch(route, () => {
  sidebarOpen.value = false
})
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
