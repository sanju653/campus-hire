import { useEffect, useState } from "react";
import { motion } from "framer-motion";
import { Calendar, Clock, FileText, History, X } from "lucide-react";
import toast from "react-hot-toast";
import useAuthStore from "../store/authStore";
import { getStudentByUserId } from "../services/studentService";
import {
  getApplicationHistory,
  getStudentApplications,
  withdrawApplication,
  type JobApplication,
  type StatusHistory,
} from "../services/applicationService";

const STATUS_COLORS: Record<string, { bg: string; color: string }> = {
  APPLIED: { bg: "rgba(59, 130, 246, 0.12)", color: "#2563eb" },
  SHORTLISTED: { bg: "rgba(139, 92, 246, 0.14)", color: "#6d28d9" },
  INTERVIEW_SCHEDULED: { bg: "rgba(245, 158, 11, 0.14)", color: "#d97706" },
  OFFER_RECEIVED: { bg: "rgba(16, 185, 129, 0.14)", color: "#059669" },
  OFFER_ACCEPTED: { bg: "rgba(16, 185, 129, 0.22)", color: "#047857" },
  REJECTED: { bg: "rgba(239, 68, 68, 0.12)", color: "#dc2626" },
  WITHDRAWN: { bg: "rgba(100, 116, 139, 0.16)", color: "#475569" },
};

function Applications() {
  const user = useAuthStore((state) => state.user);

  const [applications, setApplications] = useState<JobApplication[]>([]);
  const [studentId, setStudentId] = useState<number | null>(null);
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [loading, setLoading] = useState(true);

  const [selectedApp, setSelectedApp] = useState<JobApplication | null>(null);
  const [history, setHistory] = useState<StatusHistory[]>([]);
  const [loadingHistory, setLoadingHistory] = useState(false);

  useEffect(() => {
    const loadApplications = async () => {
      if (!user) return;
      setLoading(true);
      try {
        const student = await getStudentByUserId(user.userId);
        setStudentId(student.id);
        const apps = await getStudentApplications(student.id);
        setApplications(apps);
      } catch (err: any) {
        if (err.response?.status !== 404) {
          toast.error("Failed to load applications");
        }
      } finally {
        setLoading(false);
      }
    };

    loadApplications();
  }, [user]);

  const handleViewHistory = async (app: JobApplication) => {
    setSelectedApp(app);
    setLoadingHistory(true);
    try {
      const data = await getApplicationHistory(app.id);
      setHistory(data);
    } catch {
      toast.error("Could not load status history");
    } finally {
      setLoadingHistory(false);
    }
  };

  const handleWithdraw = async (applicationId: number) => {
    if (!studentId) return;
    try {
      await withdrawApplication(applicationId, studentId);
      toast.success("Application withdrawn");
      const apps = await getStudentApplications(studentId);
      setApplications(apps);
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Could not withdraw application");
    }
  };

  const filteredApps = applications.filter(
    (app) => statusFilter === "ALL" || app.status === statusFilter
  );

  return (
    <motion.div
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.35 }}
    >
      <div className="jobs-header">
        <div>
          <h1>My Applications</h1>
          <p>Track every job application and its real-time status timeline.</p>
        </div>
      </div>

      <div className="jobs-toolbar">
        <div className="filter-pills">
          {[
            "ALL",
            "APPLIED",
            "SHORTLISTED",
            "INTERVIEW_SCHEDULED",
            "OFFER_RECEIVED",
            "OFFER_ACCEPTED",
            "REJECTED",
            "WITHDRAWN",
          ].map((status) => (
            <button
              key={status}
              className={`filter-pill ${statusFilter === status ? "active" : ""}`}
              onClick={() => setStatusFilter(status)}
            >
              {status.replaceAll("_", " ")}
            </button>
          ))}
        </div>
      </div>

      <div className="glass-panel">
        {loading ? (
          <p className="text-muted mb-0">Loading your applications...</p>
        ) : filteredApps.length === 0 ? (
          <div className="text-center py-4">
            <FileText size={32} color="#94a3b8" className="mb-2" />
            <p className="text-muted mb-0">No applications found.</p>
          </div>
        ) : (
          filteredApps.map((app) => {
            const badge = STATUS_COLORS[app.status] || {
              bg: "rgba(100, 116, 139, 0.12)",
              color: "#475569",
            };

            return (
              <div key={app.id} className="job-mini-card flex-wrap">
                <div>
                  <div className="job-mini-title">{app.jobTitle}</div>
                  <div className="job-mini-meta d-flex align-items-center gap-3">
                    <span>{app.companyName}</span>
                    <span className="d-inline-flex align-items-center gap-1">
                      <Calendar size={13} />
                      Applied {new Date(app.appliedAt).toLocaleDateString()}
                    </span>
                  </div>
                </div>

                <div className="d-flex align-items-center gap-2">
                  <span
                    className="ctc-pill"
                    style={{ background: badge.bg, color: badge.color }}
                  >
                    {app.status.replaceAll("_", " ")}
                  </span>

                  <button
                    className="btn-eligibility py-1 px-3"
                    style={{ flex: "unset" }}
                    onClick={() => handleViewHistory(app)}
                  >
                    <History size={14} className="me-1" />
                    Timeline
                  </button>

                  {(app.status === "APPLIED" || app.status === "SHORTLISTED") && (
                    <button
                      className="btn btn-sm btn-outline-danger rounded-pill px-3"
                      onClick={() => handleWithdraw(app.id)}
                    >
                      Withdraw
                    </button>
                  )}
                </div>
              </div>
            );
          })
        )}
      </div>

      {selectedApp && (
        <div
          className="modal-backdrop-glass"
          onClick={() => setSelectedApp(null)}
        >
          <motion.div
            className="eligibility-modal"
            initial={{ opacity: 0, scale: 0.95 }}
            animate={{ opacity: 1, scale: 1 }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="d-flex justify-content-between align-items-start mb-3">
              <div>
                <h4 className="fw-bold mb-0">{selectedApp.jobTitle}</h4>
                <small className="text-muted">{selectedApp.companyName}</small>
              </div>
              <button
                className="btn btn-sm btn-light rounded-circle"
                onClick={() => setSelectedApp(null)}
              >
                <X size={18} />
              </button>
            </div>

            {loadingHistory ? (
              <p className="text-muted">Loading timeline...</p>
            ) : history.length === 0 ? (
              <p className="text-muted">No status updates recorded yet.</p>
            ) : (
              <div className="d-flex flex-column gap-3 mt-3">
                {history.map((item) => (
                  <div
                    key={item.id}
                    className="p-3 rounded-4 border bg-white bg-opacity-75"
                  >
                    <div className="d-flex justify-content-between align-items-center mb-1">
                      <span className="fw-semibold text-primary small">
                        {item.previousStatus
                          ? `${item.previousStatus} → ${item.newStatus}`
                          : item.newStatus}
                      </span>
                      <small className="text-muted d-inline-flex align-items-center gap-1">
                        <Clock size={12} />
                        {new Date(item.changedAt).toLocaleString()}
                      </small>
                    </div>
                    <div className="small text-secondary">{item.comment}</div>
                  </div>
                ))}
              </div>
            )}
          </motion.div>
        </div>
      )}
    </motion.div>
  );
}

export default Applications;
