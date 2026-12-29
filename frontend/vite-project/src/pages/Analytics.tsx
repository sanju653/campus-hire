import { useEffect, useState } from "react";
import { motion } from "framer-motion";
import {
  Award,
  BarChart3,
  Briefcase,
  Building2,
  Download,
  FileCheck2,
  TrendingUp,
  UserMinus,
  Users,
} from "lucide-react";
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import toast from "react-hot-toast";
import {
  downloadPlacementCsv,
  getPlacementOverview,
  type PlacementAnalytics,
} from "../services/analyticsService";

function Analytics() {
  const [data, setData] = useState<PlacementAnalytics | null>(null);
  const [loading, setLoading] = useState(true);
  const [exporting, setExporting] = useState(false);

  useEffect(() => {
    const loadAnalytics = async () => {
      try {
        const overview = await getPlacementOverview();
        setData(overview);
      } catch {
        toast.error("Failed to load placement analytics");
      } finally {
        setLoading(false);
      }
    };
    loadAnalytics();
  }, []);

  const handleExportCsv = async () => {
    setExporting(true);
    try {
      await downloadPlacementCsv();
      toast.success("Placement report downloaded!");
    } catch {
      toast.error("Failed to export placement report");
    } finally {
      setExporting(false);
    }
  };

  if (loading) {
    return <p className="text-muted">Loading TPO Placement Analytics...</p>;
  }

  if (!data) {
    return <p className="text-muted">No analytics available.</p>;
  }

  const pieData = [
    { name: "Placed", value: data.placedStudents },
    { name: "Unplaced", value: data.unplacedStudents },
  ];
  const PIE_COLORS = ["#10b981", "#e2e8f0"];

  return (
    <motion.div
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.35 }}
      className="d-flex flex-column gap-4"
    >
      <div className="jobs-header mb-0">
        <div>
          <h1>TPO Placement Analytics</h1>
          <p>Campus-wide placement rate, packages, branch stats, and downloadable reports.</p>
        </div>

        <button
          className="dashboard-cta-btn"
          disabled={exporting}
          onClick={handleExportCsv}
        >
          <Download size={16} />
          <span>{exporting ? "Exporting..." : "Export CSV Report"}</span>
        </button>
      </div>

      {/* Primary KPI Row */}
      <div className="kpi-grid mb-0">
        <div className="glass-kpi-card">
          <div className="kpi-icon-box" style={{ background: "rgba(139,92,246,0.14)", color: "#7c3aed" }}>
            <Users size={22} />
          </div>
          <div>
            <div className="kpi-label">Placed / Total</div>
            <div className="kpi-value">
              {data.placedStudents} / {data.totalStudents}
            </div>
          </div>
        </div>

        <div className="glass-kpi-card">
          <div className="kpi-icon-box" style={{ background: "rgba(16,185,129,0.14)", color: "#059669" }}>
            <BarChart3 size={22} />
          </div>
          <div>
            <div className="kpi-label">Placement Rate</div>
            <div className="kpi-value">{data.placementPercentage}%</div>
          </div>
        </div>

        <div className="glass-kpi-card">
          <div className="kpi-icon-box" style={{ background: "rgba(245,158,11,0.14)", color: "#d97706" }}>
            <Award size={22} />
          </div>
          <div>
            <div className="kpi-label">Highest Package</div>
            <div className="kpi-value">₹{data.highestPackage} LPA</div>
          </div>
        </div>

        <div className="glass-kpi-card">
          <div className="kpi-icon-box" style={{ background: "rgba(59,130,246,0.14)", color: "#2563eb" }}>
            <TrendingUp size={22} />
          </div>
          <div>
            <div className="kpi-label">Average / Median</div>
            <div className="kpi-value" style={{ fontSize: "18px" }}>
              ₹{data.averagePackage} / ₹{data.medianPackage ?? 0} LPA
            </div>
          </div>
        </div>
      </div>

      {/* Secondary KPI Row */}
      <div className="kpi-grid mb-0">
        <div className="glass-kpi-card">
          <div className="kpi-icon-box" style={{ background: "rgba(239,68,68,0.12)", color: "#dc2626" }}>
            <UserMinus size={22} />
          </div>
          <div>
            <div className="kpi-label">Unplaced Students</div>
            <div className="kpi-value">{data.unplacedStudents}</div>
          </div>
        </div>

        <div className="glass-kpi-card">
          <div className="kpi-icon-box" style={{ background: "rgba(99,102,241,0.14)", color: "#4f46e5" }}>
            <Building2 size={22} />
          </div>
          <div>
            <div className="kpi-label">Total Companies</div>
            <div className="kpi-value">{data.totalCompanies}</div>
          </div>
        </div>

        <div className="glass-kpi-card">
          <div className="kpi-icon-box" style={{ background: "rgba(16,185,129,0.14)", color: "#059669" }}>
            <FileCheck2 size={22} />
          </div>
          <div>
            <div className="kpi-label">Total Offers</div>
            <div className="kpi-value">{data.totalOffers}</div>
          </div>
        </div>

        <div className="glass-kpi-card">
          <div className="kpi-icon-box" style={{ background: "rgba(59,130,246,0.14)", color: "#2563eb" }}>
            <Briefcase size={22} />
          </div>
          <div>
            <div className="kpi-label">Active Jobs</div>
            <div className="kpi-value">{data.activeJobs}</div>
          </div>
        </div>
      </div>

      {/* Interactive Recharts Row */}
      <div className="dashboard-main-grid" style={{ gridTemplateColumns: "1fr 1.6fr" }}>
        {/* Placed vs Unplaced Donut */}
        <div className="glass-panel">
          <h2 className="h5 fw-bold mb-3">Placed vs. Unplaced</h2>
          {data.totalStudents === 0 ? (
            <p className="text-muted mb-0">No student records yet.</p>
          ) : (
            <div style={{ width: "100%", height: 250 }}>
              <ResponsiveContainer>
                <PieChart>
                  <Pie
                    data={pieData}
                    dataKey="value"
                    nameKey="name"
                    innerRadius={58}
                    outerRadius={88}
                    paddingAngle={4}
                  >
                    {pieData.map((_, idx) => (
                      <Cell key={idx} fill={PIE_COLORS[idx]} />
                    ))}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            </div>
          )}
        </div>

        {/* Branch-Wise Placements Bar Chart */}
        <div className="glass-panel">
          <h2 className="h5 fw-bold mb-3">Branch-Wise Placements</h2>
          {data.departmentStats.length === 0 ? (
            <p className="text-muted mb-0">No placement records yet.</p>
          ) : (
            <div style={{ width: "100%", height: 250 }}>
              <ResponsiveContainer>
                <BarChart data={data.departmentStats}>
                  <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.25)" />
                  <XAxis dataKey="department" fontSize={12} />
                  <YAxis allowDecimals={false} fontSize={12} />
                  <Tooltip />
                  <Bar dataKey="placedCount" name="Placed Students" fill="#7c3aed" radius={[8, 8, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          )}
        </div>
      </div>

      {/* Top Hiring Companies Bar Chart */}
      <div className="glass-panel">
        <h2 className="h5 fw-bold mb-3 d-flex align-items-center gap-2">
          <Building2 size={18} color="#2563eb" />
          Top Hiring Companies
        </h2>
        {data.topCompanies.length === 0 ? (
          <p className="text-muted mb-0">No hires recorded yet.</p>
        ) : (
          <div style={{ width: "100%", height: 260 }}>
            <ResponsiveContainer>
              <BarChart data={data.topCompanies}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.25)" />
                <XAxis dataKey="companyName" fontSize={12} />
                <YAxis allowDecimals={false} fontSize={12} />
                <Tooltip />
                <Bar dataKey="hiresCount" name="Hires" fill="#2563eb" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        )}
      </div>
    </motion.div>
  );
}

export default Analytics;
