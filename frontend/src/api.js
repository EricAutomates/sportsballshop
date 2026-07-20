const BASE = "/api";

async function request(path, options = {}) {
  const res = await fetch(`${BASE}${path}`, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  if (!res.ok) {
    let message = `Request failed (${res.status})`;
    try {
      const body = await res.json();
      message = body.message || message;
    } catch {
      // response body wasn't JSON, keep default message
    }
    throw new Error(message);
  }
  if (res.status === 204) return null;
  return res.json();
}

export const api = {
  getProducts: (category) =>
    request(`/products${category ? `?category=${encodeURIComponent(category)}` : ""}`),
  getCategories: () => request("/products/categories"),
  getProduct: (id) => request(`/products/${id}`),

  createOrder: (payload) =>
    request("/orders", { method: "POST", body: JSON.stringify(payload) }),
  getOrder: (id) => request(`/orders/${id}`),

  getInventory: () => request("/inventory"),

  getRecentNotifications: (limit = 20) => request(`/notifications/recent?limit=${limit}`),
};
