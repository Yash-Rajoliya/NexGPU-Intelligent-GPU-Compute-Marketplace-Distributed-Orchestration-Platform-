export interface OperatorUser {
  id: string;
  email: string;
  displayName?: string;
  role?: string;
}

export interface OperatorStoreState {
  operator: OperatorUser | null;
  accessToken: string | null;
  selectedRegion: string;
  selectedClusterId: string | null;
  selectedIncidentId: string | null;
  pollIntervalMs: number;
  lastRefreshedAt: string | null;
}

type OperatorListener = (state: OperatorStoreState) => void;

const TOKEN_STORAGE_KEY = "dgcm.operator.console.token.v1";

function readInitialToken(): string | null {
  try {
    return window.localStorage.getItem(TOKEN_STORAGE_KEY);
  } catch {
    return null;
  }
}

function writeToken(token: string | null): void {
  try {
    if (token) {
      window.localStorage.setItem(TOKEN_STORAGE_KEY, token);
    } else {
      window.localStorage.removeItem(TOKEN_STORAGE_KEY);
    }
  } catch {
    // Ignore storage errors
  }
}

const initialToken = readInitialToken();

let state: OperatorStoreState = {
  operator: initialToken
    ? { id: "op-admin", email: "ops@dgcm.local", displayName: "Platform Operator", role: "PLATFORM_OPERATOR" }
    : { id: "op-admin", email: "ops@dgcm.local", displayName: "Platform Operator", role: "PLATFORM_OPERATOR" },
  accessToken: initialToken,
  selectedRegion: "ALL",
  selectedClusterId: null,
  selectedIncidentId: null,
  pollIntervalMs: 10000,
  lastRefreshedAt: null,
};

const listeners = new Set<OperatorListener>();

function emit(): void {
  for (const listener of listeners) {
    listener(state);
  }
}

export const operatorStore = {
  getState(): OperatorStoreState {
    return state;
  },

  subscribe(listener: OperatorListener): () => void {
    listeners.add(listener);
    return () => {
      listeners.delete(listener);
    };
  },

  setSession(token: string | null, operator?: OperatorUser | null): void {
    writeToken(token);
    state = {
      ...state,
      accessToken: token,
      operator: operator !== undefined ? operator : state.operator,
    };
    emit();
  },

  setSelectedRegion(region: string): void {
    state = { ...state, selectedRegion: region };
    emit();
  },

  setSelectedClusterId(clusterId: string | null): void {
    state = { ...state, selectedClusterId: clusterId };
    emit();
  },

  setSelectedIncidentId(incidentId: string | null): void {
    state = { ...state, selectedIncidentId: incidentId };
    emit();
  },

  setPollIntervalMs(pollIntervalMs: number): void {
    state = { ...state, pollIntervalMs: Math.max(0, pollIntervalMs) };
    emit();
  },

  markRefreshed(timestamp = new Date().toISOString()): void {
    state = { ...state, lastRefreshedAt: timestamp };
    emit();
  },
};