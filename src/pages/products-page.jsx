import { useCallback, useEffect, useMemo, useState } from "react";

import { RequestState } from "@/components/common/request-state";
import { Button } from "@/components/ui/button";
import { ApiError } from "@/lib/api-client";
import { formatCurrency } from "@/lib/formatters";
import {
  createProduct,
  createProductVariant,
  listProducts,
  listProductVariants,
  updateProduct,
  updateProductVariant,
} from "@/services/moniq-api";

const defaultProductForm = {
  name: "",
  description: "",
  baseSku: "",
  category: "",
  isActive: true,
};

const defaultVariantForm = {
  sku: "",
  attributesText: "",
  price: "0",
  cost: "0",
  stockOnHand: "0",
  isActive: true,
};

function getErrorMessage(error) {
  if (error instanceof ApiError) {
    return `${error.message} (${error.code})`;
  }

  return "Unexpected error while processing your request.";
}

function parseAttributes(attributesText) {
  return attributesText
    .split(",")
    .map((entry) => entry.trim())
    .filter(Boolean)
    .reduce((result, pair) => {
      const [rawKey, ...rawValueParts] = pair.split(":");
      const key = rawKey?.trim();
      const value = rawValueParts.join(":").trim();

      if (key && value) {
        result[key] = value;
      }

      return result;
    }, {});
}

function stringifyAttributes(attributes) {
  return Object.entries(attributes ?? {})
    .map(([key, value]) => `${key}:${value}`)
    .join(", ");
}

export function ProductsPage() {
  const [products, setProducts] = useState([]);
  const [loadingProducts, setLoadingProducts] = useState(true);
  const [productsError, setProductsError] = useState("");
  const [selectedProductId, setSelectedProductId] = useState("");
  const [editingProductId, setEditingProductId] = useState("");
  const [productForm, setProductForm] = useState(defaultProductForm);
  const [submittingProduct, setSubmittingProduct] = useState(false);
  const [productActionError, setProductActionError] = useState("");

  const [variants, setVariants] = useState([]);
  const [loadingVariants, setLoadingVariants] = useState(false);
  const [variantsError, setVariantsError] = useState("");
  const [editingVariantId, setEditingVariantId] = useState("");
  const [variantForm, setVariantForm] = useState(defaultVariantForm);
  const [submittingVariant, setSubmittingVariant] = useState(false);
  const [variantActionError, setVariantActionError] = useState("");

  const selectedProduct = useMemo(
    () => products.find((product) => product.id === selectedProductId) ?? null,
    [products, selectedProductId]
  );

  const loadProducts = useCallback(async () => {
    setLoadingProducts(true);
    setProductsError("");

    try {
      const result = await listProducts({ page: 0, pageSize: 50 });
      setProducts(result.items);
      setSelectedProductId((current) => current || result.items[0]?.id || "");
    } catch (error) {
      setProductsError(getErrorMessage(error));
    } finally {
      setLoadingProducts(false);
    }
  }, []);

  const loadVariants = useCallback(async (productId) => {
    if (!productId) {
      setVariants([]);
      return;
    }

    setLoadingVariants(true);
    setVariantsError("");

    try {
      const result = await listProductVariants(productId, { page: 0, pageSize: 50 });
      setVariants(result.items);
    } catch (error) {
      setVariantsError(getErrorMessage(error));
    } finally {
      setLoadingVariants(false);
    }
  }, []);

  useEffect(() => {
    loadProducts();
  }, [loadProducts]);

  useEffect(() => {
    loadVariants(selectedProductId);
  }, [loadVariants, selectedProductId]);

  function startEditProduct(product) {
    setEditingProductId(product.id);
    setProductForm({
      name: product.name,
      description: product.description,
      baseSku: product.baseSku,
      category: product.category,
      isActive: product.isActive,
    });
  }

  function resetProductForm() {
    setEditingProductId("");
    setProductForm(defaultProductForm);
    setProductActionError("");
  }

  async function handleProductSubmit(event) {
    event.preventDefault();
    setSubmittingProduct(true);
    setProductActionError("");

    try {
      if (editingProductId) {
        await updateProduct(editingProductId, productForm);
      } else {
        await createProduct(productForm);
      }

      await loadProducts();
      resetProductForm();
    } catch (error) {
      setProductActionError(getErrorMessage(error));
    } finally {
      setSubmittingProduct(false);
    }
  }

  function startEditVariant(variant) {
    setEditingVariantId(variant.id);
    setVariantForm({
      sku: variant.sku,
      attributesText: stringifyAttributes(variant.attributes),
      price: String(variant.price),
      cost: String(variant.cost),
      stockOnHand: String(variant.stock),
      isActive: variant.isActive,
    });
  }

  function resetVariantForm() {
    setEditingVariantId("");
    setVariantForm(defaultVariantForm);
    setVariantActionError("");
  }

  async function handleVariantSubmit(event) {
    event.preventDefault();
    setSubmittingVariant(true);
    setVariantActionError("");

    try {
      const payload = {
        sku: variantForm.sku,
        attributes: parseAttributes(variantForm.attributesText),
        price: Number(variantForm.price),
        cost: Number(variantForm.cost),
        stockOnHand: Number(variantForm.stockOnHand),
        isActive: variantForm.isActive,
      };

      if (editingVariantId) {
        await updateProductVariant(editingVariantId, payload);
      } else if (selectedProductId) {
        await createProductVariant(selectedProductId, payload);
      }

      await loadVariants(selectedProductId);
      resetVariantForm();
    } catch (error) {
      setVariantActionError(getErrorMessage(error));
    } finally {
      setSubmittingVariant(false);
    }
  }

  return (
    <section className="mx-auto flex w-full max-w-7xl flex-col gap-4">
      <header className="rounded-xl border border-slate-200 bg-white p-5">
        <p className="text-xs font-medium uppercase tracking-[0.14em] text-slate-500">Catalog</p>
        <h1 className="mt-1 text-2xl font-semibold tracking-tight text-slate-900">Products</h1>
        <p className="mt-2 text-sm text-slate-600">
          Manage products and variants using the real API contract.
        </p>
      </header>

      <div className="grid grid-cols-1 gap-4 xl:grid-cols-[1.3fr_1fr]">
        <div className="flex flex-col gap-4">
          <article className="rounded-xl border border-slate-200 bg-white p-4">
            <h2 className="text-sm font-semibold text-slate-900">Product list</h2>
            <RequestState
              loading={loadingProducts}
              error={productsError}
              isEmpty={products.length === 0}
              emptyTitle="No products yet"
              emptyDescription="Create your first product from the form."
            >
              <div className="mt-3 space-y-2">
                {products.map((product) => (
                  <button
                    type="button"
                    key={product.id}
                    className={`w-full rounded-lg border px-3 py-2 text-left text-sm ${
                      selectedProductId === product.id
                        ? "border-slate-900 bg-slate-900 text-white"
                        : "border-slate-200 bg-slate-50 text-slate-800"
                    }`}
                    onClick={() => {
                      setSelectedProductId(product.id);
                      resetVariantForm();
                    }}
                  >
                    <p className="font-medium">{product.name}</p>
                    <p className="text-xs opacity-80">
                      {product.baseSku} - {product.category}
                    </p>
                    <div className="mt-2">
                      <Button
                        size="xs"
                        variant={selectedProductId === product.id ? "secondary" : "outline"}
                        onClick={(event) => {
                          event.stopPropagation();
                          startEditProduct(product);
                        }}
                      >
                        Edit product
                      </Button>
                    </div>
                  </button>
                ))}
              </div>
            </RequestState>
          </article>

          <article className="rounded-xl border border-slate-200 bg-white p-4">
            <h2 className="text-sm font-semibold text-slate-900">
              Variants {selectedProduct ? `for ${selectedProduct.name}` : ""}
            </h2>
            <RequestState
              loading={loadingVariants}
              error={variantsError}
              isEmpty={!selectedProduct || variants.length === 0}
              emptyTitle="No variants yet"
              emptyDescription={
                selectedProduct
                  ? "Create a variant for this product."
                  : "Select a product to load variants."
              }
            >
              <div className="mt-3 space-y-2">
                {variants.map((variant) => (
                  <div key={variant.id} className="rounded-lg border border-slate-200 p-3 text-sm">
                    <p className="font-medium text-slate-900">{variant.sku}</p>
                    <p className="text-xs text-slate-600">{stringifyAttributes(variant.attributes)}</p>
                    <p className="mt-1 text-xs text-slate-600">
                      Price: {formatCurrency(variant.price)} | Stock: {variant.stock}
                    </p>
                    <div className="mt-2">
                      <Button size="xs" variant="outline" onClick={() => startEditVariant(variant)}>
                        Edit variant
                      </Button>
                    </div>
                  </div>
                ))}
              </div>
            </RequestState>
          </article>
        </div>

        <div className="flex flex-col gap-4">
          <article className="rounded-xl border border-slate-200 bg-white p-4">
            <h2 className="text-sm font-semibold text-slate-900">
              {editingProductId ? "Edit product" : "Create product"}
            </h2>
            <form className="mt-3 space-y-3" onSubmit={handleProductSubmit}>
              <input
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                placeholder="Name"
                value={productForm.name}
                onChange={(event) => setProductForm((prev) => ({ ...prev, name: event.target.value }))}
                required
              />
              <input
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                placeholder="Description"
                value={productForm.description}
                onChange={(event) =>
                  setProductForm((prev) => ({ ...prev, description: event.target.value }))
                }
              />
              <input
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                placeholder="Base SKU"
                value={productForm.baseSku}
                onChange={(event) =>
                  setProductForm((prev) => ({ ...prev, baseSku: event.target.value }))
                }
                required
              />
              <input
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                placeholder="Category"
                value={productForm.category}
                onChange={(event) =>
                  setProductForm((prev) => ({ ...prev, category: event.target.value }))
                }
                required
              />
              <label className="flex items-center gap-2 text-sm text-slate-700">
                <input
                  type="checkbox"
                  checked={productForm.isActive}
                  onChange={(event) =>
                    setProductForm((prev) => ({ ...prev, isActive: event.target.checked }))
                  }
                />
                Active
              </label>
              {productActionError ? <p className="text-xs text-red-700">{productActionError}</p> : null}
              <div className="flex gap-2">
                <Button type="submit" disabled={submittingProduct}>
                  {submittingProduct ? "Saving..." : editingProductId ? "Update product" : "Create product"}
                </Button>
                {editingProductId ? (
                  <Button type="button" variant="outline" onClick={resetProductForm}>
                    Cancel
                  </Button>
                ) : null}
              </div>
            </form>
          </article>

          <article className="rounded-xl border border-slate-200 bg-white p-4">
            <h2 className="text-sm font-semibold text-slate-900">
              {editingVariantId ? "Edit variant" : "Create variant"}
            </h2>
            <form className="mt-3 space-y-3" onSubmit={handleVariantSubmit}>
              <input
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                placeholder="SKU"
                value={variantForm.sku}
                onChange={(event) => setVariantForm((prev) => ({ ...prev, sku: event.target.value }))}
                required
                disabled={!selectedProductId}
              />
              <input
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                placeholder="Attributes (size:M, color:black)"
                value={variantForm.attributesText}
                onChange={(event) =>
                  setVariantForm((prev) => ({ ...prev, attributesText: event.target.value }))
                }
                required
                disabled={!selectedProductId}
              />
              <div className="grid grid-cols-3 gap-2">
                <input
                  className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  placeholder="Price"
                  type="number"
                  min="0"
                  step="0.01"
                  value={variantForm.price}
                  onChange={(event) => setVariantForm((prev) => ({ ...prev, price: event.target.value }))}
                  required
                  disabled={!selectedProductId}
                />
                <input
                  className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  placeholder="Cost"
                  type="number"
                  min="0"
                  step="0.01"
                  value={variantForm.cost}
                  onChange={(event) => setVariantForm((prev) => ({ ...prev, cost: event.target.value }))}
                  required
                  disabled={!selectedProductId}
                />
                <input
                  className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  placeholder="Stock"
                  type="number"
                  min="0"
                  value={variantForm.stockOnHand}
                  onChange={(event) =>
                    setVariantForm((prev) => ({ ...prev, stockOnHand: event.target.value }))
                  }
                  required
                  disabled={!selectedProductId}
                />
              </div>
              <label className="flex items-center gap-2 text-sm text-slate-700">
                <input
                  type="checkbox"
                  checked={variantForm.isActive}
                  onChange={(event) =>
                    setVariantForm((prev) => ({ ...prev, isActive: event.target.checked }))
                  }
                />
                Active
              </label>
              {variantActionError ? <p className="text-xs text-red-700">{variantActionError}</p> : null}
              <div className="flex gap-2">
                <Button type="submit" disabled={submittingVariant || !selectedProductId}>
                  {submittingVariant ? "Saving..." : editingVariantId ? "Update variant" : "Create variant"}
                </Button>
                {editingVariantId ? (
                  <Button type="button" variant="outline" onClick={resetVariantForm}>
                    Cancel
                  </Button>
                ) : null}
              </div>
            </form>
          </article>
        </div>
      </div>
    </section>
  );
}
