import { NavLink } from "react-router-dom";
import { useCart } from "../context/CartContext.jsx";

export default function Navbar() {
  const { totalItems } = useCart();

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <NavLink to="/" className="brand">
          <span className="brand-mark">●</span>
          <span className="brand-text">SPORTSBALL&nbsp;SHOP</span>
        </NavLink>

        <nav className="navbar-links">
          <NavLink to="/" end className={({ isActive }) => `nav-link ${isActive ? "nav-link-active" : ""}`}>
            Shop
          </NavLink>
          <NavLink to="/orders/lookup" className={({ isActive }) => `nav-link ${isActive ? "nav-link-active" : ""}`}>
            Track Order
          </NavLink>
          <NavLink to="/notifications" className={({ isActive }) => `nav-link ${isActive ? "nav-link-active" : ""}`}>
            Activity
          </NavLink>
        </nav>

        <NavLink to="/cart" className="cart-link" aria-label="View cart">
          <span className="cart-icon" aria-hidden="true">🛒</span>
          {totalItems > 0 && <span className="cart-count">{totalItems}</span>}
        </NavLink>
      </div>
    </header>
  );
}
