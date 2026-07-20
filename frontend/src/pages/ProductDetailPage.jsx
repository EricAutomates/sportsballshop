import { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import { api } from "../api.js";
import BallIcon from "../components/BallIcon.jsx";
import { useCart } from "../context/CartContext.jsx";

export default function ProductDetailPage() {
  const { id } = useParams();
  const { addItem } = useCart();
  const [product, setProduct] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [status, setStatus] = useState("loading");
  const [errorMessage, setErrorMessage] = useState("");
  const [added, setAdded] = useState(false);

  useEffect(() => {
    let cancelled = false;
    setStatus("loading");
    setAdded(false);
    api
      .getProduct(id)
      .then((data) => {
        if (cancelled) return;
        setProduct(data);
        setStatus("ready");
      })
      .catch((err) => {
        if (cancelled) return;
        setErrorMessage(err.message);
        setStatus("error");
      });
    return () => {
      cancelled = true;
    };
  }, [id]);

  if (status === "loading") return <p className="state-message">Loading product…</p>;

  if (status === "error") {
    return (
      <div className="callout callout-error">
        Couldn't load this product: {errorMessage}.{" "}
        <Link to="/">Back to shop</Link>
      </div>
    );
  }

  return (
    <div className="product-detail">
      <Link to="/" className="back-link">
        ← Back to shop
      </Link>

      <div className="product-detail-grid">
        <div className="product-detail-media card">
          <BallIcon category={product.category} size={220} />
        </div>

        <div className="product-detail-info">
          <span className="eyebrow">{product.category.replace("_", " ")}</span>
          <h1 className="display-xl">{product.name}</h1>
          <p className="product-detail-desc">{product.description}</p>
          <p className="mono-price product-detail-price">${product.price.toFixed(2)}</p>

          <div className="qty-row">
            <label htmlFor="qty" className="eyebrow">
              Quantity
            </label>
            <div className="qty-stepper">
              <button type="button" onClick={() => setQuantity((q) => Math.max(1, q - 1))} aria-label="Decrease quantity">
                −
              </button>
              <input
                id="qty"
                type="number"
                min="1"
                value={quantity}
                onChange={(e) => setQuantity(Math.max(1, Number(e.target.value) || 1))}
              />
              <button type="button" onClick={() => setQuantity((q) => q + 1)} aria-label="Increase quantity">
                +
              </button>
            </div>
          </div>

          <button
            type="button"
            className={`btn ${added ? "btn-ghost" : "btn-primary"} btn-block`}
            onClick={() => {
              addItem(product, quantity);
              setAdded(true);
              setTimeout(() => setAdded(false), 1500);
            }}
          >
            {added ? "Added to cart ✓" : `Add ${quantity} to cart`}
          </button>
        </div>
      </div>
    </div>
  );
}
