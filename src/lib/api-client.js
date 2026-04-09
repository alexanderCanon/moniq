import { env } from "@/config/env";

/**
 * Normalized API error shape to simplify UI error handling.
 */
export class ApiError extends Error {
  constructor(message, details = {}) {
    super(message);
    this.name = "ApiError";
    this.status = details.status ?? 500;
    this.code = details.code ?? "UNEXPECTED_ERROR";
    this.details = details.details ?? null;
    this.meta = details.meta ?? null;
  }
}

function buildUrl(path, query) {
  const url = new URL(path, env.apiBaseUrl);

  if (query) {
    Object.entries(query).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== "") {
        url.searchParams.set(key, String(value));
      }
    });
  }

  return url.toString();
}

function buildAuthorizationHeader() {
  if (!env.apiUsername || !env.apiPassword) {
    return null;
  }

  return `Basic ${btoa(`${env.apiUsername}:${env.apiPassword}`)}`;
}

async function parseEnvelope(response) {
  const contentType = response.headers.get("content-type") ?? "";
  const isJson = contentType.includes("application/json");
  const payload = isJson ? await response.json() : null;

  if (!response.ok) {
    throw new ApiError(
      payload?.error?.message ?? `Request failed with status ${response.status}`,
      {
        status: response.status,
        code: payload?.error?.code ?? "REQUEST_FAILED",
        details: payload?.error?.details ?? null,
        meta: payload?.meta ?? null,
      }
    );
  }

  if (!payload || typeof payload !== "object") {
    throw new ApiError("Unexpected response format", {
      status: response.status,
      code: "INVALID_RESPONSE",
    });
  }

  if (payload.error) {
    throw new ApiError(payload.error.message ?? "Request failed", {
      status: response.status,
      code: payload.error.code ?? "REQUEST_FAILED",
      details: payload.error.details ?? null,
      meta: payload.meta ?? null,
    });
  }

  return {
    data: payload.data ?? null,
    meta: payload.meta ?? null,
  };
}

/**
 * Shared HTTP client for all backend calls.
 */
export async function apiRequest(path, options = {}) {
  const { method = "GET", query, headers, body, signal } = options;
  const authHeader = buildAuthorizationHeader();

  const requestHeaders = {
    Accept: "application/json",
    ...headers,
  };

  if (authHeader) {
    requestHeaders.Authorization = authHeader;
  }

  if (body !== undefined) {
    requestHeaders["Content-Type"] = "application/json";
  }

  const response = await fetch(buildUrl(path, query), {
    method,
    signal,
    headers: requestHeaders,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  return parseEnvelope(response);
}
