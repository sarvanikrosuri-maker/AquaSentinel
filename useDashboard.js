import { useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  logoutUser,
  getLoggedInUser,
} from "../services/authService";

export default function useDashboard(role) {
  const navigate = useNavigate();

  const [activePage, setActivePage] = useState("Overview");

  const user = getLoggedInUser(role) || {};

  const handleLogout = () => {
    logoutUser(role);
    navigate("/", { replace: true });
  };

  return {
    user,
    activePage,
    setActivePage,
    handleLogout,
  };
}