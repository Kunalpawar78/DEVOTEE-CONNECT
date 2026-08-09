import axios from "axios";

// The Spring Boot backend runs on port 8080 by default (see application.properties).
const axiosInstance = axios.create({
  baseURL: "http://localhost:8080/api",
});

// IMPORTANT: sessionStorage (not localStorage) is used on purpose here.
// localStorage is shared across every tab of the same site, so a login in
// one tab would silently "leak" into a brand new tab. sessionStorage is
// scoped to a single tab/window - opening a new tab always starts logged out,
// which is the behaviour we want (each tab requires its own login).
axiosInstance.interceptors.request.use((config) => {
  const token = sessionStorage.getItem("mahakal_token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

axiosInstance.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      sessionStorage.removeItem("mahakal_token");
      sessionStorage.removeItem("mahakal_user");
      window.location.href = "/login";
    }
    return Promise.reject(error);
  }
);

export default axiosInstance;
