import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useCart } from "../context/CartContext.jsx";
import { api } from "../api.js";

export default function CheckoutPage() {
  const { items, totalPrice, clearCart } = useCart();
  const navigate = useNavigate();

  const [customerName, setCustomerName] = useState("");
  const [customerEmail, setCustomerEmail] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");

  if (items.length === 0) {
    return (
      <div className="empty-state">
        <p className="display-xl empty-state-title">Nothing to check out</p>
        <Link to="/" className="btn btn-primary">
          Browse the shop
        </Link>
      </div>
    );
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSubmitting(true);
    setErrorMessage("");

    const payload = {
      customerName,
      customerEmail,
      items: items.map((i) => ({ productId: i.productId, quantity: i.quantity })),
    };

    try {
      const order = await api.createOrder(payload);
      clearCart();
      navigate(`/orders/${order.id}`);
    } catch (err) {
      setErrorMessage(err.message);
      setSubmitting(false);
    }
  }

  return (
    <div className="checkout-page">
      <span className="eyebrow">Checkout · order-service</span>
      <h1 className="display-xl">Complete your order</h1>
      <p className="hero-sub">
        Submitting this calls <code>POST /api/orders</code> on order-service, which validates each
        item against product-service, saves the order as <code>PENDING</code>, and publishes an
        event to Kafka for inventory-service and notification-service to pick up asynchronously.
      </p>

      <div className="checkout-grid">
        <form className="card checkout-form" onSubmit={handleSubmit}>
          <label className="field">
            <span className="eyebrow">Full name</span>
            <input
              type="text"
              required
              value={customerName}
              onChange={(e) => setCustomerName(e.target.value)}
              placeholder="Alex Rivera"
            />
          </label>

          <label className="field">
            <span className="eyebrow">Email</span>
            <input
              type="email"
              required
              value={customerEmail}
              onChange={(e) => setCustomerEmail(e.target.value)}
              placeholder="alex@example.com"
            />
          </label>

          {errorMessage && <div className="callout callout-error">{errorMessage}</div>}

          <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
            {submitting ? "Placing order…" : `Place order — $${totalPrice.toFixed(2)}`}
          </button>
        </form>

        <div className="card checkout-summary">
          <span className="eyebrow">Order summary</span>
          <ul className="checkout-summary-list">
            {items.map((item) => (
              <li key={item.productId}>
                <span>
                  {item.quantity}× {item.name}
                </span>
                <span className="mono-price">${(item.price * item.quantity).toFixed(2)}</span>
              </li>
            ))}
          </ul>
          <div className="checkout-summary-total">
            <span>Total</span>
            <span className="mono-price">${totalPrice.toFixed(2)}</span>
          </div>
        </div>
      </div>
    </div>
  );
}
