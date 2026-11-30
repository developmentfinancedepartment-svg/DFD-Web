import { defineStore } from "pinia";
import axios from "axios";
import baseURL from "../Services/baseURL";

axios.defaults.withCredentials = true;

function getCookie(name) {
  const match = document.cookie.match(new RegExp("(^| )" + name + "=([^;]+)"));
  return match ? decodeURIComponent(match[2]) : "";
}

function parseJwtPayload(token) {
  if (!token) return null;
  try {
    const base64Url = token.split(".")[1];
    if (!base64Url) return null;
    const base64 = base64Url.replace(/-/g, "+").replace(/_/g, "/");
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split("")
        .map((c) => "%" + ("00" + c.charCodeAt(0).toString(16)).slice(-2))
        .join("")
    );
    return JSON.parse(jsonPayload);
  } catch {
    return null;
  }
}

export function getStoredToken() {
  return (
    sessionStorage.getItem("accessToken") ||
    localStorage.getItem("accessToken") ||
    getCookie("accessToken") ||
    ""
  );
}

export function setStoredSession(token, role, username, rememberDevice = false) {
  if (rememberDevice) {
    localStorage.setItem("accessToken", token);
    localStorage.setItem("role", role || "");
    localStorage.setItem("username", username || "");
    localStorage.setItem("rememberDevice", "true");
    sessionStorage.removeItem("accessToken");
    sessionStorage.removeItem("role");
    sessionStorage.removeItem("username");
  } else {
    sessionStorage.setItem("accessToken", token);
    sessionStorage.setItem("role", role || "");
    sessionStorage.setItem("username", username || "");
    localStorage.removeItem("accessToken");
    localStorage.removeItem("role");
    localStorage.removeItem("username");
    localStorage.removeItem("rememberDevice");
  }
}

export function clearStoredSession() {
  sessionStorage.removeItem("accessToken");
  sessionStorage.removeItem("role");
  sessionStorage.removeItem("username");
  localStorage.removeItem("token");
  localStorage.removeItem("accessToken");
  localStorage.removeItem("role");
  localStorage.removeItem("username");
  localStorage.removeItem("rememberDevice");
  document.cookie = "accessToken=; Path=/; Max-Age=0; SameSite=Lax";
}

export const useAuthStore = defineStore("auth", {
  state: () => {
    const token = getStoredToken();
    const payload = parseJwtPayload(token);

    const savedRole =
      sessionStorage.getItem("role") ||
      localStorage.getItem("role") ||
      payload?.role ||
      (Array.isArray(payload?.roles) && payload.roles.length > 0 ? payload.roles[0] : "");

    const savedUsername =
      sessionStorage.getItem("username") ||
      localStorage.getItem("username") ||
      payload?.sub ||
      "";

    if (token) {
      axios.defaults.headers.common["Authorization"] = `Bearer ${token}`;
    }

    return {
      accessToken: token || "",
      role: savedRole || "",
      username: savedUsername || "",
      status: "",
      lastActivityTime: Date.now(),
    };
  },

  getters: {
    isAuthenticated: (state) => !!(state.accessToken || getStoredToken()),
    isSuperAdmin: (state) => state.role === "ROLE_SUPERADMIN",
  },

  actions: {
    async login(credentials, rememberDevice = false) {
      try {
        const response = await baseURL.post("/api/auth/login", credentials, {
          withCredentials: true,
        });

        const { accessToken, roles, username } = response.data;
        const finalToken = accessToken || getCookie("accessToken") || "";
        const role = roles && roles.length > 0 ? roles[0] : "";
        const user = username || "";

        // Secure token storage: sessionStorage by default, localStorage only if rememberDevice checked
        setStoredSession(finalToken, role, user, rememberDevice);

        this.accessToken = finalToken;
        this.role = role;
        this.username = user;
        this.lastActivityTime = Date.now();

        if (this.accessToken) {
          axios.defaults.headers.common["Authorization"] = `Bearer ${this.accessToken}`;
        }
        this.status = "success";
        return response.data;
      } catch (error) {
        this.status = "error";
        throw error;
      }
    },

    async logout() {
      try {
        await baseURL.post("/api/auth/logout", {}, { withCredentials: true });
      } catch {
        // Ignore network errors during logout
      }

      clearStoredSession();
      this.accessToken = "";
      this.role = "";
      this.username = "";
      delete axios.defaults.headers.common["Authorization"];
      this.status = "";
      this.lastActivityTime = 0;
    },

    touchActivity() {
      this.lastActivityTime = Date.now();
    },
  },
});
