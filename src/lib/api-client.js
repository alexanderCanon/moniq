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

async function parseResponse(response) {
  const contentType = response.headers.get("content-type") ?? "";
  const isJson = contentType.includes("application/json");
  const payload = isJson ? await response.json() : await response.text();

  if (!response.ok) {
    throw new ApiError("Request failed", {
      status: response.status,
      code: payload?.error?.code ?? "REQUEST_FAILED",
      details: payload?.error?.details ?? payload ?? null,
    });
  }

  return payload;
}

/**
 * Shared HTTP client for all backend calls.
 */
export async function apiRequest(path, options = {}) {
  const {
    method = "GET",
    query,
    headers,
    body,
    signal,
  } = options;

  const requestInit = {
    method,
    signal,
    headers: {
      "Content-Type": "application/json",
      ...headers,
    },
  };

  if (body !== undefined) {
    requestInit.body = JSON.stringify(body);
  }

  const response = await fetch(buildUrl(path, query), requestInit);
  return parseResponse(response);
}
