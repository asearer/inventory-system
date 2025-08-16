/inventory-system/frontend-vue/tests/Login.spec.js
import { mount } from '@vue/test-utils'
import Login from '@/components/auth/Login.vue'
import { useAuthStore } from '@/stores/auth'
import { nextTick } from 'vue'

// Mock Pinia store
jest.mock('@/stores/auth', () => ({
  useAuthStore: jest.fn(),
}))

// Mock toast
jest.mock('vue-toastification', () => ({
  useToast: () => ({
    success: jest.fn(),
  }),
}))

describe('Login.vue', () => {
  let loginMock, registerMock

  beforeEach(() => {
    loginMock = jest.fn()
    registerMock = jest.fn()
    useAuthStore.mockReturnValue({
      login: loginMock,
      register: registerMock,
      isLoading: false,
      logout: jest.fn(),
    })
  })

  afterEach(() => {
    jest.clearAllMocks()
  })

  it('renders login form by default', () => {
    const wrapper = mount(Login)
    expect(wrapper.find('h2').text()).toContain('Sign in to your account')
    expect(wrapper.find('form').exists()).toBe(true)
    expect(wrapper.find('input#username').exists()).toBe(true)
    expect(wrapper.find('input#password').exists()).toBe(true)
  })

  it('toggles to register form when button is clicked', async () => {
    const wrapper = mount(Login)
    await wrapper.find('button').trigger('click')
    expect(wrapper.find('form').text()).toContain('First Name')
    expect(wrapper.find('form').text()).toContain('Create account')
  })

  it('shows error if login fields are empty', async () => {
    const wrapper = mount(Login)
    await wrapper.find('form').trigger('submit.prevent')
    await nextTick()
    expect(wrapper.html()).toContain('Please enter both username and password')
    expect(loginMock).not.toHaveBeenCalled()
  })

  it('calls login with correct credentials', async () => {
    const wrapper = mount(Login)
    await wrapper.find('input#username').setValue('admin')
    await wrapper.find('input#password').setValue('admin123')
    await wrapper.find('form').trigger('submit.prevent')
    expect(loginMock).toHaveBeenCalledWith({ username: 'admin', password: 'admin123' })
  })

  it('shows error if login fails', async () => {
    loginMock.mockRejectedValueOnce({ response: { data: { message: 'Invalid credentials' } } })
    const wrapper = mount(Login)
    await wrapper.find('input#username').setValue('admin')
    await wrapper.find('input#password').setValue('wrongpass')
    await wrapper.find('form').trigger('submit.prevent')
    await nextTick()
    expect(wrapper.html()).toContain('Invalid credentials')
  })

  it('shows error if register fields are empty', async () => {
    const wrapper = mount(Login)
    await wrapper.find('button').trigger('click') // Switch to register
    await wrapper.find('form').trigger('submit.prevent')
    await nextTick()
    expect(wrapper.html()).toContain('Please fill in all required fields')
    expect(registerMock).not.toHaveBeenCalled()
  })

  it('shows error if passwords do not match on register', async () => {
    const wrapper = mount(Login)
    await wrapper.find('button').trigger('click')
    await wrapper.find('input#reg_username').setValue('newuser')
    await wrapper.find('input#reg_email').setValue('test@example.com')
    await wrapper.find('input#reg_password').setValue('password1')
    await wrapper.find('input#confirm_password').setValue('password2')
    await wrapper.find('form').trigger('submit.prevent')
    await nextTick()
    expect(wrapper.html()).toContain('Passwords do not match')
    expect(registerMock).not.toHaveBeenCalled()
  })

  it('shows error if password is too short on register', async () => {
    const wrapper = mount(Login)
    await wrapper.find('button').trigger('click')
    await wrapper.find('input#reg_username').setValue('newuser')
    await wrapper.find('input#reg_email').setValue('test@example.com')
    await wrapper.find('input#reg_password').setValue('123')
    await wrapper.find('input#confirm_password').setValue('123')
    await wrapper.find('form').trigger('submit.prevent')
    await nextTick()
    expect(wrapper.html()).toContain('Password must be at least 6 characters long')
    expect(registerMock).not.toHaveBeenCalled()
  })

  it('calls register with correct data', async () => {
    const wrapper = mount(Login)
    await wrapper.find('button').trigger('click')
    await wrapper.find('input#reg_username').setValue('newuser')
    await wrapper.find('input#reg_email').setValue('test@example.com')
    await wrapper.find('input#reg_password').setValue('password123')
    await wrapper.find('input#confirm_password').setValue('password123')
    await wrapper.find('form').trigger('submit.prevent')
    expect(registerMock).toHaveBeenCalledWith({
      username: 'newuser',
      email: 'test@example.com',
      password: 'password123',
      first_name: null,
      last_name: null,
    })
  })

  it('shows error if register fails', async () => {
    registerMock.mockRejectedValueOnce({ response: { data: { message: 'Username already exists' } } })
    const wrapper = mount(Login)
    await wrapper.find('button').trigger('click')
    await wrapper.find('input#reg_username').setValue('admin')
    await wrapper.find('input#reg_email').setValue('admin@example.com')
    await wrapper.find('input#reg_password').setValue('password123')
    await wrapper.find('input#confirm_password').setValue('password123')
    await wrapper.find('form').trigger('submit.prevent')
    await nextTick()
    expect(wrapper.html()).toContain('Username already exists')
  })

  it('fills demo credentials when button is clicked', async () => {
    const wrapper = mount(Login)
    await wrapper.find('button:contains("Use demo credentials")').trigger('click')
    expect(wrapper.find('input#username').element.value).toBe('admin')
    expect(wrapper.find('input#password').element.value).toBe('admin123')
  })

  it('shows/hides password when eye icon is clicked', async () => {
    const wrapper = mount(Login)
    const passwordInput = wrapper.find('input#password')
    expect(passwordInput.attributes('type')).toBe('password')
    await wrapper.findAll('button').find(btn => btn.html().includes('EyeIcon')).trigger('click')
    await nextTick()
    expect(passwordInput.attributes('type')).toBe('text')
  })

  it('shows/hides register password when eye icon is clicked', async () => {
    const wrapper = mount(Login)
    await wrapper.find('button').trigger('click')
    const regPasswordInput = wrapper.find('input#reg_password')
    expect(regPasswordInput.attributes('type')).toBe('password')
    await wrapper.findAll('button').find(btn => btn.html().includes('EyeIcon')).trigger('click')
    await nextTick()
    expect(regPasswordInput.attributes('type')).toBe('text')
  })
})
