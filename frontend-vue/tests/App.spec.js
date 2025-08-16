/**
 * @jest-environment jsdom
 */

import { mount, flushPromises } from '@vue/test-utils'
import { createTestingPinia } from '@pinia/testing'
import { createRouter, createWebHistory } from 'vue-router'
import App from '@/App.vue'

// Mock components used in App.vue
vi.mock('@/components/auth/Login.vue', () => ({
  default: {
    name: 'Login',
    template: '<div data-testid="login-page">Login Page</div>',
  },
}))
vi.mock('@/components/layout/Navbar.vue', () => ({
  default: {
    name: 'Navbar',
    template: '<nav data-testid="navbar">Navbar</nav>',
  },
}))
vi.mock('@/components/layout/Sidebar.vue', () => ({
  default: {
    name: 'Sidebar',
    props: ['isOpen'],
    template: '<aside data-testid="sidebar">Sidebar</aside>',
  },
}))

// Dummy routes for router-view
const routes = [
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: {
      template: '<div data-testid="dashboard-page">Dashboard Page</div>',
    },
  },
  {
    path: '/products',
    name: 'Products',
    component: {
      template: '<div data-testid="products-page">Products Page</div>',
    },
  },
  {
    path: '/login',
    name: 'Login',
    component: {
      template: '<div data-testid="login-route">Login Route</div>',
    },
  },
]

function factory({ isAuthenticated = false, isLoading = false, route = '/dashboard' } = {}) {
  // Create a testing Pinia store with auth state
  const pinia = createTestingPinia({
    createSpy: vi.fn,
    initialState: {
      auth: {
        isAuthenticated,
        isLoading,
        user: isAuthenticated ? { username: 'admin', role: 'admin' } : null,
      },
    },
    stubActions: false,
  })

  // Create a router
  const router = createRouter({
    history: createWebHistory(),
    routes,
  })

  // Set initial route
  router.push(route)

  return mount(App, {
    global: {
      plugins: [pinia, router],
      stubs: ['router-link', 'router-view'],
    },
  })
}

describe('App.vue', () => {
  it('shows loading overlay when authStore.isLoading is true', async () => {
    const wrapper = factory({ isLoading: true })
    expect(wrapper.find('[class*="fixed"][class*="z-50"]').exists()).toBe(true)
    expect(wrapper.text()).toContain('Loading...')
  })

  it('shows login page when not authenticated', async () => {
    const wrapper = factory({ isAuthenticated: false, isLoading: false, route: '/login' })
    await flushPromises()
    expect(wrapper.find('[data-testid="login-page"]').exists()).toBe(true)
    expect(wrapper.find('[data-testid="navbar"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="sidebar"]').exists()).toBe(false)
  })

  it('shows main layout when authenticated', async () => {
    const wrapper = factory({ isAuthenticated: true, isLoading: false, route: '/dashboard' })
    await flushPromises()
    expect(wrapper.find('[data-testid="navbar"]').exists()).toBe(true)
    expect(wrapper.find('[data-testid="sidebar"]').exists()).toBe(true)
    // router-view is stubbed, so we can't check page content directly
  })

  it('renders breadcrumbs based on route', async () => {
    const wrapper = factory({ isAuthenticated: true, isLoading: false, route: '/products' })
    await flushPromises()
    // Breadcrumbs are rendered as router-links and spans
    const breadcrumb = wrapper.findAll('nav[aria-label="Breadcrumb"] ol li')
    expect(breadcrumb.length).toBeGreaterThan(0)
    // Should include "Products"
    expect(wrapper.text()).toMatch(/Products/)
  })

  it('closes sidebar on route change', async () => {
    const wrapper = factory({ isAuthenticated: true, isLoading: false, route: '/dashboard' })
    await flushPromises()
    // Open sidebar
    await wrapper.setData({ sidebarOpen: true })
    expect(wrapper.vm.sidebarOpen).toBe(true)
    // Simulate route change
    await wrapper.vm.$router.push('/products')
    await flushPromises()
    expect(wrapper.vm.sidebarOpen).toBe(false)
  })

  it('shows correct content for authenticated and unauthenticated users', async () => {
    // Unauthenticated
    let wrapper = factory({ isAuthenticated: false, isLoading: false, route: '/login' })
    await flushPromises()
    expect(wrapper.find('[data-testid="login-page"]').exists()).toBe(true)
    expect(wrapper.find('[data-testid="navbar"]').exists()).toBe(false)

    // Authenticated
    wrapper = factory({ isAuthenticated: true, isLoading: false, route: '/dashboard' })
    await flushPromises()
    expect(wrapper.find('[data-testid="navbar"]').exists()).toBe(true)
    expect(wrapper.find('[data-testid="sidebar"]').exists()).toBe(true)
  })
})
