import { useEffect, useState } from "react";
import { motion } from "framer-motion";
import { Building2, CheckCircle2, Globe, MapPin, Plus, UserCheck, XCircle } from "lucide-react";
import toast from "react-hot-toast";
import useAuthStore from "../store/authStore";
import {
  createCompany,
  getAllCompanies,
  onboardRecruiter,
  verifyCompany,
  type Company,
} from "../services/companyService";

function Companies() {
  const user = useAuthStore((state) => state.user);
  const role = user?.role || "STUDENT";

  const [companies, setCompanies] = useState<Company[]>([]);
  const [loading, setLoading] = useState(true);

  // Register Company Form
  const [name, setName] = useState("");
  const [industry, setIndustry] = useState("");
  const [location, setLocation] = useState("");
  const [website, setWebsite] = useState("");
  const [description, setDescription] = useState("");
  const [creating, setCreating] = useState(false);

  // Recruiter Onboarding Form
  const [selectedCompanyId, setSelectedCompanyId] = useState<number | "">("");
  const [designation, setDesignation] = useState("University Recruiting Lead");
  const [onboarding, setOnboarding] = useState(false);

  const loadCompanies = async () => {
    setLoading(true);
    try {
      const list = await getAllCompanies();
      setCompanies(list);
      if (list.length > 0 && !selectedCompanyId) {
        setSelectedCompanyId(list[0].id);
      }
    } catch {
      toast.error("Failed to load companies");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadCompanies();
  }, []);

  const handleCreateCompany = async (e: React.FormEvent) => {
    e.preventDefault();
    setCreating(true);
    try {
      await createCompany({
        name: name.trim(),
        industry: industry.trim() || undefined,
        location: location.trim() || undefined,
        website: website.trim() || undefined,
        description: description.trim() || undefined,
      });
      toast.success("Company registered! Pending TPO verification.");
      setName("");
      setIndustry("");
      setLocation("");
      setWebsite("");
      setDescription("");
      loadCompanies();
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to register company");
    } finally {
      setCreating(false);
    }
  };

  const handleVerify = async (companyId: number, status: "VERIFIED" | "REJECTED") => {
    try {
      await verifyCompany(companyId, status);
      toast.success(`Company marked as ${status}`);
      loadCompanies();
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Verification update failed");
    }
  };

  const handleOnboardRecruiter = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user || !selectedCompanyId) return;
    setOnboarding(true);
    try {
      await onboardRecruiter({
        userId: user.userId,
        companyId: Number(selectedCompanyId),
        designation: designation.trim(),
      });
      toast.success("Recruiter profile linked to company!");
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Recruiter onboarding failed");
    } finally {
      setOnboarding(false);
    }
  };

  return (
    <motion.div
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.35 }}
      className="d-flex flex-column gap-4"
    >
      <div className="jobs-header mb-0">
        <div>
          <h1 className="d-flex align-items-center gap-2">
            <Building2 size={24} color="#7c3aed" />
            Companies &amp; Recruiter Onboarding
          </h1>
          <p>Register companies, verify them as TPO, or link your Recruiter profile.</p>
        </div>
      </div>

      {/* Forms Row */}
      <div className="dashboard-main-grid" style={{ gridTemplateColumns: role === "RECRUITER" ? "1.3fr 1fr" : "1fr" }}>
        <form onSubmit={handleCreateCompany} className="glass-panel">
          <h2 className="h5 fw-bold mb-3 d-flex align-items-center gap-2">
            <Plus size={18} /> Register a Company
          </h2>
          <div className="row g-2">
            <div className="col-md-6">
              <input className="form-control" required placeholder="Company Name *" value={name} onChange={(e) => setName(e.target.value)} />
            </div>
            <div className="col-md-6">
              <input className="form-control" placeholder="Industry (e.g. IT, Fintech)" value={industry} onChange={(e) => setIndustry(e.target.value)} />
            </div>
            <div className="col-md-6">
              <input className="form-control" placeholder="Location (e.g. Bengaluru)" value={location} onChange={(e) => setLocation(e.target.value)} />
            </div>
            <div className="col-md-6">
              <input className="form-control" placeholder="Website URL" value={website} onChange={(e) => setWebsite(e.target.value)} />
            </div>
            <div className="col-12">
              <input className="form-control" placeholder="Short description" value={description} onChange={(e) => setDescription(e.target.value)} />
            </div>
            <div className="col-12 mt-2">
              <button type="submit" className="btn-apply px-4" style={{ flex: "unset" }} disabled={creating}>
                {creating ? "Submitting..." : "Register Company"}
              </button>
            </div>
          </div>
        </form>

        {role === "RECRUITER" && (
          <form onSubmit={handleOnboardRecruiter} className="glass-panel">
            <h2 className="h5 fw-bold mb-3 d-flex align-items-center gap-2">
              <UserCheck size={18} color="#2563eb" /> Link My Recruiter Profile
            </h2>
            <div className="d-flex flex-column gap-2">
              <select
                className="form-select"
                required
                value={selectedCompanyId}
                onChange={(e) => setSelectedCompanyId(Number(e.target.value))}
              >
                {companies.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name} ({c.verificationStatus})
                  </option>
                ))}
              </select>
              <input
                className="form-control"
                placeholder="Your Designation"
                value={designation}
                onChange={(e) => setDesignation(e.target.value)}
              />
              <button type="submit" className="btn-apply mt-1" disabled={onboarding}>
                {onboarding ? "Linking..." : "Link Recruiter Profile"}
              </button>
            </div>
          </form>
        )}
      </div>

      {/* Companies List */}
      <div className="glass-panel">
        <h2 className="h5 fw-bold mb-3">Registered Companies</h2>
        {loading ? (
          <p className="text-muted mb-0">Loading companies...</p>
        ) : companies.length === 0 ? (
          <p className="text-muted mb-0">No companies registered yet.</p>
        ) : (
          <div className="jobs-grid">
            {companies.map((c) => (
              <div key={c.id} className="job-glass-card">
                <div>
                  <div className="job-card-top">
                    <div>
                      <div className="job-company-tag">{c.industry || "Technology"}</div>
                      <h3 className="job-card-title">{c.name}</h3>
                    </div>
                    <span
                      className="ctc-pill"
                      style={{
                        background:
                          c.verificationStatus === "VERIFIED"
                            ? "rgba(16,185,129,0.14)"
                            : c.verificationStatus === "REJECTED"
                            ? "rgba(239,68,68,0.14)"
                            : "rgba(245,158,11,0.14)",
                        color:
                          c.verificationStatus === "VERIFIED"
                            ? "#059669"
                            : c.verificationStatus === "REJECTED"
                            ? "#dc2626"
                            : "#d97706",
                      }}
                    >
                      {c.verificationStatus}
                    </span>
                  </div>

                  <div className="job-meta-row">
                    {c.location && (
                      <span className="job-meta-item">
                        <MapPin size={14} /> {c.location}
                      </span>
                    )}
                    {c.website && (
                      <a href={c.website} target="_blank" rel="noreferrer" className="job-meta-item text-decoration-none">
                        <Globe size={14} /> Website
                      </a>
                    )}
                  </div>
                </div>

                {role === "TPO_ADMIN" && c.verificationStatus !== "VERIFIED" && (
                  <div className="job-card-actions">
                    <button
                      className="btn-eligibility text-danger border-danger-subtle"
                      onClick={() => handleVerify(c.id, "REJECTED")}
                    >
                      <XCircle size={14} className="me-1" /> Reject
                    </button>
                    <button
                      className="btn-apply"
                      onClick={() => handleVerify(c.id, "VERIFIED")}
                    >
                      <CheckCircle2 size={14} className="me-1" /> Verify
                    </button>
                  </div>
                )}
              </div>
            ))}
          </div>
        )}
      </div>
    </motion.div>
  );
}

export default Companies;
