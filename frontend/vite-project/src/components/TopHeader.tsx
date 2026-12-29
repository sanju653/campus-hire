import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { Bell, CheckCheck, ChevronDown, LogOut, Menu, Moon, Sun, User } from "lucide-react";
import useAuthStore from "../store/authStore";
import useNotificationStore from "../store/notificationStore";
import { useTheme } from "../context/ThemeContext";
import { logout as logoutApi } from "../services/authService";

interface TopHeaderProps {
  onOpenMenu: () => void;
}

function TopHeader({ onOpenMenu }: TopHeaderProps) {
  const [showDropdown, setShowDropdown] = useState(false);
  const [showNotifications, setShowNotifications] = useState(false);
  const navigate = useNavigate();
  const { user, logout } = useAuthStore();
  const { theme, toggleTheme } = useTheme();
  const {
    notifications,
    unreadCount,
    fetchNotifications,
    markAsRead,
    markAllAsRead,
  } = useNotificationStore();

  useEffect(() => {
    if (!user) return;
    fetchNotifications();
    const timer = setInterval(fetchNotifications, 30000);
    return () => clearInterval(timer);
  }, [user, fetchNotifications]);

  const fullName = user ? `${user.firstName} ${user.lastName}` : "User";
  const initials = user
    ? `${user.firstName?.[0] || ""}${user.lastName?.[0] || ""}`.toUpperCase()
    : "U";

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

  return (
    <header className="top-header">
      <div className="header-left">
        <button
          className="mobile-menu-button"
          onClick={onOpenMenu}
          aria-label="Open menu"
        >
          <Menu size={20} />
        </button>
        <span className="role-badge">{user?.role || "STUDENT"}</span>
      </div>

      <div className="d-flex align-items-center gap-3">
        {/* Light / Dark Theme Toggle */}
        <button
          className="notification-bell-btn"
          onClick={toggleTheme}
          aria-label="Toggle Light/Dark Theme"
          title={theme === "light" ? "Switch to Dark Mode" : "Switch to Light Mode"}
        >
          {theme === "light" ? <Moon size={17} /> : <Sun size={17} color="#facc15" />}
        </button>

        {/* Notification Bell */}
        <div className="notification-wrapper">
          <button
            className="notification-bell-btn"
            onClick={() => {
              setShowNotifications(!showNotifications);
              setShowDropdown(false);
            }}
            aria-label="Notifications"
          >
            <Bell size={18} />
            {unreadCount > 0 && (
              <span className="notification-badge">{unreadCount}</span>
            )}
          </button>

          {showNotifications && (
            <div className="notification-dropdown">
              <div className="notification-dropdown-header">
                <strong>Notifications</strong>
                {unreadCount > 0 && (
                  <button
                    className="mark-all-btn"
                    onClick={markAllAsRead}
                  >
                    <CheckCheck size={14} /> Mark all read
                  </button>
                )}
              </div>

              <div className="notification-list">
                {notifications.length === 0 ? (
                  <div className="p-3 text-center text-muted small">
                    No notifications yet.
                  </div>
                ) : (
                  notifications.slice(0, 8).map((n) => (
                    <div
                      key={n.id}
                      className={`notification-item ${!n.read ? "unread" : ""}`}
                      onClick={() => !n.read && markAsRead(n.id)}
                    >
                      <div className="notification-title">{n.title}</div>
                      <div className="notification-msg">{n.message}</div>
                      <div className="notification-time">
                        {new Date(n.createdAt).toLocaleString()}
                      </div>
                    </div>
                  ))
                )}
              </div>
            </div>
          )}
        </div>

        {/* Profile Dropdown */}
        <div className="profile-wrapper">
          <button
            className="profile-button"
            onClick={() => {
              setShowDropdown(!showDropdown);
              setShowNotifications(false);
            }}
          >
            <span className="profile-avatar">{initials}</span>
            <span>{fullName}</span>
            <ChevronDown size={15} />
          </button>

          {showDropdown && (
            <div className="profile-dropdown">
              <div className="profile-dropdown-info">
                <strong>{fullName}</strong>
                <small>{user?.email}</small>
              </div>

              <button
                onClick={() => {
                  setShowDropdown(false);
                  navigate("/profile");
                }}
              >
                <User size={15} />
                <span>My Profile</span>
              </button>

              <button onClick={handleLogout} className="text-danger">
                <LogOut size={15} />
                <span>Logout</span>
              </button>
            </div>
          )}
        </div>
      </div>
    </header>
  );
}

export default TopHeader;
