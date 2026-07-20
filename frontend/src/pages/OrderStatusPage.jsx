import { useEffect, useRef, useState } from "react";
import { useParams, Link } from "react-router-dom";
import { api } from "../api.js";
import StatusBadge from "../components/StatusBadge.jsx";

const POLL_MS = 2000;
const TERMINAL_STATUSES = new Set(["CONFIRMED", "OUT_OF_STOCK", "FAILED"]);

const STEPS = [
  { key: "PLACED", label: "Order placed", desc: "order-service saved the order and published order-events" },
  { key: "PENDING", label: "Awaiting inventory", desc: "inventory-service is consuming the event" },
  { key: "RESOLVED", label: "Resolved", desc: "inventory-service published a decision back on inventory-events" },
];

function stepIndexForStatus(status) {
  if (!status || status === "PENDING") return 1;
  if (TERMINAL_STATUSES.has(status)) return 2;
  return 0;
}

export default function OrderStatusPage() {
  const { id } = useParams();
  const [order, setOrder] = useState(null);
  const [status, setStatus] = useState("loading");
  const [errorMessage, setErrorMessage] = useState("");
  const pollRef = useRef(null);

  useEffect(() => {
    let cancelled = false;

    async function poll() {
      try {
        const data = await api.getOrder(id);
        if (cancelled) return;
        setOrder(data);
        setStatus("ready");
        if (TERMINAL_STATUSES.has(data.status) && pollRef.current) {
          clearInterval(pollRef.current);
          pollRef.current = null;
        }
      } catch (err) {
        if (cancelled) return;
        setErrorMessage(err.message);
        setStatus("error");
      }
    }

    poll();
    pollRef.current = setInterval(poll, POLL_MS);

    return () => {
      cancelled = true;
      if (pollRef.current) clearInterval(pollRef.current);
    };
  }, [id]);

  if (status === "loading") return <p className="state-message">Loading order…</p>;

  if (status === "error") {
    return (
      <div className="callout callout-error">
        Couldn't load order #{id}: {errorMessage}. <Link to="/">Back to shop</Link>
      </div>
    );
  }

  const activeStep = stepIndexForStatus(order.status);
  const isLive = !TERMINAL_STATUSES.has(order.status);

  return (
    <div className="order-status-page">
      <span className="eyebrow">Order #{order.id}</span>
      <div className="order-status-heading">
        <h1 className="display-xl">Order status</h1>
        <StatusBadge status={order.status} />
      </div>

      {isLive && (
        <p className="live-indicator">
          <span className="live-dot" aria-hidden="true" /> Live — refreshing every {POLL_MS / 1000}s
          while inventory-service processes this order over Kafka
        </p>
      )}

      <div className="scoreboard card">
        {STEPS.map((step, i) => (
          <div
            key={step.key}
            className={`scoreboard-step ${i < activeStep ? "step-done" : ""} ${
              i === activeStep && isLive ? "step-active" : ""
            } ${i === activeStep && !isLive ? "step-done" : ""}`}
          >
            <div className="scoreboard-marker">{i < activeStep || (i === activeStep && !isLive) ? "✓" : i + 1}</div>
            <div>
              <div className="scoreboard-step-label">{step.label}</div>
              <div className="scoreboard-step-desc">{step.desc}</div>
            </div>
          </div>
        ))}
      </div>

      <div className="card order-detail-card">
        <div className="order-detail-row">
          <span>Customer</span>
          <span>
            {order.customerName} · {order.customerEmail}
          </span>
        </div>
        <div className="order-detail-row">
          <span>Placed</span>
          <span>{new Date(order.createdAt).toLocaleString()}</span>
        </div>

        <table className="order-items-table">
          <thead>
            <tr>
              <th>Item</th>
              <th>Qty</th>
              <th>Unit price</th>
              <th>Subtotal</th>
            </tr>
          </thead>
          <tbody>
            {order.items.map((item) => (
              <tr key={item.productId}>
                <td>{item.productName}</td>
                <td>{item.quantity}</td>
                <td className="mono-price">${item.unitPrice.toFixed(2)}</td>
                <td className="mono-price">${item.subtotal.toFixed(2)}</td>
              </tr>
            ))}
          </tbody>
        </table>

        <div className="order-detail-total">
          <span>Total</span>
          <span className="mono-price">${order.totalAmount.toFixed(2)}</span>
        </div>
      </div>

      {order.status === "OUT_OF_STOCK" && (
        <div className="callout callout-error">
          One or more items couldn't be reserved by inventory-service — the order was not confirmed.
        </div>
      )}

      <Link to="/" className="btn btn-ghost">
        ← Back to shop
      </Link>
    </div>
  );
}
