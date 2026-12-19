
import DashboardLayout from "../components/DashboardLayout";
import useDashboard from "../components/useDashboard";
import SubmitComplaint from "./SubmitComplaint";
import MyComplaints from "./MyComplaints";
import Notifications from "./Notifications";
import Feedback from "./Feedback";

export default function ReporterDashboard() {
  const { user, activePage, setActivePage, handleLogout } =
    useDashboard("REPORTER");

  const renderContent = () => {
    if (activePage === "Submit Complaint") {
      return <SubmitComplaint reporterId={user.userId} />;
    }

    if (activePage === "My Complaints") {
      return <MyComplaints reporterId={user.userId} />;
    }

    if (activePage === "Notifications") {
      return <Notifications reporterId={user.userId} />;
    }

    if (activePage === "Feedback") {
      return <Feedback reporterId={user.userId} />;
    }

    return (
      <>
        <div className="dashboard-cards">
          <div className="stat-card">
            <h3>My Complaints</h3>
            <p>0</p>
          </div>

          <div className="stat-card">
            <h3>Pending Complaints</h3>
            <p>0</p>
          </div>

          <div className="stat-card">
            <h3>Resolved Complaints</h3>
            <p>0</p>
          </div>
        </div>

        <div className="content-card">
          <h2>{activePage}</h2>
          <p>
            Your {activePage.toLowerCase()} section will appear here.
          </p>
        </div>
      </>
    );
  };

  return (
    <DashboardLayout
      role="REPORTER"
      user={user}
      activePage={activePage}
      setActivePage={setActivePage}
      onLogout={handleLogout}
    >
      <section className="welcome-section">
        <h1>Welcome, {user.name || "Reporter"}!</h1>
        <p>Track your complaints and stay updated on water services.</p>
      </section>

      {renderContent()}
    </DashboardLayout>
  );
}
