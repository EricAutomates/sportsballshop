/**
 * The shop's signature visual system: instead of stock photography, every
 * ball gets a small hand-drawn-feel SVG rendered only in ink/pink/beige.
 * Keeps the catalog visually consistent and copyright-free, and doubles
 * as the "brand mark" of the shop.
 */
const STROKE = "var(--ink)";
const FILL_BASE = "var(--court)";
const ACCENT = "var(--pink)";

function Ring({ children }) {
  return (
    <svg viewBox="0 0 100 100" width="100%" height="100%" aria-hidden="true">
      <circle cx="50" cy="50" r="44" fill={FILL_BASE} stroke={STROKE} strokeWidth="3" />
      {children}
    </svg>
  );
}

const ICONS = {
  SOCCER: (
    <Ring>
      <polygon points="50,28 65,39 59,57 41,57 35,39" fill={ACCENT} stroke={STROKE} strokeWidth="2.5" />
      <path d="M50 28 L50 14 M65 39 L79 34 M59 57 L68 72 M41 57 L32 72 M35 39 L21 34" fill="none" stroke={STROKE} strokeWidth="2.5" strokeLinecap="round" />
    </Ring>
  ),
  TENNIS: (
    <Ring>
      <path d="M14 32 C34 44 34 56 14 68" fill="none" stroke={ACCENT} strokeWidth="3.5" strokeLinecap="round" />
      <path d="M86 32 C66 44 66 56 86 68" fill="none" stroke={ACCENT} strokeWidth="3.5" strokeLinecap="round" />
    </Ring>
  ),
  BASKETBALL: (
    <Ring>
      <path d="M50 6 L50 94 M6 50 L94 50" stroke={STROKE} strokeWidth="2.5" />
      <path d="M12 20 C34 38 34 62 12 80 M88 20 C66 38 66 62 88 80" fill="none" stroke={ACCENT} strokeWidth="2.5" />
    </Ring>
  ),
  VOLLEYBALL: (
    <Ring>
      <path d="M50 6 C30 24 30 76 50 94" fill="none" stroke={STROKE} strokeWidth="2.2" />
      <path d="M14 34 C40 44 60 44 86 34" fill="none" stroke={ACCENT} strokeWidth="2.5" />
      <path d="M14 66 C40 56 60 56 86 66" fill="none" stroke={ACCENT} strokeWidth="2.5" />
    </Ring>
  ),
  BASEBALL: (
    <Ring>
      <path d="M22 20 C38 34 38 66 22 80" fill="none" stroke={ACCENT} strokeWidth="2.5" />
      <path d="M78 20 C62 34 62 66 78 80" fill="none" stroke={ACCENT} strokeWidth="2.5" />
      {[26, 34, 42].map((y) => (
        <line key={`l-${y}`} x1={22 + (y - 20) * 0.15} y1={y} x2={30 + (y - 20) * 0.15} y2={y - 3} stroke={STROKE} strokeWidth="1.6" />
      ))}
      {[60, 68, 76].map((y) => (
        <line key={`r-${y}`} x1={78 - (80 - y) * 0.15} y1={y} x2={70 - (80 - y) * 0.15} y2={y + 3} stroke={STROKE} strokeWidth="1.6" />
      ))}
    </Ring>
  ),
  GOLF: (
    <Ring>
      {[24, 38, 50, 62, 76].flatMap((cx, i) =>
        [30, 42, 54, 66].map((cy, j) => (
          ((i + j) % 2 === 0) && Math.hypot(cx - 50, cy - 48) < 34 ? (
            <circle key={`${cx}-${cy}`} cx={cx} cy={cy} r="3" fill={ACCENT} />
          ) : null
        ))
      )}
    </Ring>
  ),
  RUGBY: (
    <svg viewBox="0 0 100 100" width="100%" height="100%" aria-hidden="true">
      <ellipse cx="50" cy="50" rx="44" ry="28" fill={FILL_BASE} stroke={STROKE} strokeWidth="3" />
      <path d="M10 50 L90 50" stroke={ACCENT} strokeWidth="2.5" />
      {[-24, -12, 0, 12, 24].map((dx) => (
        <line key={dx} x1={50 + dx} y1="46" x2={50 + dx} y2="54" stroke={STROKE} strokeWidth="2" />
      ))}
    </svg>
  ),
  TABLE_TENNIS: (
    <Ring>
      <circle cx="38" cy="38" r="7" fill={ACCENT} opacity="0.9" />
    </Ring>
  ),
};

export default function BallIcon({ category, size = 56 }) {
  return (
    <div style={{ width: size, height: size, flexShrink: 0 }}>
      {ICONS[category] ?? <Ring />}
    </div>
  );
}
