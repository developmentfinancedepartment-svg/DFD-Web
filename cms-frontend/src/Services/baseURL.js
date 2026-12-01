import axios from "axios";

axios.defaults.withCredentials = true;
delete axios.defaults.headers.common["Authorization"];

const baseURL = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  withCredentials: true,
});

export default baseURL;
