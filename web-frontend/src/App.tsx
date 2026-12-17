import { useCallback, useEffect, useMemo, useState } from 'react';
import { LogOut, Package, Search, ShoppingBag, ShoppingCart, Sparkles, Store } from 'lucide-react';
import { addToCart, fetchCart, removeFromCart } from './api/cart';
import { fetchProducts } from './api/products';
import type { CartResponse, Product } from './api/types';
import { AuthModal } from './components/AuthModal';
import { CartModal } from './components/CartModal';
import { OrdersModal } from './components/OrdersModal';
import { useAuth } from './context/AuthContext';

const CARD_GRADIENTS = [
  'from-indigo-500/10 via-sky-500/10 to-cyan-500/10',
  'from-violet-500/10 via-fuchsia-500/10 to-pink-500/10',
  'from-emerald-500/10 via-teal-500/10 to-cyan-500/10',
  'from-amber-500/10 via-orange-500/10 to-rose-500/10',
  'from-slate-500/10 via-zinc-500/10 to-neutral-500/10',
];

function getGradient(index: number) {
  return CARD_GRADIENTS[index % CARD_GRADIENTS.length];
}

function App() {
  const { user, isAuthenticated, logout } = useAuth();
  const [products, setProducts] = useState<Product[]>([]);
  const [cart, setCart] = useState<CartResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('All');
  const [showAuthModal, setShowAuthModal] = useState(false);
  const [showCartModal, setShowCartModal] = useState(false);
  const [showOrdersModal, setShowOrdersModal] = useState(false);
  const [addingId, setAddingId] = useState<string | null>(null);

  const loadProducts = useCallback(async () => {
    try {
      const res = await fetchProducts(0, 50);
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

  const categories = useMemo(() => {
    const names = Array.from(
      new Set(products.map((p) => p.categoryName).filter((c): c is string => Boolean(c)))
    );
    return ['All', ...names];
  }, [products]);

  const filteredProducts = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return products.filter((p) => {
      const matchesCategory =
        selectedCategory === 'All' || (p.categoryName ?? '') === selectedCategory;
      const matchesSearch =
        !q ||
        p.name.toLowerCase().includes(q) ||
        p.description.toLowerCase().includes(q);
      return matchesCategory && matchesSearch;
    });
  }, [products, searchQuery, selectedCategory]);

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
    <div className="min-h-screen bg-[#f6f7fb] text-slate-900">
      {/* Sticky Glass Header */}
      <header className="sticky top-0 z-30 border-b border-slate-200/80 bg-white/80 backdrop-blur-md">
        <div className="mx-auto flex max-w-7xl items-center justify-between gap-4 px-4 py-3.5 sm:px-6">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-gradient-to-br from-slate-900 to-indigo-700 text-white shadow-sm">
              <Store className="h-5 w-5" />
            </div>
            <div>
              <span className="block text-base font-bold leading-tight tracking-tight text-slate-900">
                Nexus Commerce
              </span>
              <span className="block text-[11px] font-medium text-slate-500">
                Curated Tech & Desk Essentials
              </span>
            </div>
          </div>

          <div className="flex items-center gap-2 sm:gap-3">
            {isAuthenticated ? (
              <>
                <button
                  onClick={() => setShowOrdersModal(true)}
                  className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3.5 py-2 text-sm font-medium text-slate-700 shadow-2xs transition hover:border-slate-300 hover:bg-slate-50"
                >
                  <Package className="h-4 w-4 text-slate-500" />
                  <span className="hidden sm:inline">My Orders</span>
                </button>

                <button
                  onClick={() => setShowCartModal(true)}
                  className="inline-flex items-center gap-2 rounded-xl bg-slate-900 px-3.5 py-2 text-sm font-medium text-white shadow-xs transition hover:bg-indigo-600"
                >
                  <ShoppingCart className="h-4 w-4" />
                  <span className="hidden sm:inline">Cart</span>
                  <span className="rounded-full bg-white/20 px-2 py-0.5 text-xs font-semibold">
                    {cart?.totalItems ?? 0}
                  </span>
                </button>

                <span className="hidden rounded-lg bg-slate-100 px-2.5 py-1.5 text-xs font-medium text-slate-700 md:inline">
                  {user?.fullName}
                </span>

                <button
                  onClick={logout}
                  title="Logout"
                  className="inline-flex items-center rounded-xl border border-slate-200 bg-white p-2 text-slate-500 transition hover:bg-red-50 hover:text-red-600"
                >
                  <LogOut className="h-4 w-4" />
                </button>
              </>
            ) : (
              <button
                onClick={() => setShowAuthModal(true)}
                className="rounded-xl bg-slate-900 px-4 py-2 text-sm font-semibold text-white shadow-xs transition hover:bg-indigo-600"
              >
                Sign In / Register
              </button>
            )}
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-4 py-8 sm:px-6">
        {/* Modern Hero Banner */}
        <section className="relative mb-8 overflow-hidden rounded-3xl bg-gradient-to-br from-slate-950 via-slate-900 to-indigo-950 px-6 py-10 text-white shadow-lg sm:px-10 sm:py-12">
          <div className="pointer-events-none absolute -right-16 -top-16 h-64 w-64 rounded-full bg-indigo-500/20 blur-3xl" />
          <div className="pointer-events-none absolute -bottom-20 left-1/3 h-64 w-64 rounded-full bg-cyan-500/15 blur-3xl" />

          <div className="relative max-w-2xl">
            <span className="mb-4 inline-flex items-center gap-1.5 rounded-full border border-white/15 bg-white/10 px-3 py-1 text-xs font-medium text-indigo-200 backdrop-blur-sm">
              <Sparkles className="h-3.5 w-3.5" />
              Powered by Kotlin Spring Boot 3 · PostgreSQL · Redis
            </span>
            <h1 className="text-3xl font-bold tracking-tight sm:text-4xl">
              Upgrade your workspace with curated gear.
            </h1>
            <p className="mt-3 text-sm leading-relaxed text-slate-300 sm:text-base">
              Real-time inventory backed by optimistic locking and idempotent checkout — browse {products.length} handpicked products.
            </p>
          </div>
        </section>

        {/* Search & Category Filters */}
        <div className="mb-8 flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
          <div className="relative w-full sm:max-w-sm">
            <Search className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search products..."
              className="w-full rounded-xl border border-slate-200 bg-white py-2.5 pl-10 pr-4 text-sm text-slate-900 shadow-2xs transition placeholder:text-slate-400 focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-500/20"
            />
          </div>

          {categories.length > 1 && (
            <div className="flex flex-wrap gap-2">
              {categories.map((cat) => (
                <button
                  key={cat}
                  onClick={() => setSelectedCategory(cat)}
                  className={`rounded-full px-3.5 py-1.5 text-xs font-semibold transition ${
                    selectedCategory === cat
                      ? 'bg-slate-900 text-white shadow-xs'
                      : 'border border-slate-200 bg-white text-slate-600 hover:border-slate-300 hover:text-slate-900'
                  }`}
                >
                  {cat}
                </button>
              ))}
            </div>
          )}
        </div>

        {/* Loading Skeletons */}
        {loading && (
          <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
            {[1, 2, 3, 4, 5, 6, 7, 8].map((n) => (
              <div key={n} className="h-72 animate-pulse rounded-2xl border border-slate-200 bg-white" />
            ))}
          </div>
        )}

        {error && (
          <div className="rounded-2xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">
            Error: {error}
          </div>
        )}

        {/* Empty Search State */}
        {!loading && !error && filteredProducts.length === 0 && (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white py-16 text-center">
            <ShoppingBag className="mx-auto mb-3 h-10 w-10 text-slate-300" />
            <p className="text-sm font-medium text-slate-600">No products match your search.</p>
            <button
              onClick={() => {
                setSearchQuery('');
                setSelectedCategory('All');
              }}
              className="mt-3 text-sm font-semibold text-indigo-600 hover:text-indigo-700"
            >
              Reset filters
            </button>
          </div>
        )}

        {/* Product Grid */}
        {!loading && !error && filteredProducts.length > 0 && (
          <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
            {filteredProducts.map((product, index) => (
              <article
                key={product.id}
                className="group flex flex-col justify-between overflow-hidden rounded-2xl border border-slate-200/80 bg-white shadow-2xs transition duration-200 hover:-translate-y-0.5 hover:border-indigo-200 hover:shadow-lg"
              >
                <div>
                  {/* Visual Card Header */}
                  <div
                    className={`relative flex h-32 items-center justify-center bg-gradient-to-br ${getGradient(index)}`}
                  >
                    <ShoppingBag className="h-10 w-10 text-slate-700/30 transition duration-300 group-hover:scale-110 group-hover:text-indigo-600/50" />
                    {product.categoryName && (
                      <span className="absolute left-3 top-3 rounded-full bg-white/90 px-2.5 py-0.5 text-[11px] font-semibold text-slate-700 shadow-2xs backdrop-blur-xs">
                        {product.categoryName}
                      </span>
                    )}
                    <span
                      className={`absolute right-3 top-3 rounded-full px-2.5 py-0.5 text-[11px] font-semibold ${
                        product.stockQuantity > 0
                          ? 'bg-emerald-500/15 text-emerald-800'
                          : 'bg-red-500/15 text-red-700'
                      }`}
                    >
                      {product.stockQuantity > 0 ? `${product.stockQuantity} left` : 'Sold out'}
                    </span>
                  </div>

                  {/* Card Body */}
                  <div className="p-5 pb-2">
                    <h2 className="line-clamp-1 text-base font-semibold text-slate-900">
                      {product.name}
                    </h2>
                    <p className="mt-1.5 line-clamp-2 text-xs leading-relaxed text-slate-500">
                      {product.description}
                    </p>
                  </div>
                </div>

                {/* Card Footer */}
                <div className="flex items-center justify-between gap-3 p-5 pt-4">
                  <span className="text-lg font-bold tracking-tight text-slate-900">
                    €{product.price.toFixed(2)}
                  </span>
                  <button
                    onClick={() => handleAddToCart(product.id)}
                    disabled={product.stockQuantity === 0 || addingId === product.id}
                    className="inline-flex items-center gap-1.5 rounded-xl bg-slate-900 px-3.5 py-2 text-xs font-semibold text-white transition hover:bg-indigo-600 disabled:cursor-not-allowed disabled:bg-slate-200 disabled:text-slate-400"
                  >
                    <ShoppingCart className="h-3.5 w-3.5" />
                    {addingId === product.id ? 'Adding...' : 'Add'}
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
      {showOrdersModal && <OrdersModal onClose={() => setShowOrdersModal(false)} />}
    </div>
  );
}

export default App;
