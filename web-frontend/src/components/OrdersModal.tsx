import { useEffect, useState } from 'react';
import { Package, X } from 'lucide-react';
import { fetchMyOrders } from '../api/orders';
import type { OrderResponse } from '../api/types';

interface OrdersModalProps {
  onClose: () => void;
}

export function OrdersModal({ onClose }: OrdersModalProps) {
  const [orders, setOrders] = useState<OrderResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchMyOrders()
      .then(setOrders)
      .catch(() => setError('Failed to load your orders.'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
      <div className="max-h-[85vh] w-full max-w-2xl overflow-y-auto rounded-2xl bg-white p-6 shadow-xl">
        <div className="mb-5 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Package className="h-5 w-5 text-slate-700" />
            <h2 className="text-xl font-semibold text-slate-900">My Orders</h2>
          </div>
          <button
            onClick={onClose}
            className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-slate-600"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        {loading && <p className="py-8 text-center text-sm text-slate-500">Loading order history...</p>}
        {error && (
          <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
            {error}
          </div>
        )}
        {!loading && !error && orders.length === 0 && (
          <p className="py-8 text-center text-sm text-slate-500">You have not placed any orders yet.</p>
        )}

        {!loading && !error && orders.length > 0 && (
          <div className="flex flex-col gap-3">
            {orders.map((order) => (
              <div
                key={order.orderNumber}
                className="rounded-xl border border-slate-200 bg-slate-50 p-4"
              >
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div>
                    <span className="font-mono text-sm font-semibold text-slate-900">
                      {order.orderNumber}
                    </span>
                    {order.createdAt && (
                      <span className="ml-2 text-xs text-slate-500">
                        {new Date(order.createdAt).toLocaleString()}
                      </span>
                    )}
                  </div>
                  <div className="flex items-center gap-3">
                    <span className="rounded-full bg-emerald-100 px-2.5 py-0.5 text-xs font-semibold text-emerald-700">
                      {order.status}
                    </span>
                    {typeof order.totalAmount === 'number' && (
                      <span className="text-sm font-bold text-slate-900">
                        €{order.totalAmount.toFixed(2)}
                      </span>
                    )}
                  </div>
                </div>

                {order.items && order.items.length > 0 && (
                  <ul className="mt-3 space-y-1 border-t border-slate-200 pt-2 text-xs text-slate-600">
                    {order.items.map((item, idx) => (
                      <li key={`${order.orderNumber}-${idx}`} className="flex justify-between">
                        <span>
                          {item.quantity} × {item.productName}
                        </span>
                        <span>€{(item.subtotal ?? item.unitPrice * item.quantity).toFixed(2)}</span>
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
