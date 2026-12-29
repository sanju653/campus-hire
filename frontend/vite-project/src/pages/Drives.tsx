import { useEffect, useState } from "react";
import { motion } from "framer-motion";
import { Calendar, CheckCircle2, MapPin, Plus, QrCode, Users, X } from "lucide-react";
import toast from "react-hot-toast";
import useAuthStore from "../store/authStore";
import { getStudentByUserId } from "../services/studentService";
import { getVerifiedCompanies, type Company } from "../services/companyService";
import {
  checkInStudent,
  createDrive,
  getOpenDrives,
  registerForDrive,
  type DriveAttendance,
  type DriveRegistration,
  type PlacementDrive,
} from "../services/driveService";

function Drives() {
  const user = useAuthStore((state) => state.user);
  const role = user?.role || "STUDENT";

  const [drives, setDrives] = useState<PlacementDrive[]>([]);
  const [studentId, setStudentId] = useState<number | null>(null);
  const [loading, setLoading] = useState(true);
  const [registeringId, setRegisteringId] = useState<number | null>(null);

  // Digital QR Admit Pass Modal
  const [admitPass, setAdmitPass] = useState<DriveRegistration | null>(null);

  // TPO Gate Check-In State
  const [ticketToken, setTicketToken] = useState("");
  const [checkingIn, setCheckingIn] = useState(false);
  const [lastCheckIn, setLastCheckIn] = useState<DriveAttendance | null>(null);

  // TPO Create Drive Modal State
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [companies, setCompanies] = useState<Company[]>([]);
  const [driveTitle, setDriveTitle] = useState("");
  const [driveCompanyId, setDriveCompanyId] = useState<number | "">("");
  const [driveDate, setDriveDate] = useState("");
  const [regDeadline, setRegDeadline] = useState("");
  const [venue, setVenue] = useState("");
  const [driveDesc, setDriveDesc] = useState("");
  const [creatingDrive, setCreatingDrive] = useState(false);

  const loadDrives = async () => {
    setLoading(true);
    try {
      const data = await getOpenDrives();
      setDrives(data);

      if (user && role === "STUDENT") {
        try {
          const student = await getStudentByUserId(user.userId);
          setStudentId(student.id);
        } catch {
          // Student profile not created yet
        }
      } else if (role === "TPO_ADMIN") {
        const verified = await getVerifiedCompanies().catch(() => []);
        setCompanies(verified);
        if (verified.length > 0 && !driveCompanyId) {
          setDriveCompanyId(verified[0].id);
        }
      }
    } catch {
      toast.error("Failed to load placement drives");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDrives();
  }, [user, role]);

  const handleRegister = async (driveId: number) => {
    if (!studentId) {
      toast.error("Please complete your Student Profile first!");
      return;
    }
    setRegisteringId(driveId);
    try {
      const pass = await registerForDrive(driveId, studentId);
      setAdmitPass(pass);
      toast.success("Registered! Digital QR Admit Pass generated.");
      loadDrives();
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Could not register for drive");
    } finally {
      setRegisteringId(null);
    }
  };

  const handleGateCheckIn = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!ticketToken.trim()) return;
    setCheckingIn(true);
    try {
      const attendance = await checkInStudent(ticketToken.trim());
      setLastCheckIn(attendance);
      setTicketToken("");
      toast.success(`Checked in: ${attendance.studentName}`);
      loadDrives();
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Invalid or duplicate QR token");
    } finally {
      setCheckingIn(false);
    }
  };

  const handleCreateDrive = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!driveCompanyId || !driveDate || !regDeadline) {
      toast.error("Please fill required drive fields!");
      return;
    }
    setCreatingDrive(true);
    try {
      await createDrive({
        title: driveTitle.trim(),
        companyId: Number(driveCompanyId),
        description: driveDesc.trim() || undefined,
        driveDate,
        venue: venue.trim(),
        registrationDeadline: `${regDeadline}:00`,
      });
      toast.success("Placement drive created!");
      setShowCreateModal(false);
      setDriveTitle("");
      setVenue("");
      setDriveDesc("");
      loadDrives();
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to create drive");
    } finally {
      setCreatingDrive(false);
    }
  };

  return (
    <motion.div
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.35 }}
    >
      <div className="jobs-header">
        <div>
          <h1>Placement Drives &amp; QR Passes</h1>
          <p>
            {role === "TPO_ADMIN"
              ? "Create campus drives and verify student entry at the gate."
              : "Register for upcoming campus drives and get your instant QR Admit Pass."}
          </p>
        </div>

        {role === "TPO_ADMIN" && (
          <button
            className="dashboard-cta-btn"
            onClick={() => setShowCreateModal(true)}
          >
            <Plus size={16} />
            <span>Create Drive</span>
          </button>
        )}
      </div>

      {/* TPO Gate Check-In Scanner */}
      {role === "TPO_ADMIN" && (
        <div className="glass-panel mb-4">
          <h2 className="h5 fw-bold mb-3 d-flex align-items-center gap-2">
            <QrCode size={18} color="#7c3aed" />
            Gate QR Check-In Verification
          </h2>
          <form onSubmit={handleGateCheckIn} className="d-flex flex-wrap gap-2">
            <input
              type="text"
              className="form-control rounded-pill px-3"
              style={{ maxWidth: "380px" }}
              placeholder="Enter or scan Ticket Token (e.g. DRIVE-1-A1B2C3D4)"
              value={ticketToken}
              onChange={(e) => setTicketToken(e.target.value)}
            />
            <button
              type="submit"
              className="btn-apply px-4"
              style={{ flex: "unset" }}
              disabled={checkingIn}
            >
              {checkingIn ? "Verifying..." : "Verify & Check-In"}
            </button>
          </form>

          {lastCheckIn && (
            <div className="alert alert-success mt-3 mb-0 rounded-4 d-flex align-items-center gap-2">
              <CheckCircle2 size={18} />
              <span>
                <strong>{lastCheckIn.studentName}</strong> ({lastCheckIn.rollNumber} •{" "}
                {lastCheckIn.department}) checked in for{" "}
                <strong>{lastCheckIn.driveTitle}</strong>
              </span>
            </div>
          )}
        </div>
      )}

      {/* Open Drives Grid */}
      {loading ? (
        <p className="text-muted">Loading placement drives...</p>
      ) : drives.length === 0 ? (
        <div className="glass-panel text-center py-5">
          <p className="text-muted mb-0">No open placement drives right now.</p>
        </div>
      ) : (
        <div className="jobs-grid">
          {drives.map((drive) => (
            <div key={drive.id} className="job-glass-card">
              <div>
                <div className="job-card-top">
                  <div>
                    <div className="job-company-tag">{drive.companyName}</div>
                    <h3 className="job-card-title">{drive.title}</h3>
                  </div>
                  <span className="ctc-pill">{drive.status.replaceAll("_", " ")}</span>
                </div>

                <p className="small text-secondary mt-2 mb-2">{drive.description}</p>

                <div className="job-meta-row">
                  <span className="job-meta-item">
                    <Calendar size={14} />
                    {new Date(drive.driveDate).toLocaleString()}
                  </span>
                  <span className="job-meta-item">
                    <MapPin size={14} />
                    {drive.venue}
                  </span>
                  <span className="job-meta-item">
                    <Users size={14} />
                    {drive.registeredCount} Registered • {drive.attendedCount} Checked-In
                  </span>
                </div>
              </div>

              {role === "STUDENT" && (
                <div className="job-card-actions">
                  <button
                    className="btn-apply"
                    disabled={registeringId === drive.id}
                    onClick={() => handleRegister(drive.id)}
                  >
                    <QrCode size={15} className="me-1" />
                    {registeringId === drive.id
                      ? "Generating Pass..."
                      : "Register & Get QR Pass"}
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      {/* Create Drive Modal (TPO_ADMIN) */}
      {showCreateModal && (
        <div
          className="modal-backdrop-glass"
          onClick={() => setShowCreateModal(false)}
        >
          <motion.div
            className="eligibility-modal"
            initial={{ opacity: 0, scale: 0.95 }}
            animate={{ opacity: 1, scale: 1 }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h4 className="fw-bold mb-0">Create Placement Drive</h4>
              <button
                className="btn btn-sm btn-light rounded-circle"
                onClick={() => setShowCreateModal(false)}
              >
                <X size={18} />
              </button>
            </div>
            <form onSubmit={handleCreateDrive} className="row g-3">
              <div className="col-12">
                <label className="form-label small fw-semibold">Drive Title *</label>
                <input className="form-control" required placeholder="e.g. TCS Campus Drive 2026" value={driveTitle} onChange={(e) => setDriveTitle(e.target.value)} />
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Company *</label>
                <select className="form-select" required value={driveCompanyId} onChange={(e) => setDriveCompanyId(Number(e.target.value))}>
                  {companies.map((c) => (
                    <option key={c.id} value={c.id}>{c.name}</option>
                  ))}
                </select>
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Venue *</label>
                <input className="form-control" required placeholder="Main Auditorium" value={venue} onChange={(e) => setVenue(e.target.value)} />
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Drive Date *</label>
                <input type="date" className="form-control" required value={driveDate} onChange={(e) => setDriveDate(e.target.value)} />
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Registration Deadline *</label>
                <input type="datetime-local" className="form-control" required value={regDeadline} onChange={(e) => setRegDeadline(e.target.value)} />
              </div>
              <div className="col-12">
                <label className="form-label small fw-semibold">Description</label>
                <textarea className="form-control" rows={2} value={driveDesc} onChange={(e) => setDriveDesc(e.target.value)} />
              </div>
              <div className="col-12 d-flex justify-content-end gap-2">
                <button type="button" className="btn btn-light rounded-pill px-4" onClick={() => setShowCreateModal(false)}>Cancel</button>
                <button type="submit" className="btn-apply px-4" style={{ flex: "unset" }} disabled={creatingDrive}>
                  {creatingDrive ? "Creating..." : "Create Drive"}
                </button>
              </div>
            </form>
          </motion.div>
        </div>
      )}

      {/* Digital Admit Pass Modal */}
      {admitPass && (
        <div
          className="modal-backdrop-glass"
          onClick={() => setAdmitPass(null)}
        >
          <motion.div
            className="eligibility-modal text-center"
            initial={{ opacity: 0, scale: 0.95 }}
            animate={{ opacity: 1, scale: 1 }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="d-flex justify-content-between align-items-center mb-3">
              <span className="badge rounded-pill bg-success-subtle text-success px-3 py-2">
                Digital Admit Pass
              </span>
              <button
                className="btn btn-sm btn-light rounded-circle"
                onClick={() => setAdmitPass(null)}
              >
                <X size={18} />
              </button>
            </div>

            <h4 className="fw-bold mb-1">{admitPass.driveTitle}</h4>
            <p className="text-muted small mb-3">
              {admitPass.companyName} • {admitPass.venue}
            </p>

            {admitPass.qrCodeBase64 && (
              <img
                src={admitPass.qrCodeBase64}
                alt="Drive QR Admit Pass"
                className="rounded-4 border p-2 bg-white shadow-sm mb-3"
                style={{ width: "210px", height: "210px" }}
              />
            )}

            <div className="p-3 rounded-4 bg-light border text-start small">
              <div>
                <strong>Student:</strong> {admitPass.studentName} ({admitPass.rollNumber})
              </div>
              <div>
                <strong>Department:</strong> {admitPass.department}
              </div>
              <div>
                <strong>Ticket Token:</strong>{" "}
                <code className="fw-bold text-primary">{admitPass.ticketToken}</code>
              </div>
              {admitPass.instructions && (
                <div className="mt-1 text-muted">{admitPass.instructions}</div>
              )}
            </div>
          </motion.div>
        </div>
      )}
    </motion.div>
  );
}

export default Drives;
