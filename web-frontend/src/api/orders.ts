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
