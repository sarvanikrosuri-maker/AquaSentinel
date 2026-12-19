import DashboardLayout from "../components/DashboardLayout";
import useDashboard from "../components/useDashboard";

export default function TechnicianDashboard() {
  const {
    user,
    activePage,
    setActivePage,
    handleLogout,
  } = useDashboard("TECHNICIAN");

  return (
    <DashboardLayout
      role="TECHNICIAN"
      user={user}
      activePage={activePage}
      setActivePage={setActivePage}
      onLogout={handleLogout}
    >
      <div className="welcome-section">
        <h1>Welcome, {user.name || "Technician"}!</h1>
        <p>Manage your assigned water repair work orders.</p>
      </div>

      <div className="dashboard-cards">
        <div className="stat-card">
          <h3>My Assignments</h3>
          <p>View your assigned work orders.</p>
        </div>

        <div className="stat-card">
          <h3>In Progress</h3>
          <p>Track ongoing repair work.</p>
        </div>

        <div className="stat-card">
          <h3>Completed</h3>
          <p>View completed work orders.</p>
        </div>
      </div>

      <div className="content-card">
        <h2>{activePage}</h2>
        <p>
          {activePage === "Overview"
            ? "Your technician overview will appear here."
            : `${activePage} functionality will be implemented here.`}
        </p>
      </div>
    </DashboardLayout>
  );
}