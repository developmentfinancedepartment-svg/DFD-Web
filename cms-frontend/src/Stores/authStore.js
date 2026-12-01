import { defineStore } from "pinia";
import axios from "axios";
import baseURL from "../Services/baseURL";
import axiosInstance from "../axiosInstance";

axios.defaults.withCredentials = true;
delete axios.defaults.headers.common["Authorization"];

export const IDLE_TIMEOUT_MS = 15 * 60 * 1000; // 15 minutes wall-clock idle limit
const LAST_ACTIVITY_KEY = "dfd_last_activity";

const LEGACY_AUTH_KEYS = [
  "token",
  "jwt",
  "accessToken",
  "refreshToken",
  "authToken",
  "role",
  "username",
  "rememberDevice",
  "user",
];

/**
 * Purges any legacy browser-stored JWTs or auth metadata on startup and logout.
 * Authentication is managed strictly via backend-issued HttpOnly cookies.
 */
export function purgeLegacyAuthStorage() {
  try {
    LEGACY_AUTH_KEYS.forEach((key) => {
      localStorage.removeItem(key);
      sessionStorage.removeItem(key);
    });
  } catch {
    // Ignore storage access errors in restricted environments
  }
  try {
    document.cookie = "accessToken=; Path=/; Max-Age=0; SameSite=Lax";
  } catch {
    // Ignore cookie errors
  }
  delete axios.defaults.headers.common["Authorization"];
}

export function getLastActivityTimestamp() {
  try {
    const raw = localStorage.getItem(LAST_ACTIVITY_KEY);
    if (!raw) return 0;
    const parsed = Number(raw);
    return Number.isFinite(parsed) && parsed > 0 ? parsed : 0;
  } catch {
    return 0;
  }
}

export function setLastActivityTimestamp(ts = Date.now()) {
  try {
    localStorage.setItem(LAST_ACTIVITY_KEY, String(ts));
  } catch {
    // Ignore storage access errors
  }
}

export function clearLastActivityTimestamp() {
  try {
    localStorage.removeItem(LAST_ACTIVITY_KEY);
  } catch {
    // Ignore storage access errors
  }
}

export function isWallClockIdleExceeded(fallbackTimestamp = 0) {
  const persisted = getLastActivityTimestamp();
  const reference = persisted || fallbackTimestamp;
  if (!reference) return false;
  return Date.now() - reference > IDLE_TIMEOUT_MS;
}

export function normalizeCmsRole(raw) {
  if (!raw) return "";
  let s = String(raw).trim().toUpperCase().replace(/-/g, "_").replace(/ /g, "_");
  if (s.startsWith("ROLE_")) {
    s = s.slice(5);
  }
  if (s === "SUPERADMIN" || s === "SUPER_ADMIN") return "SUPER_ADMIN";
  if (s === "ADMIN" || s === "CONTENT_ADMIN") return "CONTENT_ADMIN";
  if (s === "EDITOR" || s === "CONTENT_EDITOR") return "CONTENT_EDITOR";
  if (s === "USER" || s === "MEDIA_OFFICER") return "MEDIA_OFFICER";
  return s;
}

export const ROLE_LABELS = {
  SUPER_ADMIN: "Super Administrator",
  CONTENT_ADMIN: "Content Administrator",
  CONTENT_EDITOR: "Content Editor",
  MEDIA_OFFICER: "Media Officer",
};

export const useAuthStore = defineStore("auth", {
  state: () => ({
    isAuthenticated: false,
    userId: "",
    username: "",
    fullName: "",
    email: "",
    role: "",
    roles: [],
    mustChangePassword: false,
    permissions: [],
    user: null,
    status: "",
    sessionChecked: false,
    lastActivityTime: getLastActivityTimestamp() || 0,
  }),

  getters: {
    isSuperAdmin: (state) => state.role === "SUPER_ADMIN",
    isContentAdmin: (state) => state.role === "CONTENT_ADMIN",
    isContentEditor: (state) => state.role === "CONTENT_EDITOR",
    isMediaOfficer: (state) => state.role === "MEDIA_OFFICER",
    roleDisplayName: (state) => ROLE_LABELS[state.role] || "Administrator",

    // Granular UI Permissions
    canManageUsers: (state) => state.role === "SUPER_ADMIN",
    canViewAuditLogs: (state) => state.role === "SUPER_ADMIN",
    canDelete: (state) => ["SUPER_ADMIN", "CONTENT_ADMIN"].includes(state.role),
    canManageTeam: (state) => ["SUPER_ADMIN", "CONTENT_ADMIN"].includes(state.role),
    canManageMetrics: (state) => ["SUPER_ADMIN", "CONTENT_ADMIN"].includes(state.role),
    canManagePublications: (state) => ["SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR"].includes(state.role),
    canManageSchemes: (state) => ["SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR"].includes(state.role),
    canManageFieldVisits: (state) => ["SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR"].includes(state.role),
    canManageGallery: (state) => ["SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR", "MEDIA_OFFICER"].includes(state.role),
    canManageNews: (state) => ["SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR", "MEDIA_OFFICER"].includes(state.role),
    hasPermission: (state) => (perm) =>
      state.role === "SUPER_ADMIN" || (Array.isArray(state.permissions) && state.permissions.includes(perm)),
  },

  actions: {
    setUserProfile(data) {
      if (!data) return;
      const rawRoles = Array.isArray(data.roles)
        ? data.roles
        : data.role
        ? [data.role]
        : [];
      const normalizedRoles = rawRoles.map(normalizeCmsRole).filter(Boolean);
      const primaryRole = normalizeCmsRole(data.role) || (normalizedRoles.length > 0 ? normalizedRoles[0] : "");
      const permissions = Array.isArray(data.permissions) ? data.permissions : [];
      const mustChange = Boolean(data.mustChangePassword);

      this.isAuthenticated = true;
      this.userId = data.userId || "";
      this.username = data.username || "";
      this.fullName = data.fullName || "";
      this.email = data.email || "";
      this.role = primaryRole;
      this.roles = normalizedRoles.length ? normalizedRoles : (primaryRole ? [primaryRole] : []);
      this.mustChangePassword = mustChange;
      this.permissions = permissions;
      this.user = {
        userId: this.userId,
        username: this.username,
        fullName: this.fullName,
        email: this.email,
        role: this.role,
        mustChangePassword: this.mustChangePassword,
        permissions: this.permissions,
      };
      this.sessionChecked = true;
    },

    clearLocalState() {
      purgeLegacyAuthStorage();
      clearLastActivityTimestamp();
      this.isAuthenticated = false;
      this.userId = "";
      this.username = "";
      this.fullName = "";
      this.email = "";
      this.role = "";
      this.roles = [];
      this.mustChangePassword = false;
      this.permissions = [];
      this.user = null;
      this.status = "";
      this.lastActivityTime = 0;
      this.sessionChecked = false;
    },

    async login(credentials, rememberDevice = false) {
      try {
        purgeLegacyAuthStorage();
        const response = await baseURL.post(
          "/api/auth/login",
          {
            username: credentials.username,
            password: credentials.password,
            rememberDevice: Boolean(rememberDevice),
          },
          { withCredentials: true }
        );

        this.setUserProfile(response.data);
        this.touchActivity();
        this.status = "success";
        return response.data;
      } catch (error) {
        this.status = "error";
        throw error;
      }
    },

    /**
     * Replaces temporary password on mandatory first login.
     */
    async changeInitialPassword({ currentPassword, newPassword }) {
      const response = await axiosInstance.post(
        "/api/auth/change-initial-password",
        { currentPassword, newPassword },
        { withCredentials: true }
      );
      if (response.data && response.data.username) {
        this.setUserProfile({ ...response.data, mustChangePassword: false });
      } else {
        this.mustChangePassword = false;
        if (this.user) {
          this.user.mustChangePassword = false;
        }
      }
      this.touchActivity();
      return response.data;
    },

    /**
     * Verifies active session with backend GET /api/auth/me using HttpOnly cookies.
     * Goes through axiosInstance so an expired access cookie triggers a single silent refresh.
     */
    async fetchCurrentUser() {
      try {
        const response = await axiosInstance.get("/api/auth/me", {
          _skipAuthRedirect: true,
        });
        if (response.data && response.data.username) {
          this.setUserProfile(response.data);
          if (!this.lastActivityTime) {
            this.touchActivity();
          }
          return true;
        }
        this.clearLocalState();
        this.sessionChecked = true;
        return false;
      } catch {
        this.clearLocalState();
        this.sessionChecked = true;
        return false;
      }
    },

    async refreshSession() {
      const response = await baseURL.post(
        "/api/auth/refresh",
        {},
        { withCredentials: true }
      );
      if (response.data && response.data.username) {
        this.setUserProfile(response.data);
      }
      this.touchActivity();
      return response.data;
    },

    async logout() {
      try {
        await baseURL.post("/api/auth/logout", {}, { withCredentials: true });
      } catch {
        // Ignore network errors during logout
      }
      this.clearLocalState();
    },

    touchActivity() {
      const now = Date.now();
      this.lastActivityTime = now;
      if (this.isAuthenticated) {
        setLastActivityTimestamp(now);
      }
    },

    getLastActivity() {
      return getLastActivityTimestamp() || this.lastActivityTime || Date.now();
    },

    isIdleExpired() {
      return isWallClockIdleExceeded(this.lastActivityTime);
    },
  },
});
