import axios from "axios";

// One Axios instance used by every page. Base URL = our Spring Boot backend.
const api = axios.create({ baseURL: "http://localhost:8080/api" });

// Before every request, attach the JWT token (if the user is logged in)
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// If the backend says 401 (token missing/expired), log the user out
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401 && localStorage.getItem("token")) {
      localStorage.clear();
      window.location.href = "/login";
    }
    return Promise.reject(error);
  }
);

// Turns a backend error into a simple text message
export function getErrorMessage(error) {
  const data = error.response?.data;
  if (data?.errors) return Object.values(data.errors).join(". ");
  if (data?.message) return data.message;
  return "Cannot reach the server. Is the backend running?";
}

export default api;
