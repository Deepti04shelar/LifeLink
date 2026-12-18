import axios from "axios";

export const API_BASE = import.meta.env.VITE_API_BASE_URL || "http://localhost:8081";

const api = axios.create({
  baseURL: API_BASE,
  headers: { "Content-Type": "application/json" }
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("lifelink_token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export function getErrorMessage(error) {
  const data = error?.response?.data;
  if (typeof data === "string") return data;
  if (data?.message) return data.message;
  if (data?.error) return data.error;
  if (data?.errors) return Object.values(data.errors).join(", ");
  if (error?.response?.status === 401) return "Your session is invalid or expired. Please log in again.";
  if (error?.response?.status === 403) return "Your account role does not have permission for this action.";
  if (!error?.response) return `Cannot connect to backend at ${API_BASE}. Start your Spring Boot server and check CORS.`;
  return "Something went wrong. Please check the details and try again.";
}

export const authApi = {
  register: (data) => api.post("/api/auth/register", data),
  login: (data) => api.post("/api/auth/login", data)
};
export const donorApi = {
  createProfile: (data) => api.post("/api/donors/profile", data),
  profile: () => api.get("/api/donors/profile"),
  updateProfile: (data) => api.put("/api/donors/profile", data),
  availability: (available) => api.put("/api/donors/availability", null, { params: { available } }),
  search: (bloodGroup, city) => api.get("/api/donors/search", { params: { bloodGroup, city } })
};
export const requestApi = {
  create: (data) => api.post("/api/blood-requests", data),
  mine: () => api.get("/api/blood-requests/my-requests"),
  pending: () => api.get("/api/blood-requests/pending"),
  cancel: (id) => api.delete(`/api/blood-requests/${id}`),
  respond: (id, status) => api.post(`/api/donor-responses/${id}`, null, { params: { status } }),
  responses: (id) => api.get(`/api/donor-responses/request/${id}`)
};
export const adminApi = {
  dashboard: () => api.get("/api/admin/dashboard"),
  users: () => api.get("/api/admin/users"),
  donors: () => api.get("/api/admin/donors"),
  requests: () => api.get("/api/admin/blood-requests"),
  updateRequest: (id, status) => api.put(`/api/admin/blood-requests/${id}/status`, null, { params: { status } })
};
export default api;