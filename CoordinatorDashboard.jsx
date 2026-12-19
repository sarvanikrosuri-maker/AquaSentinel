import DashboardLayout from "../components/DashboardLayout";
import useDashboard from "../components/useDashboard";

export default function CoordinatorDashboard() {
  const {
    user,
    activePage,
    setActivePage,
    handleLogout,
  } = useDashboard("COORDINATOR");

  return (
    <DashboardLayout
      role="COORDINATOR"
      user={user}
      activePage={activePage}
      setActivePage={setActivePage}
      onLogout={handleLogout}
    >
      <div className="welcome-section">
        <h1>Welcome, {user.name || "Coordinator"}!</h1>
        <p>Monitor complaints, coordinate technicians and manage services.</p>
      </div>

      <div className="dashboard-cards">
        <div className="stat-card">
          <h3>Total Complaints</h3>
          <p>Complaint statistics will appear here.</p>
        </div>

        <div className="stat-card">
          <h3>Pending Review</h3>
          <p>Complaints awaiting approval.</p>
        </div>

        <div className="stat-card">
          <h3>Active Work Orders</h3>
          <p>Ongoing technician assignments.</p>
        </div>
      </div>

      <div className="content-card">
        <h2>{activePage}</h2>
        <p>
          {activePage === "Overview"
            ? "Your service management overview will appear here."
            : `${activePage} functionality will be implemented here.`}
        </p>
      </div>
    </DashboardLayout>
  );
}