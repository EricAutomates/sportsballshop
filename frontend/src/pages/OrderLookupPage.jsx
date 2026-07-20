import { useState } from "react";
import { useNavigate } from "react-router-dom";

export default function OrderLookupPage() {
  const [orderId, setOrderId] = useState("");
  const navigate = useNavigate();

  function handleSubmit(e) {
    e.preventDefault();
    const trimmed = orderId.trim();
    if (trimmed) navigate(`/orders/${trimmed}`);
  }

  return (
    <div className="lookup-page">
      <span className="eyebrow">Track order</span>
      <h1 className="display-xl">Where's my order?</h1>
      <p className="hero-sub">
        Enter the order number you got at checkout to see its live status.
      </p>

      <form className="card lookup-form" onSubmit={handleSubmit}>
        <label className="field">
          <span className="eyebrow">Order ID</span>
          <input
            type="number"
            min="1"
            required
            value={orderId}
            onChange={(e) => setOrderId(e.target.value)}
            placeholder="e.g. 1"
          />
        </label>
        <button type="submit" className="btn btn-primary btn-block">
          Track order
        </button>
      </form>
    </div>
  );
}
