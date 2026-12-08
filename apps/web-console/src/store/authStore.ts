import { STORAGE_KEYS } from "../utils/constants";

export interface AuthUser {
  id: string;
  email: string;
  displayName?: string;
  role?: string;
  tenantId?: string;
}

export interface AuthSession {
  token: string;
  refreshToken?: string;
  expiresAt?: string;
  user: AuthUser;
}

export interface AuthStoreState {
  session: AuthSession | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  error: string | null;
}

type Listener = (state: AuthStoreState) => void;

function readPersistedSession(): AuthSession | null {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEYS.AUTH_SESSION);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as AuthSession;
    if (!parsed?.token || !parsed?.user?.email) return null;
    return parsed;
  } catch {
    return null;
  }
}

function writePersistedSession(session: AuthSession | null): void {
  try {
    if (session) {
      window.localStorage.setItem(STORAGE_KEYS.AUTH_SESSION, JSON.stringify(session));
    } else {
      window.localStorage.removeItem(STORAGE_KEYS.AUTH_SESSION);
    }
  } catch {
    // Ignore storage quota or restricted-context errors
  }
}

const initialSession = readPersistedSession();

let state: AuthStoreState = {
  session: initialSession,
  isAuthenticated: Boolean(initialSession?.token),
  isLoading: false,
  error: null,
};

const listeners = new Set<Listener>();

function emit(): void {
  for (const listener of listeners) {
    listener(state);
  }
}

export const authStore = {
  getState(): AuthStoreState {
    return state;
  },

  subscribe(listener: Listener): () => void {
    listeners.add(listener);
    return () => {
      listeners.delete(listener);
    };
  },

  setLoading(isLoading: boolean): void {
    state = { ...state, isLoading };
    emit();
  },

  setError(error: string | null): void {
    state = { ...state, error, isLoading: false };
    emit();
  },

  setSession(session: AuthSession | null): void {
    writePersistedSession(session);
    state = {
      session,
      isAuthenticated: Boolean(session?.token),
      isLoading: false,
      error: null,
    };
    emit();
  },

  updateUser(partialUser: Partial<AuthUser>): void {
    if (!state.session) return;
    const updated: AuthSession = {
      ...state.session,
      user: {
        ...state.session.user,
        ...partialUser,
      },
    };
    writePersistedSession(updated);
    state = {
      ...state,
      session: updated,
      isAuthenticated: Boolean(updated.token),
    };
    emit();
  },

  clearSession(): void {
    writePersistedSession(null);
    state = {
      session: null,
      isAuthenticated: false,
      isLoading: false,
      error: null,
    };
    emit();
  },
};