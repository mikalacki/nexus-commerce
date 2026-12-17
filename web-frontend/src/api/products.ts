import { apiClient } from './client';
import type { ProductPageResponse } from './types';

export async function fetchProducts(page = 0, size = 50): Promise<ProductPageResponse> {
  const { data } = await apiClient.get<ProductPageResponse>('/products', {
    params: { page, size },
  });
  return data;
}
