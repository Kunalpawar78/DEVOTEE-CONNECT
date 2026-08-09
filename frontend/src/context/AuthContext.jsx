import { createContext, useContext, useState } from "react";
import axiosInstance from "../api/axiosInstance";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = sessionStorage.getItem("mahakal_user");
    return stored ? JSON.parse(stored) : null;
  });

  // sessionStorage is deliberately per-tab (not shared like localStorage), so
  // every new tab starts logged out and must log in on its own. No cross-tab
  // sync is needed - each tab's session is meant to be independent.

  const login = async (email, password) => {
    const res = await axiosInstance.post("/users/login", { email, password });
    const { token, user: loggedInUser } = res.data.data;
    sessionStorage.setItem("mahakal_token", token);
    sessionStorage.setItem("mahakal_user", JSON.stringify(loggedInUser));
    setUser(loggedInUser);
    return loggedInUser;
  };

  const register = async (payload) => {
    const res = await axiosInstance.post("/users/register", payload);
    return res.data.data;
  };

  const logout = () => {
    sessionStorage.removeItem("mahakal_token");
    sessionStorage.removeItem("mahakal_user");
    setUser(null);
  };

  const refreshProfile = async () => {
    const res = await axiosInstance.get("/users/me");
    sessionStorage.setItem("mahakal_user", JSON.stringify(res.data.data));
    setUser(res.data.data);
  };

  return (
    <AuthContext.Provider
      value={{ user, login, register, logout, refreshProfile }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
