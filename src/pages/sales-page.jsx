import { useCallback, useEffect, useMemo, useState } from "react";

import { RequestState } from "@/components/common/request-state";
import { Button } from "@/components/ui/button";
import { ApiError } from "@/lib/api-client";
import { formatCurrency, formatDateTime, toTitleLabel } from "@/lib/formatters";
import {
  approvePayment,
  createSale,
  getPaymentReview,
  getSale,
  listCustomers,
  listProducts,
  listProductVariants,
  listSales,
  registerPaymentReview,
} from "@/services/moniq-api";

const defaultSaleItem = { variantId: "", quantity: "1", unitPrice: "0.00" };
const defaultPaymentForm = {
  paymentMethod: "cash",
  evidenceUrl: "",
  bankAccountReference: "",
  submittedAmount: "0.00",
  submittedDate: new Date().toISOString().slice(0, 10),
  notes: "",
};

function getErrorMessage(error) {
  if (error instanceof ApiError) {
    return `${error.message} (${error.code})`;
  }

  return "Unexpected error while processing your request.";
}

export function SalesPage() {
  const [sales, setSales] = useState([]);
  const [loadingSales, setLoadingSales] = useState(true);
  const [salesError, setSalesError] = useState("");
  const [selectedSaleId, setSelectedSaleId] = useState("");

  const [saleDetail, setSaleDetail] = useState(null);
  const [loadingSaleDetail, setLoadingSaleDetail] = useState(false);
  const [saleDetailError, setSaleDetailError] = useState("");

  const [paymentReview, setPaymentReview] = useState(null);
  const [loadingPaymentReview, setLoadingPaymentReview] = useState(false);
  const [paymentActionError, setPaymentActionError] = useState("");
  const [paymentForm, setPaymentForm] = useState(defaultPaymentForm);
  const [submittingPayment, setSubmittingPayment] = useState(false);
  const [approvingPayment, setApprovingPayment] = useState(false);

  const [customers, setCustomers] = useState([]);
  const [variants, setVariants] = useState([]);
  const [createForm, setCreateForm] = useState({
    customerId: "",
    origin: "admin",
    currency: "GTQ",
    items: [defaultSaleItem],
  });
  const [submittingSale, setSubmittingSale] = useState(false);
  const [saleActionError, setSaleActionError] = useState("");

  const variantOptions = useMemo(() => {
    return variants.reduce((map, variant) => {
      map[variant.id] = variant;
      return map;
    }, {});
  }, [variants]);

  const computedTotals = useMemo(() => {
    const subtotal = createForm.items.reduce((total, item) => {
      const quantity = Number(item.quantity ?? 0);
      const unitPrice = Number(item.unitPrice ?? 0);
      return total + quantity * unitPrice;
    }, 0);

    return {
      subtotal: Number(subtotal.toFixed(2)),
      total: Number(subtotal.toFixed(2)),
    };
  }, [createForm.items]);

  const loadSales = useCallback(async () => {
    setLoadingSales(true);
    setSalesError("");

    try {
      const result = await listSales({ page: 0, pageSize: 50 });
      setSales(result.items);
      setSelectedSaleId((current) => current || result.items[0]?.id || "");
    } catch (error) {
      setSalesError(getErrorMessage(error));
    } finally {
      setLoadingSales(false);
    }
  }, []);

  async function loadSaleDetail(saleId) {
    if (!saleId) {
      setSaleDetail(null);
      return;
    }

    setLoadingSaleDetail(true);
    setSaleDetailError("");

    try {
      const detail = await getSale(saleId);
      setSaleDetail(detail);
      setPaymentForm((prev) => ({
        ...prev,
        submittedAmount: detail.sale.total.toFixed(2),
      }));
    } catch (error) {
      setSaleDetailError(getErrorMessage(error));
    } finally {
      setLoadingSaleDetail(false);
    }
  }

  async function loadPaymentReview(saleId) {
    if (!saleId) {
      setPaymentReview(null);
      return;
    }

    setLoadingPaymentReview(true);

    try {
      const review = await getPaymentReview(saleId);
      setPaymentReview(review);
      setPaymentForm({
        paymentMethod: review.paymentMethod,
        evidenceUrl: review.evidenceUrl,
        bankAccountReference: review.bankAccountReference,
        submittedAmount: review.submittedAmount.toFixed(2),
        submittedDate: review.submittedDate,
        notes: review.notes,
      });
    } catch (error) {
      if (error instanceof ApiError && error.status === 404) {
        setPaymentReview(null);
      } else {
        setPaymentActionError(getErrorMessage(error));
      }
    } finally {
      setLoadingPaymentReview(false);
    }
  }

  async function loadSalesDependencies() {
    try {
      const [customersPage, productsPage] = await Promise.all([
        listCustomers({ page: 0, pageSize: 100 }),
        listProducts({ page: 0, pageSize: 100, isActive: true }),
      ]);

      setCustomers(customersPage.items);
      setCreateForm((prev) => ({
        ...prev,
        customerId: prev.customerId || customersPage.items[0]?.id || "",
      }));

      const variantsByProduct = await Promise.all(
        productsPage.items.map(async (product) => {
          const page = await listProductVariants(product.id, { page: 0, pageSize: 100 });
          return page.items.map((variant) => ({
            ...variant,
            productName: product.name,
          }));
        })
      );

      setVariants(variantsByProduct.flat());
    } catch (error) {
      setSaleActionError(getErrorMessage(error));
    }
  }

  useEffect(() => {
    loadSales();
    loadSalesDependencies();
  }, [loadSales]);

  useEffect(() => {
    loadSaleDetail(selectedSaleId);
    loadPaymentReview(selectedSaleId);
  }, [selectedSaleId]);

  function updateItem(index, updates) {
    setCreateForm((prev) => ({
      ...prev,
      items: prev.items.map((item, currentIndex) =>
        currentIndex === index ? { ...item, ...updates } : item
      ),
    }));
  }

  async function handleCreateSale(event) {
    event.preventDefault();
    setSubmittingSale(true);
    setSaleActionError("");

    try {
      const payload = {
        customerId: createForm.customerId,
        origin: createForm.origin,
        subtotal: computedTotals.subtotal,
        total: computedTotals.total,
        currency: createForm.currency,
        items: createForm.items.map((item) => {
          const quantity = Number(item.quantity);
          const unitPrice = Number(item.unitPrice);
          return {
            variantId: item.variantId,
            quantity,
            unitPrice,
            lineTotal: Number((quantity * unitPrice).toFixed(2)),
          };
        }),
      };

      const createdSale = await createSale(payload);
      setSelectedSaleId(createdSale.sale.id);
      await loadSales();
      setCreateForm((prev) => ({ ...prev, items: [defaultSaleItem] }));
    } catch (error) {
      setSaleActionError(getErrorMessage(error));
    } finally {
      setSubmittingSale(false);
    }
  }

  async function handleRegisterPaymentReview(event) {
    event.preventDefault();
    if (!selectedSaleId) {
      return;
    }

    setSubmittingPayment(true);
    setPaymentActionError("");

    try {
      const review = await registerPaymentReview(selectedSaleId, {
        paymentMethod: paymentForm.paymentMethod,
        evidenceUrl: paymentForm.evidenceUrl || null,
        bankAccountReference: paymentForm.bankAccountReference || null,
        submittedAmount: Number(paymentForm.submittedAmount),
        submittedDate: paymentForm.submittedDate,
        notes: paymentForm.notes || null,
      });
      setPaymentReview(review);
      await loadSales();
    } catch (error) {
      setPaymentActionError(getErrorMessage(error));
    } finally {
      setSubmittingPayment(false);
    }
  }

  async function handleApprovePayment() {
    if (!selectedSaleId) {
      return;
    }

    setApprovingPayment(true);
    setPaymentActionError("");

    try {
      const approvedReview = await approvePayment(selectedSaleId);
      setPaymentReview(approvedReview);
      await loadSales();
      await loadSaleDetail(selectedSaleId);
    } catch (error) {
      setPaymentActionError(getErrorMessage(error));
    } finally {
      setApprovingPayment(false);
    }
  }

  return (
    <section className="mx-auto flex w-full max-w-7xl flex-col gap-4">
      <header className="rounded-xl border border-slate-200 bg-white p-5">
        <p className="text-xs font-medium uppercase tracking-[0.14em] text-slate-500">Operations</p>
        <h1 className="mt-1 text-2xl font-semibold tracking-tight text-slate-900">Sales</h1>
        <p className="mt-2 text-sm text-slate-600">
          Create sales, register payment review, and approve payment to trigger inventory changes.
        </p>
      </header>

      <div className="grid grid-cols-1 gap-4 xl:grid-cols-[1fr_1.2fr]">
        <article className="rounded-xl border border-slate-200 bg-white p-4">
          <h2 className="text-sm font-semibold text-slate-900">Sales list</h2>
          <RequestState
            loading={loadingSales}
            error={salesError}
            isEmpty={sales.length === 0}
            emptyTitle="No sales yet"
            emptyDescription="Create your first sale from the form."
          >
            <div className="mt-3 space-y-2">
              {sales.map((sale) => (
                <button
                  key={sale.id}
                  type="button"
                  className={`w-full rounded-lg border px-3 py-2 text-left text-sm ${
                    selectedSaleId === sale.id
                      ? "border-slate-900 bg-slate-900 text-white"
                      : "border-slate-200 bg-slate-50 text-slate-800"
                  }`}
                  onClick={() => setSelectedSaleId(sale.id)}
                >
                  <p className="font-medium">{formatCurrency(sale.total, sale.currency)}</p>
                  <p className="text-xs opacity-80">
                    {toTitleLabel(sale.status)} | {toTitleLabel(sale.origin)}
                  </p>
                  <p className="text-xs opacity-80">{formatDateTime(sale.createdAt)}</p>
                </button>
              ))}
            </div>
          </RequestState>
        </article>

        <div className="flex flex-col gap-4">
          <article className="rounded-xl border border-slate-200 bg-white p-4">
            <h2 className="text-sm font-semibold text-slate-900">Create sale</h2>
            <form className="mt-3 space-y-3" onSubmit={handleCreateSale}>
              <select
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                value={createForm.customerId}
                onChange={(event) =>
                  setCreateForm((prev) => ({ ...prev, customerId: event.target.value }))
                }
                required
              >
                <option value="">Select customer</option>
                {customers.map((customer) => (
                  <option key={customer.id} value={customer.id}>
                    {customer.fullName} - {customer.phone}
                  </option>
                ))}
              </select>

              <div className="grid grid-cols-2 gap-2">
                <select
                  className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  value={createForm.origin}
                  onChange={(event) =>
                    setCreateForm((prev) => ({ ...prev, origin: event.target.value }))
                  }
                >
                  <option value="admin">Admin</option>
                  <option value="whatsapp">WhatsApp</option>
                  <option value="external">External</option>
                </select>
                <input
                  className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  value={createForm.currency}
                  onChange={(event) =>
                    setCreateForm((prev) => ({ ...prev, currency: event.target.value }))
                  }
                  required
                />
              </div>

              <div className="space-y-2">
                {createForm.items.map((item, index) => (
                  <div key={index} className="rounded-lg border border-slate-200 p-3">
                    <select
                      className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                      value={item.variantId}
                      onChange={(event) => {
                        const selectedVariant = variantOptions[event.target.value];
                        updateItem(index, {
                          variantId: event.target.value,
                          unitPrice: selectedVariant ? selectedVariant.price.toFixed(2) : "0.00",
                        });
                      }}
                      required
                    >
                      <option value="">Select variant</option>
                      {variants.map((variant) => (
                        <option key={variant.id} value={variant.id}>
                          {variant.productName} - {variant.sku}
                        </option>
                      ))}
                    </select>
                    <div className="mt-2 grid grid-cols-3 gap-2">
                      <input
                        type="number"
                        min="1"
                        className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
                        value={item.quantity}
                        onChange={(event) => updateItem(index, { quantity: event.target.value })}
                        required
                      />
                      <input
                        type="number"
                        min="0"
                        step="0.01"
                        className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
                        value={item.unitPrice}
                        onChange={(event) => updateItem(index, { unitPrice: event.target.value })}
                        required
                      />
                      <div className="rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700">
                        {formatCurrency(Number(item.quantity) * Number(item.unitPrice), createForm.currency)}
                      </div>
                    </div>
                  </div>
                ))}
              </div>

              <div className="flex gap-2">
                <Button
                  type="button"
                  variant="outline"
                  onClick={() =>
                    setCreateForm((prev) => ({ ...prev, items: [...prev.items, defaultSaleItem] }))
                  }
                >
                  Add item
                </Button>
                {createForm.items.length > 1 ? (
                  <Button
                    type="button"
                    variant="outline"
                    onClick={() =>
                      setCreateForm((prev) => ({ ...prev, items: prev.items.slice(0, -1) }))
                    }
                  >
                    Remove item
                  </Button>
                ) : null}
              </div>

              <div className="rounded-lg border border-slate-200 bg-slate-50 p-3 text-sm text-slate-700">
                <p>Subtotal: {formatCurrency(computedTotals.subtotal, createForm.currency)}</p>
                <p>Total: {formatCurrency(computedTotals.total, createForm.currency)}</p>
              </div>

              {saleActionError ? <p className="text-xs text-red-700">{saleActionError}</p> : null}
              <Button type="submit" disabled={submittingSale}>
                {submittingSale ? "Creating..." : "Create sale"}
              </Button>
            </form>
          </article>

          <article className="rounded-xl border border-slate-200 bg-white p-4">
            <h2 className="text-sm font-semibold text-slate-900">Sale detail and payment review</h2>
            <RequestState
              loading={loadingSaleDetail || loadingPaymentReview}
              error={saleDetailError}
              isEmpty={!saleDetail}
              emptyTitle="No sale selected"
              emptyDescription="Select a sale from the list to inspect details."
            >
              <div className="mt-3 rounded-lg border border-slate-200 bg-slate-50 p-3 text-sm text-slate-700">
                <p>Status: {toTitleLabel(saleDetail?.sale.status)}</p>
                <p>Origin: {toTitleLabel(saleDetail?.sale.origin)}</p>
                <p>Total: {formatCurrency(saleDetail?.sale.total, saleDetail?.sale.currency)}</p>
                <p>Created at: {formatDateTime(saleDetail?.sale.createdAt)}</p>
              </div>

              <div className="mt-3 space-y-2">
                {saleDetail?.items.map((item) => (
                  <div key={item.id} className="rounded-lg border border-slate-200 p-3 text-sm">
                    <p>Variant: {item.variantId}</p>
                    <p>
                      Quantity: {item.quantity} | Unit:{" "}
                      {formatCurrency(item.unitPrice, saleDetail.sale.currency)}
                    </p>
                    <p>Line total: {formatCurrency(item.lineTotal, saleDetail.sale.currency)}</p>
                  </div>
                ))}
              </div>

              <form className="mt-4 space-y-3" onSubmit={handleRegisterPaymentReview}>
                <h3 className="text-sm font-semibold text-slate-900">Register payment review</h3>
                <div className="grid grid-cols-1 gap-2 sm:grid-cols-2">
                  <select
                    className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
                    value={paymentForm.paymentMethod}
                    onChange={(event) =>
                      setPaymentForm((prev) => ({ ...prev, paymentMethod: event.target.value }))
                    }
                  >
                    <option value="cash">Cash</option>
                    <option value="deposit_slip">Deposit slip</option>
                  </select>
                  <input
                    type="date"
                    className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
                    value={paymentForm.submittedDate}
                    onChange={(event) =>
                      setPaymentForm((prev) => ({ ...prev, submittedDate: event.target.value }))
                    }
                    required
                  />
                </div>
                <input
                  type="number"
                  min="0"
                  step="0.01"
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  value={paymentForm.submittedAmount}
                  onChange={(event) =>
                    setPaymentForm((prev) => ({ ...prev, submittedAmount: event.target.value }))
                  }
                  required
                />
                <input
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  placeholder="Evidence URL (required for deposit slip)"
                  value={paymentForm.evidenceUrl}
                  onChange={(event) =>
                    setPaymentForm((prev) => ({ ...prev, evidenceUrl: event.target.value }))
                  }
                />
                <input
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  placeholder="Bank account reference"
                  value={paymentForm.bankAccountReference}
                  onChange={(event) =>
                    setPaymentForm((prev) => ({
                      ...prev,
                      bankAccountReference: event.target.value,
                    }))
                  }
                />
                <textarea
                  rows={2}
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  placeholder="Review notes"
                  value={paymentForm.notes}
                  onChange={(event) => setPaymentForm((prev) => ({ ...prev, notes: event.target.value }))}
                />

                {paymentReview ? (
                  <div className="rounded-lg border border-slate-200 bg-slate-50 p-3 text-xs text-slate-600">
                    Current review status: {toTitleLabel(paymentReview.reviewStatus)}
                  </div>
                ) : null}

                {paymentActionError ? <p className="text-xs text-red-700">{paymentActionError}</p> : null}
                <div className="flex flex-wrap gap-2">
                  <Button type="submit" disabled={submittingPayment}>
                    {submittingPayment ? "Saving..." : "Register payment review"}
                  </Button>
                  <Button
                    type="button"
                    variant="outline"
                    onClick={handleApprovePayment}
                    disabled={approvingPayment}
                  >
                    {approvingPayment ? "Approving..." : "Approve payment"}
                  </Button>
                </div>
              </form>
            </RequestState>
          </article>
        </div>
      </div>
    </section>
  );
}
