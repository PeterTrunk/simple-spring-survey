import { defineEnvVars } from '@sveltejs/kit/env';

export const variables = defineEnvVars({
    PUBLIC_KEYCLOAK_URL: { public: true },
    PUBLIC_KEYCLOAK_REALM: { public: true },
    PUBLIC_KEYCLOAK_CLIENT: { public: true }
});