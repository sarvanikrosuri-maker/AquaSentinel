import {
  LayoutDashboard,
  FileText,
  Bell,
  Users,
  Wrench,
  ClipboardList,
  MessageSquare,
  BarChart3,
  LogOut,
  Droplets,
} from "lucide-react";

export default function Sidebar({ role, activePage, setActivePage, onLogout }) {
  const menus = {
    REPORTER: [
      { name: "Overview", icon: LayoutDashboard },
      { name: "Submit Complaint", icon: FileText },
      { name: "My Complaints", icon: ClipboardList },
      { name: "Notifications", icon: Bell },
      { name: "Feedback", icon: MessageSquare },
    ],

    COORDINATOR: [
      { name: "Overview", icon: LayoutDashboard },
      { name: "Complaints", icon: FileText },
      { name: "Work Orders", icon: ClipboardList },
      { name: "Technicians", icon: Wrench },
      { name: "Reporters", icon: Users },
      { name: "Notifications", icon: Bell },
      { name: "Feedback", icon: MessageSquare },
      { name: "Reports", icon: BarChart3 },
    ],

    TECHNICIAN: [
      { name: "Overview", icon: LayoutDashboard },
      { name: "My Assignments", icon: ClipboardList },
      { name: "Feedback", icon: MessageSquare },
    ],
  };

  return (
    <aside className="sidebar">

      <div className="sidebar-brand">
        <Droplets size={28} />
        <span>AquaSentinel</span>
      </div>

      <p className="sidebar-label">MAIN MENU</p>

      <nav>
        {menus[role].map((item) => {
          const Icon = item.icon;

          return (
            <button
              key={item.name}
              className={
                activePage === item.name
                  ? "sidebar-link active"
                  : "sidebar-link"
              }
              onClick={() => setActivePage(item.name)}
            >
              <Icon size={19} />
              <span>{item.name}</span>
            </button>
          );
        })}
      </nav>

      <button className="sidebar-logout" onClick={onLogout}>
        <LogOut size={19} />
        Logout
      </button>

    </aside>
  );
}