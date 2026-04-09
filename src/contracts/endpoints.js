/**
 * HTTP endpoint contract between frontend modules and backend resources.
 * Keep this map as the single source of truth for route paths.
 */
export const endpoints = {
  overviewSummary: "/overview/summary",
  products: "/products",
  productVariants: (productId) => `/products/${productId}/variants`,
  variantById: (variantId) => `/variants/${variantId}`,
  customers: "/customers",
  customerById: (customerId) => `/customers/${customerId}`,
  sales: "/sales",
  saleById: (saleId) => `/sales/${saleId}`,
  salePaymentReview: (saleId) => `/sales/${saleId}/payment-review`,
  saleApprovePayment: (saleId) => `/sales/${saleId}/approve-payment`,
  saleRejectPayment: (saleId) => `/sales/${saleId}/reject-payment`,
  settings: "/settings/profile",
};
