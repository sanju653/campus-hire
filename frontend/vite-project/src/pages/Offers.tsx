import { useEffect, useState } from "react";
import { motion } from "framer-motion";
import { Award, Calendar, CheckCircle2, ExternalLink, Plus, XCircle } from "lucide-react";
import toast from "react-hot-toast";
import useAuthStore from "../store/authStore";
import { getStudentByUserId } from "../services/studentService";
import {
  getAllJobs,
  getJobsByCompany,
  getRecruiterByUserId,
  type Job,
} from "../services/jobService";
import { getJobApplicants, type JobApplicant } from "../services/applicationService";
import { getVerifiedCompanies, type Company } from "../services/companyService";
import {
  acceptOffer,
  createOffer,
  declineOffer,
  getOffersByStudent,
  type Offer,
} from "../services/offerService";

function Offers() {
  const user = useAuthStore((state) => state.user);
  const role = user?.role || "STUDENT";

  // Student Offers State
  const [offers, setOffers] = useState<Offer[]>([]);
  const [loading, setLoading] = useState(true);
  const [actionId, setActionId] = useState<number | null>(null);

  // Recruiter Issue Offer State
  const [companies, setCompanies] = useState<Company[]>([]);
  const [jobs, setJobs] = useState<Job[]>([]);
  const [applicants, setApplicants] = useState<JobApplicant[]>([]);
  const [companyId, setCompanyId] = useState<number | "">("");
  const [jobId, setJobId] = useState<number | "">("");
  const [studentId, setStudentId] = useState<number | "">("");
  const [ctc, setCtc] = useState(12.0);
  const [deadline, setDeadline] = useState("");
  const [issuing, setIssuing] = useState(false);

  const loadOffers = async () => {
    if (!user) return;
    setLoading(true);
    try {
      if (role === "STUDENT") {
        const student = await getStudentByUserId(user.userId);
        const data = await getOffersByStudent(student.id);
        setOffers(data);
      } else if (role === "RECRUITER") {
        const [cList, rec] = await Promise.all([
          getVerifiedCompanies(),
          getRecruiterByUserId(user.userId).catch(() => null),
        ]);
        const jList = rec
          ? await getJobsByCompany(rec.companyId)
          : await getAllJobs();
        setCompanies(cList);
        setJobs(jList);
        if (rec) setCompanyId(rec.companyId);
        else if (cList.length > 0) setCompanyId(cList[0].id);
        if (jList.length > 0) setJobId(jList[0].id);
      } else {
        const [cList, jList] = await Promise.all([
          getVerifiedCompanies(),
          getAllJobs(),
        ]);
        setCompanies(cList);
        setJobs(jList);
        if (cList.length > 0) setCompanyId(cList[0].id);
        if (jList.length > 0) setJobId(jList[0].id);
      }
    } catch (err: any) {
      if (err.response?.status !== 404) {
        toast.error("Failed to load offers");
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadOffers();
  }, [user, role]);

  useEffect(() => {
    const loadApplicants = async () => {
      if (role === "STUDENT" || !jobId) return;
      try {
        const apps = await getJobApplicants(Number(jobId));
        setApplicants(apps);
        if (apps.length > 0) setStudentId(apps[0].studentId);
      } catch {
        setApplicants([]);
      }
    };
    loadApplicants();
  }, [jobId, role]);

  const handleIssueOffer = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!companyId || !jobId || !studentId || !deadline) {
      toast.error("Please select company, job, applicant, and deadline!");
      return;
    }
    setIssuing(true);
    try {
      await createOffer({
        companyId: Number(companyId),
        jobId: Number(jobId),
        studentId: Number(studentId),
        ctc: Number(ctc),
        acceptanceDeadline: `${deadline}:00`,
      });
      toast.success("Offer sent to student!");
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to issue offer");
    } finally {
      setIssuing(false);
    }
  };

  const handleAccept = async (offerId: number) => {
    setActionId(offerId);
    try {
      await acceptOffer(offerId);
      toast.success("Congratulations! Offer accepted & placement recorded.");
      loadOffers();
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Could not accept offer");
    } finally {
      setActionId(null);
    }
  };

  const handleDecline = async (offerId: number) => {
    setActionId(offerId);
    try {
      await declineOffer(offerId);
      toast.success("Offer declined.");
      loadOffers();
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Could not decline offer");
    } finally {
      setActionId(null);
    }
  };

  if (role !== "STUDENT") {
    return (
      <motion.div
        initial={{ opacity: 0, y: 12 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.35 }}
      >
        <div className="jobs-header">
          <div>
            <h1>Issue Placement Offer</h1>
            <p>Extend an official offer to a shortlisted applicant.</p>
          </div>
        </div>

        <form onSubmit={handleIssueOffer} className="glass-panel" style={{ maxWidth: "680px" }}>
          <h2 className="h5 fw-bold mb-3 d-flex align-items-center gap-2">
            <Plus size={18} /> Extend New Offer
          </h2>
          <div className="row g-3">
            <div className="col-md-6">
              <label className="form-label small fw-semibold">Company *</label>
              <select className="form-select" required value={companyId} onChange={(e) => setCompanyId(Number(e.target.value))}>
                {companies.map((c) => (
                  <option key={c.id} value={c.id}>{c.name}</option>
                ))}
              </select>
            </div>
            <div className="col-md-6">
              <label className="form-label small fw-semibold">Job *</label>
              <select className="form-select" required value={jobId} onChange={(e) => setJobId(Number(e.target.value))}>
                {jobs.map((j) => (
                  <option key={j.id} value={j.id}>{j.title} ({j.companyName})</option>
                ))}
              </select>
            </div>
            <div className="col-md-6">
              <label className="form-label small fw-semibold">Applicant / Student *</label>
              <select className="form-select" required value={studentId} onChange={(e) => setStudentId(Number(e.target.value))}>
                {applicants.length === 0 && <option value="">No applicants for this job</option>}
                {applicants.map((a) => (
                  <option key={a.id} value={a.studentId}>{a.studentName} ({a.status})</option>
                ))}
              </select>
            </div>
            <div className="col-md-3">
              <label className="form-label small fw-semibold">CTC (LPA) *</label>
              <input type="number" step="0.5" className="form-control" required value={ctc} onChange={(e) => setCtc(Number(e.target.value))} />
            </div>
            <div className="col-md-3">
              <label className="form-label small fw-semibold">Deadline *</label>
              <input type="datetime-local" className="form-control" required value={deadline} onChange={(e) => setDeadline(e.target.value)} />
            </div>
            <div className="col-12">
              <button type="submit" className="btn-apply px-4" style={{ flex: "unset" }} disabled={issuing}>
                {issuing ? "Sending Offer..." : "Send Offer"}
              </button>
            </div>
          </div>
        </form>
      </motion.div>
    );
  }

  return (
    <motion.div
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.35 }}
    >
      <div className="jobs-header">
        <div>
          <h1>My Job Offers</h1>
          <p>Review, accept, or decline official placement offers.</p>
        </div>
      </div>

      {loading ? (
        <p className="text-muted">Loading offers...</p>
      ) : offers.length === 0 ? (
        <div className="glass-panel text-center py-5">
          <Award size={36} color="#94a3b8" className="mb-2" />
          <p className="text-muted mb-0">No offers received yet.</p>
        </div>
      ) : (
        <div className="jobs-grid">
          {offers.map((offer) => (
            <div key={offer.id} className="job-glass-card">
              <div>
                <div className="job-card-top">
                  <div>
                    <div className="job-company-tag">{offer.companyName}</div>
                    <h3 className="job-card-title">{offer.jobTitle}</h3>
                  </div>
                  <span className="ctc-pill">₹{offer.ctc} LPA</span>
                </div>

                <div className="job-meta-row mt-2">
                  <span className="job-meta-item">
                    <Calendar size={14} />
                    Respond by{" "}
                    {new Date(offer.acceptanceDeadline).toLocaleDateString()}
                  </span>
                  <span className="badge rounded-pill bg-primary-subtle text-primary">
                    {offer.status}
                  </span>
                </div>

                {offer.offerLetterUrl && (
                  <a
                    href={offer.offerLetterUrl}
                    target="_blank"
                    rel="noreferrer"
                    className="d-inline-flex align-items-center gap-1 small mt-3 text-decoration-none fw-semibold"
                  >
                    View Offer Letter <ExternalLink size={13} />
                  </a>
                )}
              </div>

              {offer.status === "PENDING" && (
                <div className="job-card-actions">
                  <button
                    className="btn-eligibility text-danger border-danger-subtle"
                    disabled={actionId === offer.id}
                    onClick={() => handleDecline(offer.id)}
                  >
                    <XCircle size={15} className="me-1" />
                    Decline
                  </button>
                  <button
                    className="btn-apply"
                    disabled={actionId === offer.id}
                    onClick={() => handleAccept(offer.id)}
                  >
                    <CheckCircle2 size={15} className="me-1" />
                    Accept Offer
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </motion.div>
  );
}

export default Offers;
