import { NavLink, useNavigate } from "react-router-dom";
import {
  Award,
  BarChart3,
  Briefcase,
  Building2,
  CalendarCheck,
  FileText,
  LayoutDashboard,
  LogOut,
  QrCode,
  Sparkles,
  User,
  Users,
  X,
} from "lucide-react";
import useAuthStore from "../store/authStore";
import { logout as logoutApi } from "../services/authService";

interface SidebarProps {
  isOpen: boolean;
  onClose: () => void;
}

function Sidebar({ isOpen, onClose }: SidebarProps) {
  const navigate = useNavigate();
  const { user, logout } = useAuthStore();
  const role = user?.role || "STUDENT";

  const handleLogout = async () => {
    try {
      if (user?.userId) {
        await logoutApi(user.userId);
      }
    } catch (error) {
      console.error("Backend logout failed:", error);
    } finally {
      logout();
      navigate("/login", { replace: true });
    }
  };

  const navItems = [
    { to: "/dashboard", label: "Dashboard", icon: LayoutDashboard, roles: ["STUDENT", "RECRUITER", "TPO_ADMIN"] },
    { to: "/jobs", label: "Jobs Feed", icon: Briefcase, roles: ["STUDENT", "RECRUITER", "TPO_ADMIN"] },
    { to: "/companies", label: "Companies", icon: Building2, roles: ["RECRUITER", "TPO_ADMIN"] },
    { to: "/applications", label: "My Applications", icon: FileText, roles: ["STUDENT"] },
    { to: "/ai-suite", label: "AI Career Suite", icon: Sparkles, roles: ["STUDENT"] },
    { to: "/drives", label: "Placement Drives", icon: QrCode, roles: ["STUDENT", "TPO_ADMIN"] },
    { to: "/interviews", label: "Interviews", icon: CalendarCheck, roles: ["STUDENT", "RECRUITER"] },
    { to: "/offers", label: "Offers", icon: Award, roles: ["STUDENT", "RECRUITER"] },
    { to: "/analytics", label: "Analytics", icon: BarChart3, roles: ["TPO_ADMIN", "ADMIN"] },
    { to: "/admin/users", label: "Manage Users", icon: Users, roles: ["TPO_ADMIN", "ADMIN"] },
    { to: "/profile", label: "My Profile", icon: User, roles: ["STUDENT"] },
  ].filter((item) => item.roles.includes(role));

  return (
    <>
      {isOpen && <div className="sidebar-overlay" onClick={onClose} />}

      <aside className={`sidebar ${isOpen ? "sidebar-open" : ""}`}>
        <div className="sidebar-logo">
          <div className="sidebar-brand">
            <Sparkles size={18} color="#7c3aed" />
            <span>CAMPUSHIRE</span>
          </div>
          <button className="sidebar-close" onClick={onClose} aria-label="Close menu">
            <X size={20} />
          </button>
        </div>

        <nav className="sidebar-nav">
          {navItems.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                onClick={onClose}
                className={({ isActive }) =>
                  isActive ? "sidebar-link active" : "sidebar-link"
                }
              >
                <Icon size={17} />
                <span>{item.label}</span>
              </NavLink>
            );
          })}
        </nav>

        <button className="sidebar-logout-btn" onClick={handleLogout}>
          <LogOut size={17} />
          <span>Logout</span>
        </button>
      </aside>
    </>
  );
}

export default Sidebar;