import { create } from "zustand";

export interface AuthUser {
  userId: number;
  email: string;
  firstName: string;
  lastName: string;
  role: string; // e.g., "STUDENT", "RECRUITER", "TPO"
}

interface StoredAuthData {
  accessToken: string | null;
  refreshToken: string | null;
  user: AuthUser | null;
  isLoggedIn: boolean;
  rememberMe: boolean;
}

interface AuthState extends StoredAuthData {
  login: (
    accessToken: string,
    refreshToken: string,
    user: AuthUser,
    rememberMe: boolean
  ) => void;
  setAccessToken: (accessToken: string) => void;
  logout: () => void;
}

const STORAGE_KEY = "auth-storage";

const getStoredAuth = (): StoredAuthData => {
  const raw =
    localStorage.getItem(STORAGE_KEY) || sessionStorage.getItem(STORAGE_KEY);

  if (!raw) {
    return {
      accessToken: null,
      refreshToken: null,
      user: null,
      isLoggedIn: false,
      rememberMe: false,
    };
  }

  try {
    return JSON.parse(raw) as StoredAuthData;
  } catch {
    return {
      accessToken: null,
      refreshToken: null,
      user: null,
      isLoggedIn: false,
      rememberMe: false,
    };
  }
};

const useAuthStore = create<AuthState>((set, get) => {
  const stored = getStoredAuth();

  return {
    accessToken: stored.accessToken,
    refreshToken: stored.refreshToken,
    user: stored.user,
    isLoggedIn: stored.isLoggedIn,
    rememberMe: stored.rememberMe,

    login: (accessToken, refreshToken, user, rememberMe) => {
      const authData: StoredAuthData = {
        accessToken,
        refreshToken,
        user,
        isLoggedIn: true,
        rememberMe,
      };

      const storage = rememberMe ? localStorage : sessionStorage;
      storage.setItem(STORAGE_KEY, JSON.stringify(authData));

      if (rememberMe) {
        sessionStorage.removeItem(STORAGE_KEY);
      } else {
        localStorage.removeItem(STORAGE_KEY);
      }

      set(authData);
    },

    // Used by Axios interceptor when refreshing an expired 15-min JWT
    setAccessToken: (accessToken) => {
      const current = get();// reads current { refreshToken, user, isLoggedIn, rememberMe }
      const updated: StoredAuthData = {
        accessToken,
        refreshToken: current.refreshToken,
        user: current.user,
        isLoggedIn: current.isLoggedIn,
        rememberMe: current.rememberMe,
      };

      const storage = current.rememberMe ? localStorage : sessionStorage;
      storage.setItem(STORAGE_KEY, JSON.stringify(updated));

      set({ accessToken });
    },

    logout: () => {
      localStorage.removeItem(STORAGE_KEY);
      sessionStorage.removeItem(STORAGE_KEY);

      set({
        accessToken: null,
        refreshToken: null,
        user: null,
        isLoggedIn: false,
        rememberMe: false,
      });
    },
  };
});

export default useAuthStore;
