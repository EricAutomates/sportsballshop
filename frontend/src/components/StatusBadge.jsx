const STATUS_MAP = {
  PENDING: { label: "Pending", cls: "badge-pending" },
  CONFIRMED: { label: "Confirmed", cls: "badge-confirmed" },
  OUT_OF_STOCK: { label: "Out of stock", cls: "badge-void" },
  FAILED: { label: "Failed", cls: "badge-void" },
};

export default function StatusBadge({ status }) {
  const meta = STATUS_MAP[status] ?? { label: status, cls: "badge-pending" };
  return (
    <span className={`badge ${meta.cls}`}>
      <span className="badge-dot" aria-hidden="true" />
      {meta.label}
    </span>
  );
}
