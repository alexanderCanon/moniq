import { endpoints } from "@/contracts/endpoints";
import {
  normalizeCustomer,
  normalizeOverviewSummary,
  normalizePage,
  normalizePaymentReview,
  normalizeProduct,
  normalizeSaleDetail,
  normalizeSale,
  normalizeSettingsProfile,
  normalizeVariant,
} from "@/contracts/entities";
import { apiRequest } from "@/lib/api-client";

export async function getOverviewSummary(signal) {
  const response = await apiRequest(endpoints.overviewSummary, { signal });
  return normalizeOverviewSummary(response.data);
}

export async function listProducts(params = {}, signal) {
  const response = await apiRequest(endpoints.products, {
    query: { search: "", ...params },
    signal,
  });
  return normalizePage(response.data, normalizeProduct);
}

export async function createProduct(input, signal) {
  const response = await apiRequest(endpoints.products, {
    method: "POST",
    body: input,
    signal,
  });
  return normalizeProduct(response.data);
}

export async function updateProduct(productId, input, signal) {
  const response = await apiRequest(endpoints.products + `/${productId}`, {
    method: "PATCH",
    body: input,
    signal,
  });
  return normalizeProduct(response.data);
}

export async function listProductVariants(productId, params = {}, signal) {
  const response = await apiRequest(endpoints.productVariants(productId), {
    query: params,
    signal,
  });
  return normalizePage(response.data, normalizeVariant);
}

export async function createProductVariant(productId, input, signal) {
  const response = await apiRequest(endpoints.productVariants(productId), {
    method: "POST",
    body: input,
    signal,
  });
  return normalizeVariant(response.data);
}

export async function updateProductVariant(variantId, input, signal) {
  const response = await apiRequest(endpoints.variantById(variantId), {
    method: "PATCH",
    body: input,
    signal,
  });
  return normalizeVariant(response.data);
}

export async function listCustomers(params = {}, signal) {
  const response = await apiRequest(endpoints.customers, {
    query: { search: "", ...params },
    signal,
  });
  return normalizePage(response.data, normalizeCustomer);
}

export async function createCustomer(input, signal) {
  const response = await apiRequest(endpoints.customers, {
    method: "POST",
    body: input,
    signal,
  });
  return normalizeCustomer(response.data);
}

export async function updateCustomer(customerId, input, signal) {
  const response = await apiRequest(endpoints.customerById(customerId), {
    method: "PATCH",
    body: input,
    signal,
  });
  return normalizeCustomer(response.data);
}

export async function listSales(params = {}, signal) {
  const response = await apiRequest(endpoints.sales, {
    query: { search: "", ...params },
    signal,
  });
  return normalizePage(response.data, normalizeSale);
}

export async function getSale(saleId, signal) {
  const response = await apiRequest(endpoints.saleById(saleId), { signal });
  return normalizeSaleDetail(response.data);
}

export async function createSale(input, signal) {
  const response = await apiRequest(endpoints.sales, {
    method: "POST",
    body: input,
    signal,
  });
  return normalizeSaleDetail(response.data);
}

export async function getPaymentReview(saleId, signal) {
  const response = await apiRequest(endpoints.salePaymentReview(saleId), { signal });
  return normalizePaymentReview(response.data);
}

export async function registerPaymentReview(saleId, input, signal) {
  const response = await apiRequest(endpoints.salePaymentReview(saleId), {
    method: "POST",
    body: input,
    signal,
  });
  return normalizePaymentReview(response.data);
}

export async function approvePayment(saleId, signal) {
  const response = await apiRequest(endpoints.saleApprovePayment(saleId), {
    method: "POST",
    signal,
  });
  return normalizePaymentReview(response.data);
}

export async function getSettingsProfile(signal) {
  const response = await apiRequest(endpoints.settings, { signal });
  return normalizeSettingsProfile(response.data);
}
