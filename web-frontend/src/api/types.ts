export interface Product {
  id: string;
  name: string;
  description: string;
  price: number;
  stockQuantity: number;
  categoryName?: string;
}

export interface ProductPageResponse {
  items: Product[];
  totalElements: number;
  totalPages: number;
  page: number;
}

export interface AuthUser {
  email: string;
  fullName: string;
}

export interface AuthResponse {
  accessToken: string;
  email?: string;
  fullName?: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  fullName: string;
}

export interface CartItem {
  productId: string;
  productName: string;
  unitPrice: number;
  quantity: number;
  subtotal: number;
}

export interface CartResponse {
  items: CartItem[];
  totalItems: number;
  totalAmount: number;
}

export interface ShippingAddress {
  fullName: string;
  street: string;
  city: string;
  postalCode: string;
  country: string;
  phone: string;
}

export interface CheckoutRequest {
  shippingAddress: ShippingAddress;
}

export interface OrderItem {
  productId?: string;
  productName: string;
  unitPrice: number;
  quantity: number;
  subtotal?: number;
}

export interface OrderResponse {
  id?: string;
  orderNumber: string;
  status: string;
  totalAmount?: number;
  createdAt?: string;
  items?: OrderItem[];
}
