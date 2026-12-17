import { useState, type FormEvent } from 'react';
import axios from 'axios';
import { CheckCircle2, Trash2, X } from 'lucide-react';
import { checkoutOrder } from '../api/orders';
import type { CartResponse, OrderResponse } from '../api/types';

interface CartModalProps {
  cart: CartResponse | null;
  onClose: () => void;
  onRemoveItem: (productId: string) => Promise<void>;
  onCheckoutSuccess: () => Promise<void>;
}

export function CartModal({ cart, onClose, onRemoveItem, onCheckoutSuccess }: CartModalProps) {
  const [fullName, setFullName] = useState('');
  const [street, setStreet] = useState('');
  const [city, setCity] = useState('Novi Sad');
  const [postalCode, setPostalCode] = useState('21000');
  const [country, setCountry] = useState('RS');
  const [phone, setPhone] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [order, setOrder] = useState<OrderResponse | null>(null);

  const handleCheckout = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    const idempotencyKey = `web-${crypto.randomUUID()}`;

    try {
      const res = await checkoutOrder(
        {
          shippingAddress: { fullName, street, city, postalCode, country, phone },
        },
        idempotencyKey
      );
      setOrder(res);
      await onCheckoutSuccess();
    } catch (err) {
      if (axios.isAxiosError(err)) {
        if (err.response?.status === 409) {
          setError('Conflict: stock was updated by another transaction. Please refresh and try again.');
        } else {
          const msg = err.response?.data?.detail || err.response?.data?.message;
          setError(msg || 'Checkout failed. Please check your details.');
        }
      } else {
        setError('Unexpected error occurred during checkout.');
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
      <div className="max-h-[90vh] w-full max-w-lg overflow-y-auto rounded-2xl bg-white p-6 shadow-xl">
        <div className="mb-5 flex items-center justify-between">
          <h2 className="text-xl font-semibold text-slate-900">Shopping Cart</h2>
          <button
            onClick={onClose}
            className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-slate-600"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        {order ? (
          <div className="rounded-xl border border-emerald-200 bg-emerald-50 p-5 text-center">
            <CheckCircle2 className="mx-auto mb-2 h-10 w-10 text-emerald-600" />
            <h3 className="text-lg font-semibold text-emerald-900">Order Confirmed!</h3>
            <p className="mt-2 text-sm text-emerald-800">
              Order Number: <span className="font-mono font-semibold">{order.orderNumber}</span>
            </p>
            <p className="text-sm text-emerald-800">
              Status: <span className="font-semibold">{order.status}</span>
            </p>
            <button
              onClick={onClose}
              className="mt-4 rounded-lg bg-emerald-600 px-5 py-2 text-sm font-medium text-white hover:bg-emerald-700"
            >
              Continue Shopping
            </button>
          </div>
        ) : !cart || cart.items.length === 0 ? (
          <p className="py-8 text-center text-sm text-slate-500">Your cart is empty.</p>
        ) : (
          <>
            <div className="mb-5 divide-y divide-slate-200">
              {cart.items.map((item) => (
                <div key={item.productId} className="flex items-center justify-between py-3">
                  <div>
                    <div className="font-medium text-slate-900">{item.productName}</div>
                    <div className="text-xs text-slate-500">
                      {item.quantity} × €{item.unitPrice.toFixed(2)}
                    </div>
                  </div>
                  <div className="flex items-center gap-3">
                    <span className="font-semibold text-slate-900">€{item.subtotal.toFixed(2)}</span>
                    <button
                      onClick={() => onRemoveItem(item.productId)}
                      title="Remove item"
                      className="rounded-md p-1.5 text-slate-400 hover:bg-red-50 hover:text-red-600"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              ))}
              <div className="flex items-center justify-between pt-3 text-base font-bold text-slate-900">
                <span>Total</span>
                <span>€{cart.totalAmount.toFixed(2)}</span>
              </div>
            </div>

            {error && (
              <div className="mb-4 rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
                {error}
              </div>
            )}

            <form onSubmit={handleCheckout} className="flex flex-col gap-2.5">
              <h3 className="text-sm font-semibold text-slate-900">Shipping Address</h3>
              <input
                type="text"
                placeholder="Full Name"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                required
                className="rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-slate-900 focus:outline-none"
              />
              <input
                type="text"
                placeholder="Street Address"
                value={street}
                onChange={(e) => setStreet(e.target.value)}
                required
                className="rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-slate-900 focus:outline-none"
              />
              <div className="grid grid-cols-3 gap-2">
                <input
                  type="text"
                  placeholder="City"
                  value={city}
                  onChange={(e) => setCity(e.target.value)}
                  required
                  className="col-span-2 rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-slate-900 focus:outline-none"
                />
                <input
                  type="text"
                  placeholder="Postal"
                  value={postalCode}
                  onChange={(e) => setPostalCode(e.target.value)}
                  required
                  className="rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-slate-900 focus:outline-none"
                />
              </div>
              <div className="grid grid-cols-3 gap-2">
                <input
                  type="text"
                  placeholder="RS"
                  value={country}
                  onChange={(e) => setCountry(e.target.value)}
                  required
                  className="rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-slate-900 focus:outline-none"
                />
                <input
                  type="text"
                  placeholder="Phone (+381...)"
                  value={phone}
                  onChange={(e) => setPhone(e.target.value)}
                  required
                  className="col-span-2 rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-slate-900 focus:outline-none"
                />
              </div>
              <button
                type="submit"
                disabled={submitting}
                className="mt-2 rounded-lg bg-blue-600 py-2.5 text-sm font-semibold text-white transition hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-60"
              >
                {submitting ? 'Processing order...' : `Place Order (€${cart.totalAmount.toFixed(2)})`}
              </button>
            </form>
          </>
        )}
      </div>
    </div>
  );
}
