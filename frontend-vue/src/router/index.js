import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

// Layouts
import MainLayout from '../components/layout/MainLayout.vue'

// Views
const LoginView = () => import('../views/LoginView.vue')
const DashboardView = () => import('../views/DashboardView.vue')
const ProductListView = () => import('../views/ProductListView.vue')
const InventoryView = () => import('../views/InventoryView.vue')
const SupplierListView = () => import('../views/SupplierListView.vue')
const LocationListView = () => import('../views/LocationListView.vue')
const NotFoundView = () => import('../views/NotFoundView.vue')

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/login',
            name: 'login',
            component: LoginView,
            meta: { requiresAuth: false }
        },
        {
            path: '/',
            component: MainLayout,
            meta: { requiresAuth: true },
            children: [
                {
                    path: '',
                    name: 'dashboard',
                    component: DashboardView
                },
                {
                    path: 'products',
                    name: 'products',
                    component: ProductListView
                },
                {
                    path: 'inventory',
                    name: 'inventory',
                    component: InventoryView
                },
                {
                    path: 'suppliers',
                    name: 'suppliers',
                    component: SupplierListView
                },
                {
                    path: 'locations',
                    name: 'locations',
                    component: LocationListView
                }
            ]
        },
        {
            path: '/:pathMatch(.*)*',
            name: 'not-found',
            component: NotFoundView,
            meta: { requiresAuth: false }
        }
    ]
})

router.beforeEach((to, from, next) => {
    const authStore = useAuthStore()
    const requiresAuth = to.matched.some(record => record.meta.requiresAuth)

    if (requiresAuth && !authStore.isAuthenticated) {
        next({ name: 'login', query: { redirect: to.fullPath } })
    } else if (to.name === 'login' && authStore.isAuthenticated) {
        next({ name: 'dashboard' })
    } else {
        next()
    }
})

export default router
