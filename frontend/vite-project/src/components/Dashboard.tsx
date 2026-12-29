import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { motion } from "framer-motion";
import {
  AlertCircle,
  ArrowRight,
  Award,
  BarChart3,
  Briefcase,
  Building2,
  CalendarCheck,
  CheckCircle2,
  FileText,
  GraduationCap,
  QrCode,
  Sparkles,
  Users,
} from "lucide-react";
import useAuthStore from "../store/authStore";
import { getStudentByUserId, type StudentProfile } from "../services/studentService";
import { getAllJobs, getPublishedJobs, type Job } from "../services/jobService";
import { getStudentApplications, type JobApplication } from "../services/applicationService";
import { getPlacementOverview, type PlacementAnalytics } from "../services/analyticsService";
import "../styles/dashboard.css";

function Dashboard() {
  const navigate = useNavigate();
  const user = useAuthStore((state) => state.user);
  const role = user?.role || "STUDENT";

  const [student, setStudent] = useState<StudentProfile | null>(null);
  const [missingProfile, setMissingProfile] = useState(false);
  const [jobs, setJobs] = useState<Job[]>([]);
  const [applications, setApplications] = useState<JobApplication[]>([]);
  const [analytics, setAnalytics] = useState<PlacementAnalytics | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadDashboard = async () => {
      if (!user) return;
      setLoading(true);

      try {
        if (role === "STUDENT") {
          const jobsData = await getPublishedJobs();
          setJobs(jobsData);

          try {
            const studentData = await getStudentByUserId(user.userId);
            setStudent(studentData);
            setMissingProfile(false);

            const appsData = await getStudentApplications(studentData.id);
            setApplications(appsData);
          } catch (err: any) {
            if (err.response?.status === 404) {
              setMissingProfile(true);
            }
          }
        } else if (role === "TPO_ADMIN") {
          const [allJobs, overview] = await Promise.all([
            getAllJobs(),
            getPlacementOverview(),
          ]);
          setJobs(allJobs);
          setAnalytics(overview);
        } else {
          // RECRUITER
          const allJobs = await getAllJobs();
          setJobs(allJobs);
        }
      } catch (error) {
        console.error("Failed to load dashboard:", error);
      } finally {
        setLoading(false);
      }
    };

    loadDashboard();
  }, [user, role]);

  // Role-specific KPI cards
  const kpiCards =
    role === "TPO_ADMIN"
      ? [
          {
            label: "Total Students",
            value: loading ? "..." : analytics?.totalStudents ?? 0,
            icon: Users,
            bg: "rgba(139, 92, 246, 0.14)",
            color: "#7c3aed",
          },
          {
            label: "Placement Rate",
            value: loading ? "..." : `${analytics?.placementPercentage ?? 0}%`,
            icon: BarChart3,
            bg: "rgba(16, 185, 129, 0.14)",
            color: "#059669",
          },
          {
            label: "Highest CTC",
            value: loading ? "..." : `₹${analytics?.highestPackage ?? 0} LPA`,
            icon: Award,
            bg: "rgba(245, 158, 11, 0.14)",
            color: "#d97706",
          },
          {
            label: "Active Jobs",
            value: loading ? "..." : analytics?.activeJobs ?? jobs.length,
            icon: Briefcase,
            bg: "rgba(59, 130, 246, 0.14)",
            color: "#2563eb",
          },
        ]
      : role === "RECRUITER"
      ? [
          {
            label: "Total Job Postings",
            value: loading ? "..." : jobs.length,
            icon: Briefcase,
            bg: "rgba(139, 92, 246, 0.14)",
            color: "#7c3aed",
          },
          {
            label: "Published Jobs",
            value: loading
              ? "..."
              : jobs.filter((j) => j.status === "PUBLISHED").length,
            icon: CheckCircle2,
            bg: "rgba(16, 185, 129, 0.14)",
            color: "#059669",
          },
          {
            label: "Hiring Portal",
            value: "Recruiter",
            icon: Building2,
            bg: "rgba(59, 130, 246, 0.14)",
            color: "#2563eb",
          },
          {
            label: "Interview Rounds",
            value: "Manage →",
            icon: CalendarCheck,
            bg: "rgba(245, 158, 11, 0.14)",
            color: "#d97706",
          },
        ]
      : [
          {
            label: "Active Jobs",
            value: loading ? "..." : jobs.length,
            icon: Briefcase,
            bg: "rgba(139, 92, 246, 0.14)",
            color: "#7c3aed",
          },
          {
            label: "My Applications",
            value: loading ? "..." : applications.length,
            icon: FileText,
            bg: "rgba(59, 130, 246, 0.14)",
            color: "#2563eb",
          },
          {
            label: "Current CGPA",
            value: student?.cgpa ? student.cgpa.toFixed(2) : "—",
            icon: GraduationCap,
            bg: "rgba(16, 185, 129, 0.14)",
            color: "#059669",
          },
          {
            label: "Placement Status",
            value: student?.isPlaced ? "Placed 🎉" : "Open to Offers",
            icon: CheckCircle2,
            bg: "rgba(245, 158, 11, 0.14)",
            color: "#d97706",
          },
        ];

  // Role-specific Quick Actions
  const quickActions =
    role === "TPO_ADMIN"
      ? [
          { label: "Full Placement Analytics", to: "/analytics", icon: BarChart3, color: "#7c3aed" },
          { label: "Manage Placement Drives & QR", to: "/drives", icon: QrCode, color: "#2563eb" },
          { label: "Browse All Campus Jobs", to: "/jobs", icon: Briefcase, color: "#059669" },
        ]
      : role === "RECRUITER"
      ? [
          { label: "Manage Job Postings", to: "/jobs", icon: Briefcase, color: "#7c3aed" },
          { label: "Schedule & Review Interviews", to: "/interviews", icon: CalendarCheck, color: "#2563eb" },
          { label: "Issue & Track Offers", to: "/offers", icon: Award, color: "#059669" },
        ]
      : [
          { label: "Run Gemini ATS Resume Scan", to: "/ai-suite", icon: Sparkles, color: "#7c3aed" },
          { label: "Placement Drives & QR Pass", to: "/drives", icon: QrCode, color: "#2563eb" },
          { label: "Update Skills & Resume PDF", to: "/profile", icon: GraduationCap, color: "#059669" },
        ];

  return (
    <motion.div
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.35 }}
    >
      {/* Welcome Header */}
      <div className="dashboard-welcome">
        <div>
          <h1>Welcome back, {user?.firstName || "User"} 👋</h1>
          <p>
            {role === "STUDENT"
              ? "Track your eligibility, applications, and AI career readiness."
              : role === "TPO_ADMIN"
              ? "Monitor campus placement metrics, drives, and hiring companies."
              : "Manage job postings, candidate interviews, and offers."}
          </p>
        </div>

        <button
          className="dashboard-cta-btn"
          onClick={() => navigate(role === "TPO_ADMIN" ? "/analytics" : "/jobs")}
        >
          <span>{role === "TPO_ADMIN" ? "View Analytics" : "Explore Jobs"}</span>
          <ArrowRight size={16} />
        </button>
      </div>

      {/* Missing Profile Warning (Student only) */}
      {role === "STUDENT" && missingProfile && (
        <div className="profile-alert-banner">
          <div className="d-flex align-items-center gap-2">
            <AlertCircle size={20} color="#d97706" />
            <div>
              <strong className="d-block">Complete your Student Profile</strong>
              <small className="text-muted">
                Add your CGPA, branch, and 10th/12th marks to unlock 7-point job eligibility checks.
              </small>
            </div>
          </div>
          <button
            className="btn btn-sm btn-warning fw-semibold rounded-pill px-3"
            onClick={() => navigate("/profile")}
          >
            Setup Profile
          </button>
        </div>
      )}

      {/* KPI Cards */}
      <div className="kpi-grid">
        {kpiCards.map((card) => {
          const Icon = card.icon;
          return (
            <div key={card.label} className="glass-kpi-card">
              <div
                className="kpi-icon-box"
                style={{ background: card.bg, color: card.color }}
              >
                <Icon size={22} />
              </div>
              <div>
                <div className="kpi-label">{card.label}</div>
                <div className="kpi-value" style={{ fontSize: "19px" }}>
                  {card.value}
                </div>
              </div>
            </div>
          );
        })}
      </div>

      {/* Lower Two-Column Grid */}
      <div className="dashboard-main-grid">
        <div className="glass-panel">
          <div className="panel-header">
            <h2>{role === "STUDENT" ? "Latest Job Openings" : "Recent Campus Jobs"}</h2>
            <button className="panel-link-btn" onClick={() => navigate("/jobs")}>
              View All →
            </button>
          </div>

          {loading ? (
            <p className="text-muted mb-0">Loading jobs...</p>
          ) : jobs.length === 0 ? (
            <p className="text-muted mb-0">No jobs posted yet.</p>
          ) : (
            jobs.slice(0, 4).map((job) => (
              <div key={job.id} className="job-mini-card">
                <div>
                  <div className="job-mini-title">{job.title}</div>
                  <div className="job-mini-meta">
                    {job.companyName} • {job.location} ({job.workMode})
                  </div>
                </div>
                <span className="ctc-pill">₹{job.ctc} LPA</span>
              </div>
            ))
          )}
        </div>

        <div className="glass-panel">
          <div className="panel-header">
            <h2>Quick Actions</h2>
          </div>

          {quickActions.map((action) => {
            const Icon = action.icon;
            return (
              <button
                key={action.to}
                className="quick-action-btn"
                onClick={() => navigate(action.to)}
              >
                <span className="d-flex align-items-center gap-2">
                  <Icon size={17} color={action.color} />
                  {action.label}
                </span>
                <ArrowRight size={16} />
              </button>
            );
          })}
        </div>
      </div>
    </motion.div>
  );
}

export default Dashboard;