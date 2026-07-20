import { useEffect, useMemo, useState } from "react";
import { api } from "../api.js";
import ProductCard from "../components/ProductCard.jsx";
import CategoryFilter from "../components/CategoryFilter.jsx";

export default function HomePage() {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [activeCategory, setActiveCategory] = useState(null);
  const [status, setStatus] = useState("loading"); // loading | ready | error
  const [errorMessage, setErrorMessage] = useState("");

  useEffect(() => {
    let cancelled = false;

    async function load() {
      setStatus("loading");
      try {
        const [productList, categoryList] = await Promise.all([
          api.getProducts(activeCategory),
          categories.length ? Promise.resolve(categories) : api.getCategories(),
        ]);
        if (cancelled) return;
        setProducts(productList);
        if (!categories.length) setCategories(categoryList);
        setStatus("ready");
      } catch (err) {
        if (cancelled) return;
        setErrorMessage(err.message);
        setStatus("error");
      }
    }

    load();
    return () => {
      cancelled = true;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [activeCategory]);

  const heading = useMemo(
    () => (activeCategory ? activeCategory.replace("_", " ") : "Every ball, one shop"),
    [activeCategory]
  );

  return (
    <div className="home-page">
      <section className="hero">
        <span className="eyebrow">Product catalog · product-service</span>
        <h1 className="display-xl hero-title">{heading}</h1>
        <p className="hero-sub">
          Soccer balls, tennis balls, and every other sportsball — sourced straight from
          our own <code>product-service</code>, no third parties involved.
        </p>
      </section>

      {categories.length > 0 && (
        <CategoryFilter categories={categories} active={activeCategory} onChange={setActiveCategory} />
      )}

      {status === "loading" && <p className="state-message">Loading catalog…</p>}

      {status === "error" && (
        <div className="callout callout-error">
          Couldn't reach product-service: {errorMessage}. Is the backend running?
        </div>
      )}

      {status === "ready" && products.length === 0 && (
        <p className="state-message">No products in this category yet.</p>
      )}

      {status === "ready" && products.length > 0 && (
        <div className="product-grid">
          {products.map((product) => (
            <ProductCard key={product.id} product={product} />
          ))}
        </div>
      )}
    </div>
  );
}
