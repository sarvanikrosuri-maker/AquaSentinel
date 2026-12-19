import {
  BrowserRouter,
  Routes,
  Route,
  Navigate,
} from "react-router-dom";

import Login from "./pages/Login";
import Register from "./pages/Register";

import ReporterDashboard from "./pages/ReporterDashboard";
import CoordinatorDashboard from "./pages/CoordinatorDashboard";
import TechnicianDashboard from "./pages/TechnicianDashboard";

function ProtectedRoute({ role, children }) {
  const token = localStorage.getItem(
    `${role.toLowerCase()}Token`
  );

  if (!token) {
    return <Navigate to="/" replace />;
  }

  return children;
}

function App() {
  return (
    <BrowserRouter>
      <Routes>

        <Route path="/" element={<Login />} />

        <Route path="/register" element={<Register />} />

        <Route
          path="/reporter"
          element={
            <ProtectedRoute role="REPORTER">
              <ReporterDashboard />
            </ProtectedRoute>
          }
        />

        <Route
          path="/coordinator"
          element={
            <ProtectedRoute role="COORDINATOR">
              <CoordinatorDashboard />
            </ProtectedRoute>
          }
        />

        <Route
          path="/technician"
          element={
            <ProtectedRoute role="TECHNICIAN">
              <TechnicianDashboard />
            </ProtectedRoute>
          }
        />

        <Route path="*" element={<Navigate to="/" replace />} />

      </Routes>
    </BrowserRouter>
  );
}

export default App;