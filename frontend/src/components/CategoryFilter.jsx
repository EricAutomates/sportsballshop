export default function CategoryFilter({ categories, active, onChange }) {
  return (
    <div className="category-filter" role="tablist" aria-label="Filter by sport">
      <button
        type="button"
        role="tab"
        aria-selected={active === null}
        className={`chip ${active === null ? "chip-active" : ""}`}
        onClick={() => onChange(null)}
      >
        All balls
      </button>
      {categories.map((cat) => (
        <button
          key={cat}
          type="button"
          role="tab"
          aria-selected={active === cat}
          className={`chip ${active === cat ? "chip-active" : ""}`}
          onClick={() => onChange(cat)}
        >
          {cat.replace("_", " ")}
        </button>
      ))}
    </div>
  );
}
