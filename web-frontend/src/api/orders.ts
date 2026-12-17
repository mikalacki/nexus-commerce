import { apiClient } from './client';
import type { CheckoutRequest, OrderResponse } from './types';

export async function checkoutOrder(
  payload: CheckoutRequest,
  idempotencyKey: string
): Promise<OrderResponse> {
  const { data } = await apiClient.post<OrderResponse>('/orders/checkout', payload, {
    headers: {
      'Idempotency-Key': idempotencyKey,
    },
  });
  return data;
}

export async function fetchMyOrders(): Promise<OrderResponse[]> {
  const { data } = await apiClient.get<OrderResponse[] | { items: OrderResponse[] }>('/orders');
  if (Array.isArray(data)) {
    return data;
  }
  return data.items ?? [];
}
