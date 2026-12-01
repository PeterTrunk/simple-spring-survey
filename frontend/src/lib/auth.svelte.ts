import Keycloak from 'keycloak-js';
import {
    PUBLIC_KEYCLOAK_URL,
    PUBLIC_KEYCLOAK_REALM,
    PUBLIC_KEYCLOAK_CLIENT
} from '$env/static/public';

const keycloak = new Keycloak({
    url: PUBLIC_KEYCLOAK_URL,
    realm: PUBLIC_KEYCLOAK_REALM,
    clientId: PUBLIC_KEYCLOAK_CLIENT
});

export const auth = $state({ ready: false, username: '' });

let initPromise: Promise<void> | null = null;

// Ha nincs bejelentkezve akkor átirányít a Keycloak loginjára, majd vissatér.
export function initAuth(): Promise<void> {
    initPromise ??= (async () => {
        await keycloak.init({
            onLoad: 'login-required',
            pkceMethod: 'S256',
            checkLoginIframe: false
        });

        auth.username = (keycloak.tokenParsed?.preferred_username as string) ?? '';
        auth.ready = true;
    })();
    return initPromise;
}

export async function getToken(): Promise<string> {
    await initAuth();
    try {
        await keycloak.updateToken(30); // frissít, ha 30 secen belül lejárna
    } catch {
        await keycloak.login();
    }
    return keycloak.token!;
}

export function logout() {
    keycloak.logout({ redirectUri: window.location.origin });
}
