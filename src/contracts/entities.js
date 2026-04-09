/**
 * @typedef {Object} KpiCard
 * @property {string} key
 * @property {string} label
 * @property {number} value
 * @property {number | null} deltaPct
 */

/**
 * @typedef {Object} OverviewSummary
 * @property {string} workspaceId
 * @property {string} generatedAt
 * @property {KpiCard[]} cards
 * @property {number} openAlerts
 */

/**
 * @typedef {Object} Order
 * @property {string} id
 * @property {string} status
 * @property {string} createdAt
 * @property {number} totalAmount
 * @property {string} currency
 * @property {string} customerId
 */

/**
 * @typedef {Object} Product
 * @property {string} id
 * @property {string} sku
 * @property {string} name
 * @property {number} price
 * @property {string} currency
 * @property {number} stock
 * @property {boolean} isActive
 */

/**
 * @typedef {Object} Customer
 * @property {string} id
 * @property {string} fullName
 * @property {string} email
 * @property {string | null} phone
 * @property {number} lifetimeValue
 * @property {string} segment
 */

/**
 * @typedef {Object} SettingsProfile
 * @property {string} workspaceId
 * @property {string} timezone
 * @property {string} currency
 * @property {string} locale
 */

/**
 * Backend-to-frontend data normalizer for overview summary.
 * It guarantees stable fields to avoid leaking transport details to UI code.
 *
 * @param {any} payload
 * @returns {OverviewSummary}
 */
export function normalizeOverviewSummary(payload) {
  const cards = Array.isArray(payload?.cards) ? payload.cards : [];

  return {
    workspaceId: String(payload?.workspaceId ?? ""),
    generatedAt: String(payload?.generatedAt ?? new Date().toISOString()),
    cards: cards.map((card) => ({
      key: String(card?.key ?? ""),
      label: String(card?.label ?? ""),
      value: Number(card?.value ?? 0),
      deltaPct: card?.deltaPct === null ? null : Number(card?.deltaPct ?? 0),
    })),
    openAlerts: Number(payload?.openAlerts ?? 0),
  };
}

/**
 * @param {any} payload
 * @returns {Order}
 */
export function normalizeOrder(payload) {
  return {
    id: String(payload?.id ?? ""),
    status: String(payload?.status ?? "pending"),
    createdAt: String(payload?.createdAt ?? new Date().toISOString()),
    totalAmount: Number(payload?.totalAmount ?? 0),
    currency: String(payload?.currency ?? "GTQ"),
    customerId: String(payload?.customerId ?? ""),
  };
}

/**
 * @param {any} payload
 * @returns {Product}
 */
export function normalizeProduct(payload) {
  return {
    id: String(payload?.id ?? ""),
    sku: String(payload?.sku ?? ""),
    name: String(payload?.name ?? ""),
    price: Number(payload?.price ?? 0),
    currency: String(payload?.currency ?? "GTQ"),
    stock: Number(payload?.stock ?? 0),
    isActive: Boolean(payload?.isActive),
  };
}

/**
 * @param {any} payload
 * @returns {Customer}
 */
export function normalizeCustomer(payload) {
  return {
    id: String(payload?.id ?? ""),
    fullName: String(payload?.fullName ?? ""),
    email: String(payload?.email ?? ""),
    phone: payload?.phone ? String(payload.phone) : null,
    lifetimeValue: Number(payload?.lifetimeValue ?? 0),
    segment: String(payload?.segment ?? "unclassified"),
  };
}

/**
 * @param {any} payload
 * @returns {SettingsProfile}
 */
export function normalizeSettingsProfile(payload) {
  return {
    workspaceId: String(payload?.workspaceId ?? ""),
    timezone: String(payload?.timezone ?? "America/Guatemala"),
    currency: String(payload?.currency ?? "GTQ"),
    locale: String(payload?.locale ?? "es-GT"),
  };
}
