import { getToken } from './auth.svelte';

export interface FieldErrorDto {
    field: string;
    message: string;
}

export interface Problem {
    title?: string;
    detail?: string;
    errors?: FieldErrorDto[];
}

export class ApiError extends Error {
    constructor(public status: number, public problem: Problem | null) {
        super(problem?.detail ?? `HTTP ${status}`);
    }

    // A saját javás hibát-t (common/FieldError.java) feloldja.
    fieldErrors(): Record<string, string> {
        return Object.fromEntries((this.problem?.errors ?? []).map((e) => [e.field, e.message]));
    }
}

type Method = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';

export async function api<T>(path: string, method: Method = 'GET', body?: unknown): Promise<T> {
    const token = await getToken();
    const res = await fetch(`/api${path}`, {
        method,
        headers: {
            Authorization: `Bearer ${token}`,
            ...(body !== undefined ? { 'Content-Type': 'application/json' } : {})
        },
        body: body !== undefined ? JSON.stringify(body) : undefined
    });

    if (res.status === 204) return undefined as T;
    const data = await res.json().catch(() => null);
    if (!res.ok) throw new ApiError(res.status, data);
    return data as T;
}
