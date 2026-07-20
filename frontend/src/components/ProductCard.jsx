import { useState } from "react";
import { Link } from "react-router-dom";
import BallIcon from "./BallIcon.jsx";
import { useCart } from "../context/CartContext.jsx";

export default function ProductCard({ product }) {
  const { addItem } = useCart();
  const [justAdded, setJustAdded] = useState(false);

  function handleAdd() {
    addItem(product, 1);
    setJustAdded(true);
    setTimeout(() => setJustAdded(false), 1200);
  }

  return (
    <div className="card product-card">
      <Link to={`/products/${product.id}`} className="product-card-media">
        <BallIcon category={product.category} size={72} />
      </Link>

      <div className="product-card-body">
        <span className="eyebrow">{product.category.replace("_", " ")}</span>
        <Link to={`/products/${product.id}`} className="product-card-name">
          {product.name}
        </Link>
        <p className="product-card-desc">{product.description}</p>
      </div>

      <div className="product-card-footer">
        <span className="mono-price product-card-price">${product.price.toFixed(2)}</span>
        <button
          type="button"
          className={`btn btn-sm ${justAdded ? "btn-ghost" : "btn-primary"}`}
          onClick={handleAdd}
        >
          {justAdded ? "Added ✓" : "Add to cart"}
        </button>
      </div>
    </div>
  );
}
