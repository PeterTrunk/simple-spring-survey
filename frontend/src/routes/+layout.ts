import { initAuth } from '#lib/auth.svelte.ts';

export const ssr = false;
export const prerender = false;

export const load = async () => {
    await initAuth();
};
