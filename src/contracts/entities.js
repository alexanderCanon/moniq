/**
 * @template T
 * @param {any} payload
 * @param {(item: any) => T} normalizeItem
 */
export function normalizePage(payload, normalizeItem) {
  const items = Array.isArray(payload?.items) ? payload.items.map(normalizeItem) : [];

  return {
    items,
    page: Number(payload?.page ?? 0),
    pageSize: Number(payload?.pageSize ?? items.length),
    totalItems: Number(payload?.totalItems ?? items.length),
    totalPages: Number(payload?.totalPages ?? 1),
  };
}

export function normalizeOverviewSummary(payload) {
  const cards = Array.isArray(payload?.cards) ? payload.cards : [];

  return {
    workspaceId: String(payload?.workspaceId ?? ""),
    generatedAt: String(payload?.generatedAt ?? new Date().toISOString()),
    openAlerts: Number(payload?.openAlerts ?? 0),
    cards: cards.map((card) => ({
      key: String(card?.key ?? ""),
      label: String(card?.label ?? ""),
      value: Number(card?.value ?? 0),
      deltaPct: card?.deltaPct === null ? null : Number(card?.deltaPct ?? 0),
    })),
  };
}

export function normalizeProduct(payload) {
  return {
    id: String(payload?.id ?? ""),
    workspaceId: String(payload?.workspaceId ?? ""),
    name: String(payload?.name ?? ""),
    description: String(payload?.description ?? ""),
    baseSku: String(payload?.baseSku ?? ""),
    category: String(payload?.category ?? ""),
    isActive: Boolean(payload?.isActive),
    createdAt: String(payload?.createdAt ?? ""),
    updatedAt: String(payload?.updatedAt ?? ""),
  };
}

export function normalizeVariant(payload) {
  return {
    id: String(payload?.id ?? ""),
    productId: String(payload?.productId ?? ""),
    sku: String(payload?.sku ?? ""),
    attributes: payload?.attributes ?? {},
    price: Number(payload?.price ?? 0),
    cost: Number(payload?.cost ?? 0),
    stock: Number(payload?.stock ?? 0),
    isActive: Boolean(payload?.isActive),
    createdAt: String(payload?.createdAt ?? ""),
    updatedAt: String(payload?.updatedAt ?? ""),
  };
}

export function normalizeCustomer(payload) {
  return {
    id: String(payload?.id ?? ""),
    workspaceId: String(payload?.workspaceId ?? ""),
    fullName: String(payload?.fullName ?? ""),
    email: String(payload?.email ?? ""),
    phone: String(payload?.phone ?? ""),
    address: String(payload?.address ?? ""),
    createdAt: String(payload?.createdAt ?? ""),
  };
}

export function normalizeSale(payload) {
  return {
    id: String(payload?.id ?? ""),
    workspaceId: String(payload?.workspaceId ?? ""),
    customerId: String(payload?.customerId ?? ""),
    status: String(payload?.status ?? ""),
    origin: String(payload?.origin ?? ""),
    subtotal: Number(payload?.subtotal ?? 0),
    total: Number(payload?.total ?? 0),
    currency: String(payload?.currency ?? "GTQ"),
    createdAt: String(payload?.createdAt ?? ""),
    approvedAt: payload?.approvedAt ? String(payload.approvedAt) : null,
  };
}

export function normalizeSaleItem(payload) {
  return {
    id: String(payload?.id ?? ""),
    saleId: String(payload?.saleId ?? ""),
    variantId: String(payload?.variantId ?? ""),
    quantity: Number(payload?.quantity ?? 0),
    unitPrice: Number(payload?.unitPrice ?? 0),
    lineTotal: Number(payload?.lineTotal ?? 0),
  };
}

export function normalizeSaleDetail(payload) {
  return {
    sale: normalizeSale(payload?.sale),
    items: Array.isArray(payload?.items) ? payload.items.map(normalizeSaleItem) : [],
  };
}

export function normalizePaymentReview(payload) {
  if (!payload) {
    return null;
  }

  return {
    id: String(payload?.id ?? ""),
    saleId: String(payload?.saleId ?? ""),
    paymentMethod: String(payload?.paymentMethod ?? ""),
    evidenceUrl: String(payload?.evidenceUrl ?? ""),
    bankAccountReference: String(payload?.bankAccountReference ?? ""),
    submittedAmount: Number(payload?.submittedAmount ?? 0),
    submittedDate: String(payload?.submittedDate ?? ""),
    reviewStatus: String(payload?.reviewStatus ?? ""),
    reviewedBy: payload?.reviewedBy ? String(payload.reviewedBy) : null,
    reviewedAt: payload?.reviewedAt ? String(payload.reviewedAt) : null,
    notes: String(payload?.notes ?? ""),
    createdAt: String(payload?.createdAt ?? ""),
    updatedAt: String(payload?.updatedAt ?? ""),
  };
}

export function normalizeSettingsProfile(payload) {
  return {
    id: String(payload?.id ?? ""),
    name: String(payload?.name ?? ""),
    category: String(payload?.category ?? ""),
    timezone: String(payload?.timezone ?? "America/Guatemala"),
    currency: String(payload?.currency ?? "GTQ"),
    locale: String(payload?.locale ?? "es-GT"),
    createdAt: String(payload?.createdAt ?? ""),
  };
}
