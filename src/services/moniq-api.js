import { endpoints } from "@/contracts/endpoints";
import {
  normalizeCustomer,
  normalizeOrder,
  normalizeOverviewSummary,
  normalizeProduct,
  normalizeSettingsProfile,
} from "@/contracts/entities";
import { apiRequest } from "@/lib/api-client";

/**
 * Fetches the overview summary.
 */
export async function getOverviewSummary(signal) {
  const response = await apiRequest(endpoints.overviewSummary, { signal });
  return normalizeOverviewSummary(response?.data);
}

/**
 * Lists paginated orders.
 */
export async function listOrders(params = {}, signal) {
  const response = await apiRequest(endpoints.orders, { query: params, signal });
  const items = Array.isArray(response?.data?.items) ? response.data.items : [];

  return {
    items: items.map(normalizeOrder),
    total: Number(response?.data?.total ?? 0),
    page: Number(response?.data?.page ?? 1),
    pageSize: Number(response?.data?.pageSize ?? items.length),
  };
}

/**
 * Lists paginated products.
 */
export async function listProducts(params = {}, signal) {
  const response = await apiRequest(endpoints.products, { query: params, signal });
  const items = Array.isArray(response?.data?.items) ? response.data.items : [];

  return {
    items: items.map(normalizeProduct),
    total: Number(response?.data?.total ?? 0),
    page: Number(response?.data?.page ?? 1),
    pageSize: Number(response?.data?.pageSize ?? items.length),
  };
}

/**
 * Lists paginated customers.
 */
export async function listCustomers(params = {}, signal) {
  const response = await apiRequest(endpoints.customers, { query: params, signal });
  const items = Array.isArray(response?.data?.items) ? response.data.items : [];

  return {
    items: items.map(normalizeCustomer),
    total: Number(response?.data?.total ?? 0),
    page: Number(response?.data?.page ?? 1),
    pageSize: Number(response?.data?.pageSize ?? items.length),
  };
}

/**
 * Retrieves workspace settings profile.
 */
export async function getSettingsProfile(signal) {
  const response = await apiRequest(endpoints.settings, { signal });
  return normalizeSettingsProfile(response?.data);
}
