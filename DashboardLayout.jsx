import { Bell, UserCircle } from "lucide-react";
import Sidebar from "./Sidebar";

export default function DashboardLayout({
  role,
  user,
  activePage,
  setActivePage,
  onLogout,
  children,
}) {
  const displayName =
    user?.name ||
    user?.fullName ||
    user?.email ||
    role;

  return (
    <div className="dashboard-layout">

      <Sidebar
        role={role}
        activePage={activePage}
        setActivePage={setActivePage}
        onLogout={onLogout}
      />

      <main className="dashboard-main">

        <header className="dashboard-header">

          <div>
            <h2>{activePage}</h2>
            <p>Welcome back to AquaSentinel</p>
          </div>

          <div className="header-profile">

            <button
              className="header-icon"
              onClick={() => setActivePage("Notifications")}
              title="Notifications"
            >
              <Bell size={21} />
            </button>

            <div className="profile-info">
              <UserCircle size={35} />

              <div>
                <strong>{displayName}</strong>
                <span>{role}</span>
              </div>
            </div>

          </div>

        </header>

        <section className="dashboard-content">
          {children}
        </section>

      </main>

    </div>
  );
}