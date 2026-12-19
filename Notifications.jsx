import { useEffect, useState } from "react";
import {
  Bell,
  CheckCheck,
  Clock,
  Droplets,
  AlertCircle,
  RefreshCw
} from "lucide-react";

import {
  getReporterNotifications,
  markNotificationRead
} from "../services/reporterService";

export default function Notifications({ reporterId }) {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [updatingId, setUpdatingId] = useState(null);

  // Load notifications when the page opens
  useEffect(() => {
    let cancelled = false;

    const loadNotifications = async () => {
      if (!reporterId) {
        setError("Reporter information is unavailable.");
        setLoading(false);
        return;
      }

      try {
        setLoading(true);
        setError("");

        const response = await getReporterNotifications(reporterId);

        const list = Array.isArray(response)
          ? response
          : response?.data || response?.notifications || [];

        if (!cancelled) {
          setNotifications(Array.isArray(list) ? list : []);
        }
      } catch (err) {
        console.error("Notification loading error:", err);

        if (!cancelled) {
          setError("Unable to load notifications. Please try again.");
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    };

    loadNotifications();

    return () => {
      cancelled = true;
    };
  }, [reporterId]);

  // Refresh notifications
  const handleRefresh = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await getReporterNotifications(reporterId);

      const list = Array.isArray(response)
        ? response
        : response?.data || response?.notifications || [];

      setNotifications(Array.isArray(list) ? list : []);
    } catch (err) {
      console.error("Notification refresh error:", err);
      setError("Unable to refresh notifications.");
    } finally {
      setLoading(false);
    }
  };

  // Mark notification as read
  const handleMarkAsRead = async (notificationId) => {
    try {
      setUpdatingId(notificationId);

      await markNotificationRead(notificationId, reporterId);

      setNotifications((previous) =>
        previous.map((notification) =>
          notification.id === notificationId
            ? { ...notification, read: true }
            : notification
        )
      );
    } catch (err) {
      console.error("Mark as read error:", err);
      alert("Unable to update notification. Please try again.");
    } finally {
      setUpdatingId(null);
    }
  };

  const unreadCount = notifications.filter(
    (notification) => !notification.read
  ).length;

  const formatDate = (date) => {
    if (!date) return "Date unavailable";

    const parsedDate = new Date(date);

    if (Number.isNaN(parsedDate.getTime())) {
      return "Date unavailable";
    }

    return parsedDate.toLocaleString("en-IN", {
      day: "numeric",
      month: "short",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit"
    });
  };

  if (loading) {
    return (
      <div className="notifications-loading">
        Loading notifications...
      </div>
    );
  }

  if (error) {
    return (
      <div className="notifications-error">
        <p>{error}</p>
        <button onClick={handleRefresh}>
          Try Again
        </button>
      </div>
    );
  }

  return (
    <div className="notifications-page">

      <div className="notifications-heading">
        <div>
          <h1>Notifications</h1>
          <p>Stay updated on your reported water complaints.</p>
        </div>

        <div className="notifications-heading-icon">
          <Bell size={28} />
        </div>
      </div>

      <div className="notification-summary">

        <div className="notification-stat-card">
          <div className="notification-stat-icon">
            <Bell size={23} />
          </div>

          <div>
            <p>Total Notifications</p>
            <h2>{notifications.length}</h2>
          </div>
        </div>

        <div className="notification-stat-card">
          <div className="notification-stat-icon unread-icon">
            <AlertCircle size={23} />
          </div>

          <div>
            <p>Unread Notifications</p>
            <h2>{unreadCount}</h2>
          </div>
        </div>

        <div className="notification-stat-card">
          <div className="notification-stat-icon read-icon">
            <CheckCheck size={23} />
          </div>

          <div>
            <p>Read Notifications</p>
            <h2>{notifications.length - unreadCount}</h2>
          </div>
        </div>

      </div>

      <div className="notifications-list-heading">
        <div>
          <h2>Recent Notifications</h2>
          <p>You have {unreadCount} unread notifications.</p>
        </div>

        <button
          className="refresh-notifications"
          onClick={handleRefresh}
        >
          <RefreshCw size={16} />
          Refresh
        </button>
      </div>

      {notifications.length === 0 ? (

        <div className="no-notifications">
          <Bell size={42} />
          <h3>No notifications yet</h3>
          <p>
            Updates about your complaints will appear here.
          </p>
        </div>

      ) : (

        <div className="notifications-list">

          {notifications.map((notification) => (

            <div
              className={`notification-card ${
                notification.read ? "read" : "unread"
              }`}
              key={notification.id}
            >

              <div className="notification-icon">
                <Droplets size={22} />
              </div>

              <div className="notification-content">

                <div className="notification-title-row">
                  <h3>
                    {notification.type
                      ? notification.type.replaceAll("_", " ")
                      : "Complaint Update"}
                  </h3>

                  {!notification.read && (
                    <span className="unread-label">
                      NEW
                    </span>
                  )}
                </div>

                <p>{notification.message}</p>

                <div className="notification-meta">

                  <span>
                    <Clock size={14} />
                    {formatDate(notification.createdAt)}
                  </span>

                  {notification.issueId && (
                    <span>
                      Complaint #{notification.issueId}
                    </span>
                  )}

                </div>

              </div>

              <div className="notification-action">

                {notification.read ? (

                  <span className="read-label">
                    <CheckCheck size={16} />
                    Read
                  </span>

                ) : (

                  <button
                    onClick={() =>
                      handleMarkAsRead(notification.id)
                    }
                    disabled={updatingId === notification.id}
                  >
                    {updatingId === notification.id
                      ? "Updating..."
                      : "Mark as Read"}
                  </button>

                )}

              </div>

            </div>

          ))}

        </div>

      )}

    </div>
  );
}