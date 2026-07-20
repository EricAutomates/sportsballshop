import { Link, useNavigate } from "react-router-dom";
import { useCart } from "../context/CartContext.jsx";

export default function CartPage() {
  const { items, updateQuantity, removeItem, totalPrice } = useCart();
  const navigate = useNavigate();

  if (items.length === 0) {
    return (
      <div className="empty-state">
        <p className="display-xl empty-state-title">Your cart is empty</p>
        <p className="hero-sub">Go find a ball worth taking home.</p>
        <Link to="/" className="btn btn-primary">
          Browse the shop
        </Link>
      </div>
    );
  }

  return (
    <div className="cart-page">
      <span className="eyebrow">Cart</span>
      <h1 className="display-xl">Your cart</h1>

      <div className="cart-list">
        {items.map((item) => (
          <div key={item.productId} className="cart-row card">
            <div className="cart-row-info">
              <span className="cart-row-name">{item.name}</span>
              <span className="mono-price cart-row-unit">${item.price.toFixed(2)} each</span>
            </div>

            <div className="qty-stepper qty-stepper-sm">
              <button
                type="button"
                onClick={() => updateQuantity(item.productId, item.quantity - 1)}
                aria-label={`Decrease quantity of ${item.name}`}
              >
                −
              </button>
              <input
                type="number"
                min="1"
                value={item.quantity}
                onChange={(e) => updateQuantity(item.productId, Math.max(1, Number(e.target.value) || 1))}
                aria-label={`Quantity of ${item.name}`}
              />
              <button
                type="button"
                onClick={() => updateQuantity(item.productId, item.quantity + 1)}
                aria-label={`Increase quantity of ${item.name}`}
              >
                +
              </button>
            </div>

            <span className="mono-price cart-row-subtotal">
              ${(item.price * item.quantity).toFixed(2)}
            </span>

            <button
              type="button"
              className="btn btn-ghost btn-sm"
              onClick={() => removeItem(item.productId)}
              aria-label={`Remove ${item.name} from cart`}
            >
              Remove
            </button>
          </div>
        ))}
      </div>

      <div className="cart-summary card">
        <div className="cart-summary-row">
          <span>Total</span>
          <span className="mono-price cart-summary-total">${totalPrice.toFixed(2)}</span>
        </div>
        <button type="button" className="btn btn-primary btn-block" onClick={() => navigate("/checkout")}>
          Proceed to checkout
        </button>
      </div>
    </div>
  );
}
