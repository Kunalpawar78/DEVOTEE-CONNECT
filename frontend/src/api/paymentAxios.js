import axios from "axios";

// Separate axios instance for the standalone Payment microservice (port 8081).
// Same JWT-attach pattern as axiosInstance.js, but points at a different
// service entirely — the main backend and the payment service are two
// independently running Spring Boot apps.
const paymentAxios = axios.create({
  baseURL: "http://localhost:8081/api",
});

paymentAxios.interceptors.request.use((config) => {
  const token = sessionStorage.getItem("mahakal_token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

paymentAxios.interceptors.response.use(
  (response) => response,
  (error) => {
    if (
      error.response &&
      (error.response.status === 401 || error.response.status === 403)
    ) {
      // Don't force a logout here the way the main axiosInstance does —
      // a payment-service auth hiccup shouldn't kill the user's whole session
      // in the main app. Just let the calling component show the error.
    }
    return Promise.reject(error);
  },
);

export default paymentAxios;
