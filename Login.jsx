import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { loginUser } from "../services/authService";
import {
  Droplets,
  UserRound,
  ClipboardList,
  Wrench,
  Eye,
  EyeOff,
} from "lucide-react";

export default function Login() {
  const navigate = useNavigate();

  const [role, setRole] = useState("REPORTER");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const roles = [
    {
      value: "REPORTER",
      label: "Reporter",
      icon: UserRound,
    },
    {
      value: "COORDINATOR",
      label: "Coordinator",
      icon: ClipboardList,
    },
    {
      value: "TECHNICIAN",
      label: "Technician",
      icon: Wrench,
    },
  ];

  const handleLogin = async (e) => {
    e.preventDefault();
    setError("");

    if (!email.trim() || !password) {
      setError("Please enter your email and password.");
      return;
    }

    try {
      setLoading(true);

      await loginUser(role, email.trim(), password);

      if (role === "REPORTER") {
        navigate("/reporter");
      } else if (role === "COORDINATOR") {
        navigate("/coordinator");
      } else {
        navigate("/technician");
      }
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data ||
        err.message ||
        "Login failed. Please check your credentials."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">

      <div className="auth-brand">
        <div className="brand-icon">
          <Droplets size={30} />
        </div>

        <h1>AquaSentinel</h1>

        <p>
          Smart Water Complaint Management System
        </p>
      </div>

      <div className="auth-card">

        <h2>Welcome Back!</h2>

        <p className="auth-subtitle">
          Sign in to continue to your dashboard.
        </p>

        <div className="role-selection">
          {roles.map((item) => {
            const Icon = item.icon;

            return (
              <button
                type="button"
                key={item.value}
                className={
                  role === item.value
                    ? "role-option active"
                    : "role-option"
                }
                onClick={() => {
                  setRole(item.value);
                  setError("");
                }}
              >
                <Icon size={20} />
                <span>{item.label}</span>
              </button>
            );
          })}
        </div>

        <form onSubmit={handleLogin}>

          <label>Email Address</label>

          <input
            type="email"
            placeholder="Enter your email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />

          <label>Password</label>

          <div className="password-field">
            <input
              type={showPassword ? "text" : "password"}
              placeholder="Enter your password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />

            <button
              type="button"
              className="password-toggle"
              onClick={() => setShowPassword(!showPassword)}
            >
              {showPassword ? (
                <EyeOff size={19} />
              ) : (
                <Eye size={19} />
              )}
            </button>
          </div>

          {error && (
            <div className="error-message">
              {typeof error === "string"
                ? error
                : "Login failed. Please try again."}
            </div>
          )}

          <button
            type="submit"
            className="primary-button"
            disabled={loading}
          >
            {loading ? "Signing in..." : "Sign In"}
          </button>

        </form>

        {role === "REPORTER" && (
          <p className="auth-footer">
            Don't have an account?{" "}
            <Link to="/register">Create Account</Link>
          </p>
        )}

      </div>

      <p className="auth-bottom">
        © 2026 AquaSentinel. All rights reserved.
      </p>

    </div>
  );
}