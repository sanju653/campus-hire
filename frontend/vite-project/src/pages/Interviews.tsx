import { useEffect, useState } from "react";
import { motion } from "framer-motion";
import { CalendarCheck, ExternalLink, MapPin, Plus, RefreshCw, UserCheck, Video, X } from "lucide-react";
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
import {
  addRoundToJob,
  getInterviewsByJob,
  getInterviewsByStudent,
  getRoundsByJob,
  rescheduleInterview,
  scheduleInterview,
  submitInterviewFeedback,
  type Interview,
  type RecruitmentRound,
} from "../services/interviewService";

function Interviews() {
  const user = useAuthStore((state) => state.user);
  const role = user?.role || "STUDENT";

  const [interviews, setInterviews] = useState<Interview[]>([]);
  const [loading, setLoading] = useState(true);

  // Recruiter state
  const [jobs, setJobs] = useState<Job[]>([]);
  const [selectedJobId, setSelectedJobId] = useState<number | "">("");
  const [rounds, setRounds] = useState<RecruitmentRound[]>([]);
  const [applicants, setApplicants] = useState<JobApplicant[]>([]);
  const [jobInterviews, setJobInterviews] = useState<Interview[]>([]);

  // Add Round state
  const [roundNumber, setRoundNumber] = useState(1);
  const [roundName, setRoundName] = useState("");
  const [roundType, setRoundType] = useState<"ONLINE_ASSESSMENT" | "TECHNICAL_INTERVIEW" | "HR_INTERVIEW">("TECHNICAL_INTERVIEW");

  // Schedule Interview state
  const [applicationId, setApplicationId] = useState<number | "">("");
  const [roundId, setRoundId] = useState<number | "">("");
  const [interviewerName, setInterviewerName] = useState("");
  const [scheduledAt, setScheduledAt] = useState("");
  const [interviewType, setInterviewType] = useState<"ONLINE" | "IN_PERSON">("ONLINE");
  const [meetingLink, setMeetingLink] = useState("");

  // Reschedule Modal State
  const [rescheduleTarget, setRescheduleTarget] = useState<Interview | null>(null);
  const [newTime, setNewTime] = useState("");
  const [newMeetingLink, setNewMeetingLink] = useState("");

  // Feedback state
  const [feedbackInterviewId, setFeedbackInterviewId] = useState("");
  const [overallRating, setOverallRating] = useState(4);
  const [recommendation, setRecommendation] = useState<"STRONG_HIRE" | "HIRE" | "LEAN_REJECT" | "REJECT">("HIRE");
  const [feedbackComments, setFeedbackComments] = useState("");

  useEffect(() => {
    const loadData = async () => {
      if (!user) return;
      setLoading(true);
      try {
        if (role === "STUDENT") {
          const student = await getStudentByUserId(user.userId);
          setInterviews(await getInterviewsByStudent(student.id));
        } else if (role === "RECRUITER") {
          const rec = await getRecruiterByUserId(user.userId).catch(() => null);
          const jobList = rec
            ? await getJobsByCompany(rec.companyId)
            : await getAllJobs();
          setJobs(jobList);
          if (jobList.length > 0) setSelectedJobId(jobList[0].id);
        } else {
          const allJobs = await getAllJobs();
          setJobs(allJobs);
          if (allJobs.length > 0) setSelectedJobId(allJobs[0].id);
        }
      } catch (err: any) {
        if (err.response?.status !== 404) {
          toast.error("Failed to load interview data");
        }
      } finally {
        setLoading(false);
      }
    };
    loadData();
  }, [user, role]);

  const loadJobDetails = async (jobIdVal: number) => {
    try {
      const [rList, aList, iList] = await Promise.all([
        getRoundsByJob(jobIdVal),
        getJobApplicants(jobIdVal),
        getInterviewsByJob(jobIdVal),
      ]);
      setRounds(rList);
      setApplicants(aList);
      setJobInterviews(iList);
      if (rList.length > 0) setRoundId(rList[0].id);
      if (aList.length > 0) setApplicationId(aList[0].id);
    } catch {
      // Ignore
    }
  };

  useEffect(() => {
    if (role !== "STUDENT" && selectedJobId) {
      loadJobDetails(Number(selectedJobId));
    }
  }, [selectedJobId, role]);

  const handleAddRound = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedJobId) return;
    try {
      await addRoundToJob(Number(selectedJobId), {
        roundNumber: Number(roundNumber),
        roundName: roundName.trim(),
        roundType,
      });
      toast.success("Recruitment round added!");
      setRoundName("");
      loadJobDetails(Number(selectedJobId));
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to add round");
    }
  };

  const handleSchedule = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!applicationId || !roundId || !scheduledAt) {
      toast.error("Select applicant, round, and future date/time!");
      return;
    }
    try {
      const created = await scheduleInterview({
        applicationId: Number(applicationId),
        roundId: Number(roundId),
        interviewerName: interviewerName.trim() || "Tech Panel",
        scheduledAt: `${scheduledAt}:00`,
        interviewType,
        meetingLink: meetingLink.trim() || undefined,
      });
      toast.success(`Interview #${created.id} scheduled!`);
      setFeedbackInterviewId(String(created.id));
      if (selectedJobId) loadJobDetails(Number(selectedJobId));
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to schedule interview");
    }
  };

  const handleReschedule = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!rescheduleTarget || !newTime) return;
    try {
      await rescheduleInterview(rescheduleTarget.id, {
        scheduledAt: `${newTime}:00`,
        meetingLink: newMeetingLink.trim() || undefined,
      });
      toast.success("Interview rescheduled!");
      setRescheduleTarget(null);
      if (selectedJobId) loadJobDetails(Number(selectedJobId));
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Could not reschedule interview");
    }
  };

  const handleFeedback = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!feedbackInterviewId) return;
    try {
      await submitInterviewFeedback(Number(feedbackInterviewId), {
        overallRating: Number(overallRating),
        recommendation,
        feedbackComments: feedbackComments.trim() || undefined,
      });
      toast.success("Interview feedback submitted!");
      setFeedbackComments("");
      if (selectedJobId) loadJobDetails(Number(selectedJobId));
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to submit feedback");
    }
  };

  if (role !== "STUDENT") {
    return (
      <motion.div
        initial={{ opacity: 0, y: 12 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.35 }}
        className="d-flex flex-column gap-4"
      >
        <div className="jobs-header mb-0">
          <div>
            <h1>Recruitment Rounds &amp; Interviews</h1>
            <p>Configure rounds, schedule/reschedule interviews, and record feedback.</p>
          </div>
        </div>

        <div className="glass-panel">
          <label className="form-label small fw-semibold">Select Job</label>
          <select
            className="form-select"
            style={{ maxWidth: "420px" }}
            value={selectedJobId}
            onChange={(e) => setSelectedJobId(Number(e.target.value))}
          >
            {jobs.map((j) => (
              <option key={j.id} value={j.id}>
                {j.title} — {j.companyName}
              </option>
            ))}
          </select>
        </div>

        <div className="dashboard-main-grid" style={{ gridTemplateColumns: "1fr 1fr" }}>
          <form onSubmit={handleAddRound} className="glass-panel">
            <h2 className="h5 fw-bold mb-3 d-flex align-items-center gap-2">
              <Plus size={18} /> Add Recruitment Round
            </h2>
            <div className="row g-2">
              <div className="col-4">
                <input type="number" className="form-control" min={1} value={roundNumber} onChange={(e) => setRoundNumber(Number(e.target.value))} placeholder="Round #" />
              </div>
              <div className="col-8">
                <input className="form-control" required value={roundName} onChange={(e) => setRoundName(e.target.value)} placeholder="Round Name (e.g. Technical 1)" />
              </div>
              <div className="col-12">
                <select className="form-select" value={roundType} onChange={(e) => setRoundType(e.target.value as any)}>
                  <option value="ONLINE_ASSESSMENT">ONLINE_ASSESSMENT</option>
                  <option value="TECHNICAL_INTERVIEW">TECHNICAL_INTERVIEW</option>
                  <option value="HR_INTERVIEW">HR_INTERVIEW</option>
                </select>
              </div>
              <div className="col-12">
                <button type="submit" className="btn-apply">Add Round</button>
              </div>
            </div>
            {rounds.length > 0 && (
              <div className="mt-3 small text-muted">
                <strong>Existing Rounds:</strong>{" "}
                {rounds.map((r) => `${r.roundNumber}. ${r.roundName}`).join(" • ")}
              </div>
            )}
          </form>

          <form onSubmit={handleSchedule} className="glass-panel">
            <h2 className="h5 fw-bold mb-3">Schedule Interview</h2>
            <div className="row g-2">
              <div className="col-md-6">
                <select className="form-select" value={applicationId} onChange={(e) => setApplicationId(Number(e.target.value))}>
                  {applicants.length === 0 && <option value="">No applicants yet</option>}
                  {applicants.map((a) => (
                    <option key={a.id} value={a.id}>{a.studentName} (#{a.id})</option>
                  ))}
                </select>
              </div>
              <div className="col-md-6">
                <select className="form-select" value={roundId} onChange={(e) => setRoundId(Number(e.target.value))}>
                  {rounds.length === 0 && <option value="">Add a round first</option>}
                  {rounds.map((r) => (
                    <option key={r.id} value={r.id}>{r.roundNumber}. {r.roundName}</option>
                  ))}
                </select>
              </div>
              <div className="col-md-6">
                <input className="form-control" placeholder="Interviewer Name" value={interviewerName} onChange={(e) => setInterviewerName(e.target.value)} />
              </div>
              <div className="col-md-6">
                <input type="datetime-local" className="form-control" required value={scheduledAt} onChange={(e) => setScheduledAt(e.target.value)} />
              </div>
              <div className="col-md-4">
                <select className="form-select" value={interviewType} onChange={(e) => setInterviewType(e.target.value as any)}>
                  <option value="ONLINE">ONLINE</option>
                  <option value="IN_PERSON">IN_PERSON</option>
                </select>
              </div>
              <div className="col-md-8">
                <input className="form-control" placeholder="Meeting Link (if online)" value={meetingLink} onChange={(e) => setMeetingLink(e.target.value)} />
              </div>
              <div className="col-12">
                <button type="submit" className="btn-apply">Schedule Interview</button>
              </div>
            </div>
          </form>
        </div>

        {/* Scheduled Interviews List for Selected Job */}
        <div className="glass-panel">
          <h2 className="h5 fw-bold mb-3">Scheduled Interviews for This Job</h2>
          {jobInterviews.length === 0 ? (
            <p className="text-muted mb-0">No interviews scheduled for this job yet.</p>
          ) : (
            <div className="d-flex flex-column gap-2">
              {jobInterviews.map((iv) => (
                <div key={iv.id} className="job-mini-card flex-wrap mb-0">
                  <div>
                    <div className="job-mini-title">
                      {(iv as any).studentName || `Interview #${iv.id}`} — {iv.roundName}
                    </div>
                    <div className="job-mini-meta">
                      {new Date(iv.scheduledAt).toLocaleString()} • {iv.interviewerName} •{" "}
                      <strong>{iv.status}</strong>
                    </div>
                  </div>
                  <div className="d-flex gap-2">
                    <button
                      className="btn btn-sm btn-outline-primary rounded-pill"
                      onClick={() => {
                        setRescheduleTarget(iv);
                        setNewTime(iv.scheduledAt ? iv.scheduledAt.slice(0, 16) : "");
                        setNewMeetingLink(iv.meetingLink || "");
                      }}
                    >
                      <RefreshCw size={13} className="me-1" />
                      Reschedule
                    </button>
                    <button
                      className="btn btn-sm btn-outline-success rounded-pill"
                      onClick={() => setFeedbackInterviewId(String(iv.id))}
                    >
                      Feedback
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Submit Feedback */}
        <form onSubmit={handleFeedback} className="glass-panel">
          <h2 className="h5 fw-bold mb-3">Submit Interview Feedback</h2>
          <div className="row g-2 align-items-center">
            <div className="col-md-2">
              <input type="number" className="form-control" required placeholder="Interview ID" value={feedbackInterviewId} onChange={(e) => setFeedbackInterviewId(e.target.value)} />
            </div>
            <div className="col-md-2">
              <input type="number" className="form-control" min={1} max={5} value={overallRating} onChange={(e) => setOverallRating(Number(e.target.value))} placeholder="Rating (1-5)" />
            </div>
            <div className="col-md-3">
              <select className="form-select" value={recommendation} onChange={(e) => setRecommendation(e.target.value as any)}>
                <option value="STRONG_HIRE">STRONG_HIRE</option>
                <option value="HIRE">HIRE</option>
                <option value="LEAN_REJECT">LEAN_REJECT</option>
                <option value="REJECT">REJECT</option>
              </select>
            </div>
            <div className="col-md-3">
              <input className="form-control" placeholder="Comments" value={feedbackComments} onChange={(e) => setFeedbackComments(e.target.value)} />
            </div>
            <div className="col-md-2">
              <button type="submit" className="btn-apply">Submit</button>
            </div>
          </div>
        </form>

        {/* Reschedule Modal */}
        {rescheduleTarget && (
          <div className="modal-backdrop-glass" onClick={() => setRescheduleTarget(null)}>
            <motion.div
              className="eligibility-modal"
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              onClick={(e) => e.stopPropagation()}
            >
              <div className="d-flex justify-content-between align-items-center mb-3">
                <h4 className="fw-bold mb-0">Reschedule Interview #{rescheduleTarget.id}</h4>
                <button className="btn btn-sm btn-light rounded-circle" onClick={() => setRescheduleTarget(null)}>
                  <X size={18} />
                </button>
              </div>
              <form onSubmit={handleReschedule} className="d-flex flex-column gap-3">
                <div>
                  <label className="form-label small fw-semibold">New Date &amp; Time *</label>
                  <input type="datetime-local" className="form-control" required value={newTime} onChange={(e) => setNewTime(e.target.value)} />
                </div>
                <div>
                  <label className="form-label small fw-semibold">Meeting Link</label>
                  <input className="form-control" value={newMeetingLink} onChange={(e) => setNewMeetingLink(e.target.value)} />
                </div>
                <button type="submit" className="btn-apply">Confirm Reschedule</button>
              </form>
            </motion.div>
          </div>
        )}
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
          <h1>Scheduled Interviews</h1>
          <p>Your upcoming recruitment rounds, interviewers, and meeting links.</p>
        </div>
      </div>

      <div className="glass-panel">
        {loading ? (
          <p className="text-muted mb-0">Loading interviews...</p>
        ) : interviews.length === 0 ? (
          <div className="text-center py-4">
            <CalendarCheck size={32} color="#94a3b8" className="mb-2" />
            <p className="text-muted mb-0">No interviews scheduled yet.</p>
          </div>
        ) : (
          <div className="d-flex flex-column gap-3">
            {interviews.map((iv) => (
              <div key={iv.id} className="job-mini-card flex-wrap">
                <div>
                  <div className="job-company-tag">{iv.companyName}</div>
                  <div className="job-mini-title">
                    {iv.jobTitle} — {iv.roundName} ({iv.roundType})
                  </div>
                  <div className="job-meta-row mt-1">
                    <span className="job-meta-item">
                      <CalendarCheck size={14} />
                      {new Date(iv.scheduledAt).toLocaleString()}
                    </span>
                    <span className="job-meta-item">
                      <UserCheck size={14} />
                      {iv.interviewerName}
                    </span>
                    {iv.venue && (
                      <span className="job-meta-item">
                        <MapPin size={14} />
                        {iv.venue}
                      </span>
                    )}
                  </div>
                </div>

                <div className="d-flex align-items-center gap-2">
                  <span className="ctc-pill">{iv.status}</span>
                  {iv.meetingLink && (
                    <a
                      href={iv.meetingLink}
                      target="_blank"
                      rel="noreferrer"
                      className="btn-apply text-decoration-none d-inline-flex align-items-center gap-1 px-3 py-2"
                      style={{ flex: "unset" }}
                    >
                      <Video size={14} />
                      Join
                      <ExternalLink size={12} />
                    </a>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </motion.div>
  );
}

export default Interviews;
