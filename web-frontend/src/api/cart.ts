import { apiClient } from './client';
import type { CartResponse } from './types';

export async function fetchCart(): Promise<CartResponse> {
  const { data } = await apiClient.get<CartResponse>('/cart');
  return data;
}

export async function addToCart(productId: string, quantity = 1): Promise<CartResponse> {
  const { data } = await apiClient.post<CartResponse>('/cart/items', {
    productId,
    quantity,
  });
  return data;
}

export async function removeFromCart(productId: string): Promise<CartResponse> {
  const { data } = await apiClient.delete<CartResponse>(`/cart/items/${productId}`);
  return data;
}
