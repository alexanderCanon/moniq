import { useEffect, useState } from "react";

import { RequestState } from "@/components/common/request-state";
import { Button } from "@/components/ui/button";
import { ApiError } from "@/lib/api-client";
import { createCustomer, listCustomers, updateCustomer } from "@/services/moniq-api";

const defaultCustomerForm = {
  fullName: "",
  email: "",
  phone: "",
  address: "",
  notes: "",
};

function getErrorMessage(error) {
  if (error instanceof ApiError) {
    return `${error.message} (${error.code})`;
  }

  return "Unexpected error while processing your request.";
}

export function CustomersPage() {
  const [customers, setCustomers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState("");
  const [editingCustomerId, setEditingCustomerId] = useState("");
  const [customerForm, setCustomerForm] = useState(defaultCustomerForm);
  const [submitting, setSubmitting] = useState(false);
  const [actionError, setActionError] = useState("");

  async function loadCustomers() {
    setLoading(true);
    setLoadError("");

    try {
      const result = await listCustomers({ page: 0, pageSize: 50 });
      setCustomers(result.items);
    } catch (error) {
      setLoadError(getErrorMessage(error));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadCustomers();
  }, []);

  function startEditCustomer(customer) {
    setEditingCustomerId(customer.id);
    setCustomerForm({
      fullName: customer.fullName,
      email: customer.email,
      phone: customer.phone,
      address: customer.address,
      notes: "",
    });
  }

  function resetForm() {
    setEditingCustomerId("");
    setCustomerForm(defaultCustomerForm);
    setActionError("");
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setSubmitting(true);
    setActionError("");

    try {
      if (editingCustomerId) {
        await updateCustomer(editingCustomerId, customerForm);
      } else {
        await createCustomer(customerForm);
      }

      await loadCustomers();
      resetForm();
    } catch (error) {
      setActionError(getErrorMessage(error));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section className="mx-auto flex w-full max-w-7xl flex-col gap-4">
      <header className="rounded-xl border border-slate-200 bg-white p-5">
        <p className="text-xs font-medium uppercase tracking-[0.14em] text-slate-500">CRM</p>
        <h1 className="mt-1 text-2xl font-semibold tracking-tight text-slate-900">Customers</h1>
        <p className="mt-2 text-sm text-slate-600">
          List, create, and update customers with backend-validated contracts.
        </p>
      </header>

      <div className="grid grid-cols-1 gap-4 xl:grid-cols-[1.2fr_1fr]">
        <article className="rounded-xl border border-slate-200 bg-white p-4">
          <h2 className="text-sm font-semibold text-slate-900">Customer list</h2>
          <RequestState
            loading={loading}
            error={loadError}
            isEmpty={customers.length === 0}
            emptyTitle="No customers yet"
            emptyDescription="Create a customer from the form."
          >
            <div className="mt-3 space-y-2">
              {customers.map((customer) => (
                <div key={customer.id} className="rounded-lg border border-slate-200 p-3 text-sm">
                  <p className="font-medium text-slate-900">{customer.fullName}</p>
                  <p className="text-slate-600">{customer.phone}</p>
                  <p className="text-slate-600">{customer.email || "No email"}</p>
                  <p className="text-slate-600">{customer.address || "No address"}</p>
                  <div className="mt-2">
                    <Button size="xs" variant="outline" onClick={() => startEditCustomer(customer)}>
                      Edit customer
                    </Button>
                  </div>
                </div>
              ))}
            </div>
          </RequestState>
        </article>

        <article className="rounded-xl border border-slate-200 bg-white p-4">
          <h2 className="text-sm font-semibold text-slate-900">
            {editingCustomerId ? "Edit customer" : "Create customer"}
          </h2>
          <form className="mt-3 space-y-3" onSubmit={handleSubmit}>
            <input
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              placeholder="Full name"
              value={customerForm.fullName}
              onChange={(event) => setCustomerForm((prev) => ({ ...prev, fullName: event.target.value }))}
              required
            />
            <input
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              placeholder="Email"
              value={customerForm.email}
              onChange={(event) => setCustomerForm((prev) => ({ ...prev, email: event.target.value }))}
            />
            <input
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              placeholder="Phone"
              value={customerForm.phone}
              onChange={(event) => setCustomerForm((prev) => ({ ...prev, phone: event.target.value }))}
              required
            />
            <input
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              placeholder="Address"
              value={customerForm.address}
              onChange={(event) => setCustomerForm((prev) => ({ ...prev, address: event.target.value }))}
            />
            <textarea
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              placeholder="Notes"
              rows={3}
              value={customerForm.notes}
              onChange={(event) => setCustomerForm((prev) => ({ ...prev, notes: event.target.value }))}
            />
            {actionError ? <p className="text-xs text-red-700">{actionError}</p> : null}
            <div className="flex gap-2">
              <Button type="submit" disabled={submitting}>
                {submitting ? "Saving..." : editingCustomerId ? "Update customer" : "Create customer"}
              </Button>
              {editingCustomerId ? (
                <Button type="button" variant="outline" onClick={resetForm}>
                  Cancel
                </Button>
              ) : null}
            </div>
          </form>
        </article>
      </div>
    </section>
  );
}
