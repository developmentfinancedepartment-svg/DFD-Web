import axios from "axios";
import router from "./router";
import { getStoredToken, clearStoredSession } from "./Stores/authStore";

axios.defaults.withCredentials = true;

const instance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  withCredentials: true,
});

instance.interceptors.request.use(
  (config) => {
    const accessToken = getStoredToken();
    if (accessToken) {
      config.headers.Authorization = `Bearer ${accessToken}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

instance.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      clearStoredSession();
      delete axios.defaults.headers.common["Authorization"];
      router.push({ name: "login" });
    }
    return Promise.reject(error);
  }
);

export default instance;
