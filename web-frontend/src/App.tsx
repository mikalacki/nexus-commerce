import { useCallback, useEffect, useState } from 'react';
import { addToCart, fetchCart, removeFromCart } from './api/cart';
import { fetchProducts } from './api/products';
import type { CartResponse, Product } from './api/types';
import { AuthModal } from './components/AuthModal';
import { CartModal } from './components/CartModal';
import { useAuth } from './context/AuthContext';

function App() {
  const { user, isAuthenticated, logout } = useAuth();
  const [products, setProducts] = useState<Product[]>([]);
  const [cart, setCart] = useState<CartResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [showAuthModal, setShowAuthModal] = useState(false);
  const [showCartModal, setShowCartModal] = useState(false);
  const [addingId, setAddingId] = useState<string | null>(null);

  const loadProducts = useCallback(async () => {
    try {
      const res = await fetchProducts();
      setProducts(res.items);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load products');
    } finally {
      setLoading(false);
    }
  }, []);

  const loadCart = useCallback(async () => {
    if (!isAuthenticated) {
      setCart(null);
      return;
    }
    try {
      const data = await fetchCart();
      setCart(data);
    } catch {
      setCart(null);
    }
  }, [isAuthenticated]);

  useEffect(() => {
    loadProducts();
  }, [loadProducts]);

  useEffect(() => {
    loadCart();
  }, [loadCart]);

  const handleAddToCart = async (productId: string) => {
    if (!isAuthenticated) {
      setShowAuthModal(true);
      return;
    }
    setAddingId(productId);
    try {
      const updated = await addToCart(productId, 1);
      setCart(updated);
    } finally {
      setAddingId(null);
    }
  };

  const handleRemoveFromCart = async (productId: string) => {
    const updated = await removeFromCart(productId);
    setCart(updated);
  };

  const handleCheckoutSuccess = async () => {
    await Promise.all([loadCart(), loadProducts()]);
  };

  return (
    <div style={{ maxWidth: '960px', margin: '0 auto', padding: '1.5rem 2rem', fontFamily: 'system-ui, sans-serif' }}>
      <header
        style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          paddingBottom: '1rem',
          marginBottom: '1.5rem',
          borderBottom: '1px solid #e2e8f0',
        }}
      >
        <h1 style={{ margin: 0, fontSize: '1.5rem' }}>Nexus Commerce</h1>

        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          {isAuthenticated && (
            <button
              onClick={() => setShowCartModal(true)}
              style={{
                padding: '0.45rem 0.9rem',
                borderRadius: '6px',
                border: '1px solid #0f172a',
                background: '#f8fafc',
                fontWeight: 600,
                cursor: 'pointer',
              }}
            >
              Cart ({cart?.totalItems ?? 0})
            </button>
          )}

          {isAuthenticated ? (
            <>
              <span style={{ fontSize: '0.9rem', color: '#334155' }}>
                {user?.fullName}
              </span>
              <button
                onClick={logout}
                style={{
                  padding: '0.45rem 0.9rem',
                  borderRadius: '6px',
                  border: '1px solid #cbd5e1',
                  background: '#fff',
                  cursor: 'pointer',
                }}
              >
                Logout
              </button>
            </>
          ) : (
            <button
              onClick={() => setShowAuthModal(true)}
              style={{
                padding: '0.5rem 1rem',
                borderRadius: '6px',
                border: 'none',
                background: '#0f172a',
                color: '#fff',
                fontWeight: 500,
                cursor: 'pointer',
              }}
            >
              Sign In / Register
            </button>
          )}
        </div>
      </header>

      <main>
        {loading && <div>Loading catalog...</div>}
        {error && <div style={{ color: 'crimson' }}>Error: {error}</div>}
        {!loading && !error && (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(240px, 1fr))', gap: '1rem' }}>
            {products.map((product) => (
              <article
                key={product.id}
                style={{
                  border: '1px solid #e2e8f0',
                  borderRadius: '8px',
                  padding: '1rem',
                  display: 'flex',
                  flexDirection: 'column',
                  justifyContent: 'space-between',
                }}
              >
                <div>
                  <h2 style={{ margin: '0 0 0.5rem', fontSize: '1.1rem' }}>{product.name}</h2>
                  <p style={{ color: '#475569', fontSize: '0.9rem' }}>{product.description}</p>
                </div>

                <div style={{ marginTop: '1rem' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontWeight: 600, marginBottom: '0.75rem' }}>
                    <span>€{product.price.toFixed(2)}</span>
                    <span style={{ color: product.stockQuantity > 0 ? '#16a34a' : '#dc2626' }}>
                      {product.stockQuantity > 0 ? `${product.stockQuantity} in stock` : 'Out of stock'}
                    </span>
                  </div>
                  <button
                    onClick={() => handleAddToCart(product.id)}
                    disabled={product.stockQuantity === 0 || addingId === product.id}
                    style={{
                      width: '100%',
                      padding: '0.55rem',
                      borderRadius: '6px',
                      border: 'none',
                      background: product.stockQuantity === 0 ? '#cbd5e1' : '#0f172a',
                      color: '#fff',
                      fontWeight: 500,
                      cursor: product.stockQuantity === 0 ? 'not-allowed' : 'pointer',
                    }}
                  >
                    {addingId === product.id ? 'Adding...' : 'Add to Cart'}
                  </button>
                </div>
              </article>
            ))}
          </div>
        )}
      </main>

      {showAuthModal && <AuthModal onClose={() => setShowAuthModal(false)} />}
      {showCartModal && (
        <CartModal
          cart={cart}
          onClose={() => setShowCartModal(false)}
          onRemoveItem={handleRemoveFromCart}
          onCheckoutSuccess={handleCheckoutSuccess}
        />
      )}
    </div>
  );
}

export default App;
