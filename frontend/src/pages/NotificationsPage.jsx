import { useEffect, useRef, useState } from "react";
import { api } from "../api.js";

const POLL_MS = 3000;

export default function NotificationsPage() {
  const [notifications, setNotifications] = useState([]);
  const [status, setStatus] = useState("loading");
  const [errorMessage, setErrorMessage] = useState("");
  const pollRef = useRef(null);

  useEffect(() => {
    let cancelled = false;

    async function poll() {
      try {
        const data = await api.getRecentNotifications(30);
        if (cancelled) return;
        setNotifications(data);
        setStatus("ready");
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
  }, []);

  return (
    <div className="notifications-page">
      <span className="eyebrow">Activity feed · notification-service</span>
      <h1 className="display-xl">Live activity</h1>
      <p className="hero-sub">
        notification-service consumes both <code>order-events</code> and{" "}
        <code>inventory-events</code> independently (its own Kafka consumer group), simulating an
        email for each — this feed is <code>GET /api/notifications/recent</code>, polled every{" "}
        {POLL_MS / 1000}s. It's the easiest place to <em>see</em> the event fan-out working.
      </p>

      {status === "loading" && <p className="state-message">Loading activity…</p>}
      {status === "error" && (
        <div className="callout callout-error">Couldn't reach notification-service: {errorMessage}.</div>
      )}
      {status === "ready" && notifications.length === 0 && (
        <p className="state-message">No activity yet — place an order to see events flow in here.</p>
      )}

      {status === "ready" && notifications.length > 0 && (
        <ul className="notification-list">
          {notifications.map((n) => (
            <li key={n.id} className="card notification-row">
              <span className="notification-type">{n.type}</span>
              <span className="notification-message">{n.message}</span>
              <span className="notification-time">{new Date(n.timestamp).toLocaleTimeString()}</span>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
