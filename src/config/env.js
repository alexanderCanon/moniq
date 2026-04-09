/**
 * Runtime environment contract for frontend-backend integration.
 */
export const env = {
  apiBaseUrl: import.meta.env.VITE_API_BASE_URL ?? "http://localhost:3000/api/v1",
  apiUsername: import.meta.env.VITE_API_USERNAME ?? "owner@moniq.local",
  apiPassword: import.meta.env.VITE_API_PASSWORD ?? "ChangeMe123!",
};
