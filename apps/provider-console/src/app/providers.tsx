import {
  createContext,
  useCallback,
  useContext,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import type { UserProfile } from "../../types/user";

export interface ProviderProfile {
  id: string;
  tenantId: string;
  name: string;
  status: "PENDING" | "ACTIVE" | "SUSPENDED" | "REJECTED";
  region: string;
  createdAt?: string;
}

interface ProviderSession {
  accessToken: string;
  user: UserProfile;
  provider: ProviderProfile | null;
}

interface AppContextValue extends ProviderSession {
  setSession: (session: ProviderSession) => void;
  setProvider: (provider: ProviderProfile) => void;
  clearSession: () => void;
}

const AppContext = createContext<AppContextValue | null>(null);

export function AppProviders({ children }: { children: ReactNode }) {
  const [session, setSessionState] = useState<ProviderSession>({
    accessToken: "",
    user: {
      id: "",
      tenantId: "",
      email: "",
      displayName: "",
    },
    provider: null,
  });

  const setSession = useCallback((next: ProviderSession) => {
    setSessionState(next);
  }, []);

  const setProvider = useCallback((provider: ProviderProfile) => {
    setSessionState((current) => ({ ...current, provider }));
  }, []);

  const clearSession = useCallback(() => {
    setSessionState({
      accessToken: "",
      user: { id: "", tenantId: "", email: "", displayName: "" },
      provider: null,
    });
  }, []);

  const value = useMemo(
    () => ({ ...session, setSession, setProvider, clearSession }),
    [session, setSession, setProvider, clearSession],
  );

  return <AppContext.Provider value={value}>{children}</AppContext.Provider>;
}

export function useApp() {
  const context = useContext(AppContext);
  if (!context) {
    throw new Error("useApp must be used inside AppProviders.");
  }
  return context;
}