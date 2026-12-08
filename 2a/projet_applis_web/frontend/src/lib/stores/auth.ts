import { writable } from 'svelte/store';

// Clé de stockage pour le token JWT dans localStorage
const STORAGE_KEY = 'jwt';

// Fonction pour vérifier si un token JWT est expiré
function estExpire(token: string): boolean {
    try {
        const payloadBase64 = token.split('.')[1];

        if (!payloadBase64) {
            return true;
        }

        const payloadJson = atob(payloadBase64);
        const payload = JSON.parse(payloadJson);

        return payload.exp * 1000 < Date.now();
    } catch {
        return true;
    }
}

// Création d'un store Svelte pour gérer l'authentification
function createAuthStore() {
    const stored =
        typeof window !== 'undefined'
            ? localStorage.getItem(STORAGE_KEY)
            : null;

    const { subscribe, set } = writable<string | null>(
        stored && !estExpire(stored) ? stored : null
    );

    return {
        subscribe,

        login: (token: string) => {
            localStorage.setItem(STORAGE_KEY, token);
            set(token);
        },

        logout: () => {
            localStorage.removeItem(STORAGE_KEY);
            set(null);
        },

        init: () => {
            const stored = localStorage.getItem(STORAGE_KEY);

            if (!stored) {
                return;
            }

            if (estExpire(stored)) {
                localStorage.removeItem(STORAGE_KEY);
                set(null);
                return;
            }

            set(stored);
        }
    };
}

export const tokenAuth = createAuthStore();