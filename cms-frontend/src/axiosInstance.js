import axios from "axios";
import router from "./router";
import baseURL from "./Services/baseURL";
import { useAuthStore, purgeLegacyAuthStorage } from "./Stores/authStore";

axios.defaults.withCredentials = true;
delete axios.defaults.headers.common["Authorization"];

const instance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  withCredentials: true,
});

const AUTH_NO_REFRESH_PATHS = [
  "/api/auth/login",
  "/api/v1/auth/login",
  "/api/auth/refresh",
  "/api/v1/auth/refresh",
  "/api/auth/refreshtoken",
  "/api/v1/auth/refreshtoken",
  "/api/auth/logout",
  "/api/v1/auth/logout",
  "/api/auth/forgot-password",
  "/api/v1/auth/forgot-password",
  "/api/auth/reset-password",
  "/api/v1/auth/reset-password",
];

let isRefreshing = false;
let failedQueue = [];

function processQueue(error) {
  failedQueue.forEach(({ resolve, reject }) => {
    if (error) {
      reject(error);
    } else {
      resolve();
    }
  });
  failedQueue = [];
}

function shouldSkipRefresh(url = "") {
  return AUTH_NO_REFRESH_PATHS.some((path) => url.includes(path));
}

instance.interceptors.response.use(
  (response) => response,
  async (error) => {
    const status = error.response?.status;
    const originalRequest = error.config;

    if (
      status !== 401 ||
      !originalRequest ||
      originalRequest._retry ||
      shouldSkipRefresh(originalRequest.url)
    ) {
      return Promise.reject(error);
    }

    originalRequest._retry = true;

    if (isRefreshing) {
      return new Promise((resolve, reject) => {
        failedQueue.push({ resolve, reject });
      }).then(() => instance(originalRequest));
    }

    isRefreshing = true;

    try {
      const refreshResponse = await baseURL.post(
        "/api/auth/refresh",
        {},
        { withCredentials: true }
      );

      try {
        const authStore = useAuthStore();
        if (refreshResponse.data && refreshResponse.data.username) {
          authStore.setUserProfile(refreshResponse.data);
        }
      } catch {
        // Store may not be active in isolated calls
      }

      processQueue(null);
      return instance(originalRequest);
    } catch (refreshError) {
      processQueue(refreshError);

      try {
        const authStore = useAuthStore();
        authStore.clearLocalState();
      } catch {
        purgeLegacyAuthStorage();
      }

      if (!originalRequest._skipAuthRedirect && router.currentRoute.value.path !== "/login") {
        router.push({ path: "/login", query: { reason: "expired" } });
      }

      return Promise.reject(refreshError);
    } finally {
      isRefreshing = false;
    }
  }
);

export default instance;
