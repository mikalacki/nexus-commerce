import { useState, type FormEvent } from 'react';
import axios from 'axios';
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
    <div
      style={{
        position: 'fixed',
        inset: 0,
        background: 'rgba(15, 23, 42, 0.5)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        zIndex: 50,
        padding: '1rem',
      }}
    >
      <div
        style={{
          background: '#fff',
          borderRadius: '12px',
          padding: '1.5rem',
          width: '100%',
          maxWidth: '480px',
          maxHeight: '90vh',
          overflowY: 'auto',
          boxShadow: '0 20px 25px -5px rgba(0,0,0,0.1)',
        }}
      >
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
          <h2 style={{ margin: 0 }}>Shopping Cart</h2>
          <button
            onClick={onClose}
            style={{ background: 'none', border: 'none', fontSize: '1.25rem', cursor: 'pointer' }}
          >
            ✕
          </button>
        </div>

        {order ? (
          <div style={{ background: '#f0fdf4', border: '1px solid #bbf7d0', borderRadius: '8px', padding: '1rem' }}>
            <h3 style={{ margin: '0 0 0.5rem', color: '#166534' }}>Order Confirmed!</h3>
            <p style={{ margin: '0.25rem 0' }}>
              Order Number: <strong>{order.orderNumber}</strong>
            </p>
            <p style={{ margin: '0.25rem 0' }}>
              Status: <strong>{order.status}</strong>
            </p>
            <button
              onClick={onClose}
              style={{
                marginTop: '1rem',
                padding: '0.5rem 1rem',
                borderRadius: '6px',
                border: 'none',
                background: '#16a34a',
                color: '#fff',
                cursor: 'pointer',
              }}
            >
              Continue Shopping
            </button>
          </div>
        ) : !cart || cart.items.length === 0 ? (
          <p style={{ color: '#475569' }}>Your cart is empty.</p>
        ) : (
          <>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem', marginBottom: '1rem' }}>
              {cart.items.map((item) => (
                <div
                  key={item.productId}
                  style={{
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    borderBottom: '1px solid #e2e8f0',
                    paddingBottom: '0.5rem',
                  }}
                >
                  <div>
                    <div style={{ fontWeight: 600 }}>{item.productName}</div>
                    <div style={{ fontSize: '0.85rem', color: '#64748b' }}>
                      {item.quantity} × €{item.unitPrice.toFixed(2)}
                    </div>
                  </div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                    <span style={{ fontWeight: 600 }}>€{item.subtotal.toFixed(2)}</span>
                    <button
                      onClick={() => onRemoveItem(item.productId)}
                      style={{
                        background: 'none',
                        border: 'none',
                        color: '#dc2626',
                        cursor: 'pointer',
                        fontSize: '0.85rem',
                      }}
                    >
                      Remove
                    </button>
                  </div>
                </div>
              ))}
              <div style={{ display: 'flex', justifyContent: 'space-between', fontWeight: 700, fontSize: '1.05rem' }}>
                <span>Total</span>
                <span>€{cart.totalAmount.toFixed(2)}</span>
              </div>
            </div>

            {error && (
              <div style={{ color: '#b91c1c', background: '#fef2f2', padding: '0.5rem 0.75rem', borderRadius: '6px', marginBottom: '1rem', fontSize: '0.9rem' }}>
                {error}
              </div>
            )}

            <form onSubmit={handleCheckout} style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem' }}>
              <h3 style={{ margin: '0.5rem 0 0.25rem', fontSize: '1rem' }}>Shipping Address</h3>
              <input
                type="text"
                placeholder="Full Name"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                required
                style={{ padding: '0.55rem', borderRadius: '6px', border: '1px solid #cbd5e1' }}
              />
              <input
                type="text"
                placeholder="Street Address"
                value={street}
                onChange={(e) => setStreet(e.target.value)}
                required
                style={{ padding: '0.55rem', borderRadius: '6px', border: '1px solid #cbd5e1' }}
              />
              <div style={{ display: 'flex', gap: '0.5rem' }}>
                <input
                  type="text"
                  placeholder="City"
                  value={city}
                  onChange={(e) => setCity(e.target.value)}
                  required
                  style={{ flex: 2, padding: '0.55rem', borderRadius: '6px', border: '1px solid #cbd5e1' }}
                />
                <input
                  type="text"
                  placeholder="Postal Code"
                  value={postalCode}
                  onChange={(e) => setPostalCode(e.target.value)}
                  required
                  style={{ flex: 1, padding: '0.55rem', borderRadius: '6px', border: '1px solid #cbd5e1' }}
                />
              </div>
              <div style={{ display: 'flex', gap: '0.5rem' }}>
                <input
                  type="text"
                  placeholder="Country (e.g. RS)"
                  value={country}
                  onChange={(e) => setCountry(e.target.value)}
                  required
                  style={{ flex: 1, padding: '0.55rem', borderRadius: '6px', border: '1px solid #cbd5e1' }}
                />
                <input
                  type="text"
                  placeholder="Phone (+381...)"
                  value={phone}
                  onChange={(e) => setPhone(e.target.value)}
                  required
                  style={{ flex: 2, padding: '0.55rem', borderRadius: '6px', border: '1px solid #cbd5e1' }}
                />
              </div>
              <button
                type="submit"
                disabled={submitting}
                style={{
                  marginTop: '0.5rem',
                  padding: '0.7rem',
                  borderRadius: '6px',
                  border: 'none',
                  background: '#2563eb',
                  color: '#fff',
                  fontWeight: 600,
                  cursor: submitting ? 'not-allowed' : 'pointer',
                }}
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
