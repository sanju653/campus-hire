import { useEffect, useState } from "react";
import { motion } from "framer-motion";
import {
  Bookmark,
  Briefcase,
  Calendar,
  CheckCircle2,
  Edit3,
  MapPin,
  Plus,
  Search,
  ShieldCheck,
  Sparkles,
  Trash2,
  X,
  XCircle,
} from "lucide-react";
import toast from "react-hot-toast";
import useAuthStore from "../store/authStore";
import {
  checkEligibility,
  createJob,
  getAllJobs,
  getBookmarkedJobIds,
  getJobRecommendations,
  getJobsByCompany,
  getPublishedJobs,
  getRecruiterByUserId,
  getVerifiedCompanies,
  toggleJobBookmark,
  updateJob,
  updateJobStatus,
  type Job,
  type JobRecommendation,
  type VerifiedCompany,
} from "../services/jobService";
import { getStudentByUserId } from "../services/studentService";
import {
  type Batch,
  type Department,
  getBatches,
  getDepartments,
} from "../services/masterService";
import {
  applyForJob,
  bulkUpdateApplicationStatus,
  getJobApplicants,
  getStudentApplications,
  updateApplicationStatus,
  type JobApplicant,
} from "../services/applicationService";
import "../styles/jobs.css";

interface CriterionResult {
  criterionName: string;
  requirement: string;
  actualValue: string;
  passed: boolean;
  message: string;
}

interface EligibilityResult {
  studentId: number;
  jobId: number;
  jobTitle: string;
  companyName: string;
  eligible?: boolean;
  isEligible?: boolean;
  criteria: CriterionResult[];
}

function Jobs() {
  const user = useAuthStore((state) => state.user);
  const role = user?.role || "STUDENT";
  const isStaff = role === "RECRUITER" || role === "TPO_ADMIN" || role === "ADMIN";

  const [jobs, setJobs] = useState<Job[]>([]);
  const [studentId, setStudentId] = useState<number | null>(null);
  const [appliedJobIds, setAppliedJobIds] = useState<number[]>([]);
  const [bookmarkedIds, setBookmarkedIds] = useState<number[]>([]);
  const [savedOnly, setSavedOnly] = useState(false);

  const [searchTerm, setSearchTerm] = useState("");
  const [workModeFilter, setWorkModeFilter] = useState("ALL");
  const [sortByMatch, setSortByMatch] = useState(true);
  const [recommendationsMap, setRecommendationsMap] = useState<
    Record<number, JobRecommendation>
  >({});
  const [loading, setLoading] = useState(true);

  // Eligibility Modal State
  const [selectedEligibility, setSelectedEligibility] =
    useState<EligibilityResult | null>(null);
  const [checkingJobId, setCheckingJobId] = useState<number | null>(null);
  const [applyingJobId, setApplyingJobId] = useState<number | null>(null);

  // Post / Edit Job Modal State (Recruiter / TPO)
  const [showPostModal, setShowPostModal] = useState(false);
  const [editingJobId, setEditingJobId] = useState<number | null>(null);
  const [companies, setCompanies] = useState<VerifiedCompany[]>([]);
  const [masterDepts, setMasterDepts] = useState<Department[]>([]);
  const [masterBatches, setMasterBatches] = useState<Batch[]>([]);
  const [recruiterId, setRecruiterId] = useState<number | undefined>(undefined);
  const [posting, setPosting] = useState(false);

  const [companyId, setCompanyId] = useState<number | "">("");
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [jobType, setJobType] = useState<"FULL_TIME" | "INTERNSHIP" | "PPO">("FULL_TIME");
  const [workMode, setWorkMode] = useState<"ON_SITE" | "HYBRID" | "REMOTE">("ON_SITE");
  const [location, setLocation] = useState("");
  const [ctc, setCtc] = useState(8.0);
  const [deadline, setDeadline] = useState("");
  const [minCgpa, setMinCgpa] = useState(6.5);
  const [maxActiveBacklogs, setMaxActiveBacklogs] = useState(0);
  const [eligibleDepartments, setEligibleDepartments] = useState("CSE,IT,BCA");
  const [eligibleBatchYear, setEligibleBatchYear] = useState(2026);
  const [skillsInput, setSkillsInput] = useState("Java, Spring Boot, React, MySQL");

  // Applicants Modal State (Recruiter / TPO)
  const [applicantsJob, setApplicantsJob] = useState<Job | null>(null);
  const [applicants, setApplicants] = useState<JobApplicant[]>([]);
  const [loadingApplicants, setLoadingApplicants] = useState(false);
  const [applicantSearch, setApplicantSearch] = useState("");
  const [applicantMinCgpa, setApplicantMinCgpa] = useState("");
  const [applicantStatusFilter, setApplicantStatusFilter] = useState("ALL");
  const [selectedAppIds, setSelectedAppIds] = useState<number[]>([]);

  const loadJobsData = async () => {
    if (!user) return;
    setLoading(true);
    try {
      if (role === "STUDENT") {
        const jobsList = await getPublishedJobs();
        setJobs(jobsList);

        try {
          const student = await getStudentByUserId(user.userId);
          setStudentId(student.id);

          const [apps, recs, bookmarks] = await Promise.all([
            getStudentApplications(student.id),
            getJobRecommendations(student.id).catch(() => []),
            getBookmarkedJobIds(student.id).catch(() => []),
          ]);
          setAppliedJobIds(apps.map((a) => a.jobId));
          setBookmarkedIds(bookmarks);

          const recMap: Record<number, JobRecommendation> = {};
          recs.forEach((r) => {
            recMap[r.jobId] = r;
          });
          setRecommendationsMap(recMap);
        } catch {
          // Student profile not created yet
        }
      } else if (role === "RECRUITER") {
        const [verifiedList, recProfile, depts, batches] = await Promise.all([
          getVerifiedCompanies().catch(() => []),
          getRecruiterByUserId(user.userId).catch(() => null),
          getDepartments().catch(() => []),
          getBatches().catch(() => []),
        ]);
        setCompanies(verifiedList);
        setMasterDepts(depts);
        setMasterBatches(batches);
        if (recProfile) {
          setRecruiterId(recProfile.id);
          setCompanyId(recProfile.companyId);
          // BR-08: Recruiter only sees their own company's jobs
          const companyJobs = await getJobsByCompany(recProfile.companyId);
          setJobs(companyJobs);
        } else {
          if (verifiedList.length > 0) setCompanyId(verifiedList[0].id);
          setJobs(await getAllJobs());
        }
      } else {
        const [allJobs, verifiedList, depts, batches] = await Promise.all([
          getAllJobs(),
          getVerifiedCompanies().catch(() => []),
          getDepartments().catch(() => []),
          getBatches().catch(() => []),
        ]);
        setJobs(allJobs);
        setCompanies(verifiedList);
        setMasterDepts(depts);
        setMasterBatches(batches);
        if (verifiedList.length > 0) setCompanyId(verifiedList[0].id);
      }
    } catch {
      toast.error("Failed to load jobs");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadJobsData();
  }, [user, role]);

  const handleToggleBookmark = async (jobId: number) => {
    if (!studentId) {
      toast.error("Please complete your Student Profile first!");
      return;
    }
    try {
      const isNowSaved = await toggleJobBookmark(jobId, studentId);
      setBookmarkedIds((prev) =>
        isNowSaved ? [...prev, jobId] : prev.filter((id) => id !== jobId)
      );
      toast.success(isNowSaved ? "Job saved to bookmarks" : "Bookmark removed");
    } catch {
      toast.error("Could not update bookmark");
    }
  };

  const handleCheckEligibility = async (jobId: number) => {
    if (!studentId) {
      toast.error("Please complete your Student Profile first!");
      return;
    }
    setCheckingJobId(jobId);
    try {
      const result = await checkEligibility(jobId, studentId);
      setSelectedEligibility(result);
    } catch (error: any) {
      toast.error(error.response?.data?.message || "Could not check eligibility");
    } finally {
      setCheckingJobId(null);
    }
  };

  const handleApply = async (jobId: number) => {
    if (!studentId) {
      toast.error("Please complete your Student Profile first!");
      return;
    }
    setApplyingJobId(jobId);
    try {
      await applyForJob(jobId, studentId);
      setAppliedJobIds((prev) => [...prev, jobId]);
      setSelectedEligibility(null);
      toast.success("Application submitted successfully!");
    } catch (error: any) {
      toast.error(error.response?.data?.message || "Failed to submit application");
    } finally {
      setApplyingJobId(null);
    }
  };

  const openCreateModal = () => {
    setEditingJobId(null);
    setTitle("");
    setDescription("");
    setLocation("");
    setCtc(8.0);
    setDeadline("");
    setMinCgpa(6.5);
    setMaxActiveBacklogs(0);
    setEligibleDepartments("CSE,IT,BCA");
    setEligibleBatchYear(2026);
    setSkillsInput("Java, Spring Boot, React, MySQL");
    setShowPostModal(true);
  };

  const openEditModal = (job: Job) => {
    setEditingJobId(job.id);
    setTitle(job.title);
    setDescription((job as any).description || "");
    setJobType((job.jobType as any) || "FULL_TIME");
    setWorkMode((job.workMode as any) || "ON_SITE");
    setLocation(job.location || "");
    setCtc(job.ctc || 8.0);
    setDeadline(job.deadline ? job.deadline.slice(0, 16) : "");
    setMinCgpa(job.minCgpa ?? 6.5);
    setMaxActiveBacklogs(job.maxActiveBacklogs ?? 0);
    setEligibleDepartments(job.eligibleDepartments || "");
    setEligibleBatchYear(job.eligibleBatchYear ?? 2026);
    setSkillsInput(job.skills?.map((s) => s.skillName).join(", ") || "");
    setShowPostModal(true);
  };

  const handlePostOrUpdateJob = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!companyId) {
      toast.error("Select a verified company first!");
      return;
    }
    if (!deadline) {
      toast.error("Please select a future application deadline!");
      return;
    }

    setPosting(true);
    try {
      const skills = skillsInput
        .split(",")
        .map((s) => s.trim())
        .filter(Boolean)
        .map((skillName) => ({ skillName, isRequired: true }));

      const payload = {
        companyId: Number(companyId),
        recruiterId,
        title: title.trim(),
        description: description.trim() || `${title.trim()} role`,
        jobType,
        workMode,
        location: location.trim() || "Bengaluru",
        ctc: Number(ctc),
        deadline: deadline.length === 16 ? `${deadline}:00` : deadline,
        minCgpa: Number(minCgpa),
        maxActiveBacklogs: Number(maxActiveBacklogs),
        eligibleDepartments: eligibleDepartments.trim(),
        eligibleBatchYear: Number(eligibleBatchYear),
        skills,
      };

      if (editingJobId) {
        await updateJob(editingJobId, payload);
        toast.success("Job updated successfully!");
      } else {
        await createJob(payload);
        toast.success("Job posted & published!");
      }

      setShowPostModal(false);
      setEditingJobId(null);
      loadJobsData();
    } catch (error: any) {
      toast.error(error.response?.data?.message || "Failed to save job");
    } finally {
      setPosting(false);
    }
  };

  const handleStatusChange = async (
    jobId: number,
    status: "PUBLISHED" | "CLOSED" | "ARCHIVED"
  ) => {
    try {
      await updateJobStatus(jobId, status);
      toast.success(`Job marked as ${status}`);
      loadJobsData();
    } catch (error: any) {
      toast.error(error.response?.data?.message || "Failed to update job status");
    }
  };

  const handleOpenApplicants = async (job: Job) => {
    setApplicantsJob(job);
    setSelectedAppIds([]);
    setApplicantSearch("");
    setApplicantMinCgpa("");
    setApplicantStatusFilter("ALL");
    setLoadingApplicants(true);
    try {
      const data = await getJobApplicants(job.id);
      setApplicants(data);
    } catch {
      toast.error("Failed to load applicants");
    } finally {
      setLoadingApplicants(false);
    }
  };

  const handleApplicantStatus = async (applicationId: number, status: string) => {
    if (!applicantsJob) return;
    try {
      await updateApplicationStatus(applicationId, status);
      toast.success(`Applicant marked ${status}`);
      setApplicants(await getJobApplicants(applicantsJob.id));
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to update status");
    }
  };

  const handleBulkStatus = async (status: string) => {
    if (!applicantsJob || selectedAppIds.length === 0) return;
    try {
      await bulkUpdateApplicationStatus(selectedAppIds, status);
      toast.success(`${selectedAppIds.length} applicants marked ${status}`);
      setSelectedAppIds([]);
      setApplicants(await getJobApplicants(applicantsJob.id));
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Bulk update failed");
    }
  };

  const filteredJobs = jobs
    .filter((job) => {
      const matchesSearch =
        job.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
        job.companyName.toLowerCase().includes(searchTerm.toLowerCase());

      const matchesMode =
        workModeFilter === "ALL" || job.workMode === workModeFilter;

      const matchesBookmark = !savedOnly || bookmarkedIds.includes(job.id);

      return matchesSearch && matchesMode && matchesBookmark;
    })
    .sort((a, b) => {
      if (role !== "STUDENT" || !sortByMatch) return 0;
      const scoreA = recommendationsMap[a.id]?.matchScore ?? -1;
      const scoreB = recommendationsMap[b.id]?.matchScore ?? -1;
      return scoreB - scoreA;
    });

  const filteredApplicants = applicants.filter((app) => {
    const matchesSearch =
      app.studentName.toLowerCase().includes(applicantSearch.toLowerCase()) ||
      (app.rollNumber || "").toLowerCase().includes(applicantSearch.toLowerCase()) ||
      (app.department || "").toLowerCase().includes(applicantSearch.toLowerCase());

    const matchesCgpa =
      !applicantMinCgpa || (app.cgpa ?? 0) >= Number(applicantMinCgpa);

    const matchesStatus =
      applicantStatusFilter === "ALL" || app.status === applicantStatusFilter;

    return matchesSearch && matchesCgpa && matchesStatus;
  });

  const modalEligible = selectedEligibility
    ? selectedEligibility.eligible ?? selectedEligibility.isEligible ?? false
    : false;

  return (
    <motion.div
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.35 }}
    >
      <div className="jobs-header">
        <div>
          <h1>Campus Jobs Feed</h1>
          <p>
            {role === "STUDENT"
              ? "Check your 7-point eligibility, bookmark roles, and apply in one click."
              : "Post new openings, edit criteria, and shortlist applicants."}
          </p>
        </div>

        {isStaff && (
          <button className="dashboard-cta-btn" onClick={openCreateModal}>
            <Plus size={16} />
            <span>Post New Job</span>
          </button>
        )}
      </div>

      {/* Search & Filters */}
      <div className="jobs-toolbar">
        <div className="jobs-search-box">
          <Search size={16} color="#64748b" />
          <input
            type="text"
            placeholder="Search by role or company..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
        </div>

        <div className="filter-pills">
          {["ALL", "ON_SITE", "HYBRID", "REMOTE"].map((mode) => (
            <button
              key={mode}
              className={`filter-pill ${workModeFilter === mode ? "active" : ""}`}
              onClick={() => setWorkModeFilter(mode)}
            >
              {mode.replace("_", " ")}
            </button>
          ))}

          {role === "STUDENT" && (
            <button
              className={`filter-pill ${savedOnly ? "active" : ""}`}
              onClick={() => setSavedOnly(!savedOnly)}
            >
              <Bookmark size={13} className="me-1" />
              Saved ({bookmarkedIds.length})
            </button>
          )}

          {role === "STUDENT" && Object.keys(recommendationsMap).length > 0 && (
            <button
              className={`filter-pill ${sortByMatch ? "active" : ""}`}
              onClick={() => setSortByMatch(!sortByMatch)}
            >
              <Sparkles size={13} className="me-1" />
              Best Match First
            </button>
          )}
        </div>
      </div>

      {/* Jobs Grid */}
      {loading ? (
        <p className="text-muted">Loading jobs...</p>
      ) : filteredJobs.length === 0 ? (
        <div className="glass-panel text-center py-5">
          <p className="text-muted mb-0">No matching jobs found.</p>
        </div>
      ) : (
        <div className="jobs-grid">
          {filteredJobs.map((job) => {
            const isApplied = appliedJobIds.includes(job.id);
            const isSaved = bookmarkedIds.includes(job.id);
            return (
              <div key={job.id} className="job-glass-card">
                <div>
                  <div className="job-card-top">
                    <div>
                      <div className="job-company-tag">{job.companyName}</div>
                      <h3 className="job-card-title">{job.title}</h3>
                    </div>
                    <div className="d-flex flex-column align-items-end gap-1">
                      <div className="d-flex align-items-center gap-2">
                        {role === "STUDENT" && (
                          <button
                            className="btn btn-sm btn-light rounded-circle"
                            onClick={() => handleToggleBookmark(job.id)}
                            title={isSaved ? "Remove bookmark" : "Save job"}
                          >
                            <Bookmark
                              size={15}
                              color={isSaved ? "#7c3aed" : "#64748b"}
                              fill={isSaved ? "#7c3aed" : "none"}
                            />
                          </button>
                        )}
                        <span className="ctc-pill">₹{job.ctc} LPA</span>
                      </div>
                      {role === "STUDENT" && recommendationsMap[job.id] && (
                        <span
                          className="ctc-pill"
                          style={{
                            background:
                              recommendationsMap[job.id].matchScore >= 75
                                ? "rgba(16, 185, 129, 0.14)"
                                : recommendationsMap[job.id].matchScore >= 50
                                ? "rgba(245, 158, 11, 0.14)"
                                : "rgba(100, 116, 139, 0.14)",
                            color:
                              recommendationsMap[job.id].matchScore >= 75
                                ? "#059669"
                                : recommendationsMap[job.id].matchScore >= 50
                                ? "#d97706"
                                : "#475569",
                          }}
                        >
                          <Sparkles size={11} className="me-1" />
                          {recommendationsMap[job.id].matchScore}% Match
                        </span>
                      )}
                      {isStaff && (
                        <small className="badge rounded-pill bg-secondary-subtle text-secondary">
                          {job.status}
                        </small>
                      )}
                    </div>
                  </div>

                  <div className="job-meta-row">
                    <span className="job-meta-item">
                      <MapPin size={14} />
                      {job.location} ({job.workMode})
                    </span>
                    <span className="job-meta-item">
                      <Briefcase size={14} />
                      {job.jobType}
                    </span>
                    <span className="job-meta-item">
                      <Calendar size={14} />
                      Due {new Date(job.deadline).toLocaleDateString()}
                    </span>
                  </div>

                  {job.skills && job.skills.length > 0 && (
                    <div className="skill-tags">
                      {job.skills.slice(0, 5).map((s, idx) => (
                        <span key={idx} className="skill-tag">
                          {s.skillName}
                        </span>
                      ))}
                    </div>
                  )}

                  {role === "STUDENT" &&
                    recommendationsMap[job.id]?.missingSkills?.length > 0 && (
                      <div className="small text-muted mt-2">
                        Missing:{" "}
                        <span className="text-danger fw-medium">
                          {recommendationsMap[job.id].missingSkills.join(", ")}
                        </span>
                      </div>
                    )}
                </div>

                {role === "STUDENT" ? (
                  <div className="job-card-actions">
                    <button
                      className="btn-eligibility"
                      disabled={checkingJobId === job.id}
                      onClick={() => handleCheckEligibility(job.id)}
                    >
                      {checkingJobId === job.id ? "Checking..." : "Check Eligibility"}
                    </button>

                    <button
                      className="btn-apply"
                      disabled={isApplied || applyingJobId === job.id}
                      onClick={() => handleApply(job.id)}
                    >
                      {isApplied
                        ? "Applied ✓"
                        : applyingJobId === job.id
                        ? "Applying..."
                        : "Apply Now"}
                    </button>
                  </div>
                ) : (
                  <div className="job-card-actions flex-wrap">
                    <button
                      className="btn-eligibility"
                      onClick={() => handleOpenApplicants(job)}
                    >
                      Applicants
                    </button>
                    <button
                      className="btn-eligibility"
                      onClick={() => openEditModal(job)}
                    >
                      <Edit3 size={13} className="me-1" />
                      Edit
                    </button>
                    {job.status !== "CLOSED" ? (
                      <button
                        className="btn-eligibility text-danger border-danger-subtle"
                        onClick={() => handleStatusChange(job.id, "CLOSED")}
                      >
                        <Trash2 size={14} className="me-1" />
                        Close
                      </button>
                    ) : (
                      <button
                        className="btn-apply"
                        onClick={() => handleStatusChange(job.id, "PUBLISHED")}
                      >
                        Re-Publish
                      </button>
                    )}
                  </div>
                )}
              </div>
            );
          })}
        </div>
      )}

      {/* Post / Edit Job Modal */}
      {showPostModal && (
        <div
          className="modal-backdrop-glass"
          onClick={() => setShowPostModal(false)}
        >
          <motion.div
            className="eligibility-modal"
            style={{ maxWidth: "660px" }}
            initial={{ opacity: 0, scale: 0.95 }}
            animate={{ opacity: 1, scale: 1 }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h4 className="fw-bold mb-0">
                {editingJobId ? "Edit Job Posting" : "Post New Job"}
              </h4>
              <button
                className="btn btn-sm btn-light rounded-circle"
                onClick={() => setShowPostModal(false)}
              >
                <X size={18} />
              </button>
            </div>

            <form onSubmit={handlePostOrUpdateJob} className="row g-3">
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Verified Company *</label>
                <select
                  className="form-select"
                  required
                  disabled={!!editingJobId}
                  value={companyId}
                  onChange={(e) => setCompanyId(Number(e.target.value))}
                >
                  {companies.length === 0 && (
                    <option value="">No verified companies found</option>
                  )}
                  {companies.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.name}
                    </option>
                  ))}
                </select>
              </div>

              <div className="col-md-6">
                <label className="form-label small fw-semibold">Job Title *</label>
                <input
                  className="form-control"
                  required
                  placeholder="e.g. Software Engineer"
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                />
              </div>

              <div className="col-12">
                <label className="form-label small fw-semibold">Description *</label>
                <textarea
                  className="form-control"
                  rows={2}
                  required
                  placeholder="Role overview & responsibilities..."
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                />
              </div>

              <div className="col-md-4">
                <label className="form-label small fw-semibold">Job Type</label>
                <select
                  className="form-select"
                  value={jobType}
                  onChange={(e) => setJobType(e.target.value as any)}
                >
                  <option value="FULL_TIME">FULL_TIME</option>
                  <option value="INTERNSHIP">INTERNSHIP</option>
                  <option value="PPO">PPO</option>
                </select>
              </div>

              <div className="col-md-4">
                <label className="form-label small fw-semibold">Work Mode</label>
                <select
                  className="form-select"
                  value={workMode}
                  onChange={(e) => setWorkMode(e.target.value as any)}
                >
                  <option value="ON_SITE">ON_SITE</option>
                  <option value="HYBRID">HYBRID</option>
                  <option value="REMOTE">REMOTE</option>
                </select>
              </div>

              <div className="col-md-4">
                <label className="form-label small fw-semibold">CTC (LPA)</label>
                <input
                  type="number"
                  step="0.5"
                  className="form-control"
                  value={ctc}
                  onChange={(e) => setCtc(Number(e.target.value))}
                />
              </div>

              <div className="col-md-6">
                <label className="form-label small fw-semibold">Location</label>
                <input
                  className="form-control"
                  placeholder="Bengaluru / Remote"
                  value={location}
                  onChange={(e) => setLocation(e.target.value)}
                />
              </div>

              <div className="col-md-6">
                <label className="form-label small fw-semibold">Deadline *</label>
                <input
                  type="datetime-local"
                  className="form-control"
                  required
                  value={deadline}
                  onChange={(e) => setDeadline(e.target.value)}
                />
              </div>

              <div className="col-md-3">
                <label className="form-label small fw-semibold">Min CGPA</label>
                <input
                  type="number"
                  step="0.1"
                  className="form-control"
                  value={minCgpa}
                  onChange={(e) => setMinCgpa(Number(e.target.value))}
                />
              </div>

              <div className="col-md-3">
                <label className="form-label small fw-semibold">Max Backlogs</label>
                <input
                  type="number"
                  className="form-control"
                  value={maxActiveBacklogs}
                  onChange={(e) => setMaxActiveBacklogs(Number(e.target.value))}
                />
              </div>

              <div className="col-md-3">
                <label className="form-label small fw-semibold">Batch Year</label>
                {masterBatches.length > 0 ? (
                  <select
                    className="form-select"
                    value={eligibleBatchYear}
                    onChange={(e) => setEligibleBatchYear(Number(e.target.value))}
                  >
                    {masterBatches.map((b) => (
                      <option key={b.id} value={b.graduationYear}>
                        {b.graduationYear}
                      </option>
                    ))}
                  </select>
                ) : (
                  <input
                    type="number"
                    className="form-control"
                    value={eligibleBatchYear}
                    onChange={(e) => setEligibleBatchYear(Number(e.target.value))}
                  />
                )}
              </div>

              <div className="col-md-3">
                <label className="form-label small fw-semibold">Departments</label>
                <input
                  className="form-control"
                  value={eligibleDepartments}
                  onChange={(e) => setEligibleDepartments(e.target.value)}
                  placeholder="CSE,IT,BCA"
                />
                {masterDepts.length > 0 && (
                  <div className="d-flex flex-wrap gap-1 mt-1">
                    {masterDepts.map((d) => {
                      const active = eligibleDepartments
                        .split(",")
                        .map((x) => x.trim().toUpperCase())
                        .includes(d.name.toUpperCase());
                      return (
                        <button
                          key={d.id}
                          type="button"
                          className={`badge border-0 ${active ? "bg-primary text-white" : "bg-light text-dark"}`}
                          style={{ cursor: "pointer", fontSize: "10.5px" }}
                          onClick={() => {
                            const current = eligibleDepartments
                              .split(",")
                              .map((x) => x.trim())
                              .filter(Boolean);
                            const next = active
                              ? current.filter((x) => x.toUpperCase() !== d.name.toUpperCase())
                              : [...current, d.name];
                            setEligibleDepartments(next.join(","));
                          }}
                        >
                          {d.name}
                        </button>
                      );
                    })}
                  </div>
                )}
              </div>

              <div className="col-12">
                <label className="form-label small fw-semibold">
                  Required Skills (comma separated)
                </label>
                <input
                  className="form-control"
                  value={skillsInput}
                  onChange={(e) => setSkillsInput(e.target.value)}
                />
              </div>

              <div className="col-12 d-flex justify-content-end gap-2 mt-2">
                <button
                  type="button"
                  className="btn btn-light rounded-pill px-4"
                  onClick={() => setShowPostModal(false)}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn-apply px-4"
                  style={{ flex: "unset" }}
                  disabled={posting}
                >
                  {posting ? "Saving..." : editingJobId ? "Save Changes" : "Publish Job"}
                </button>
              </div>
            </form>
          </motion.div>
        </div>
      )}

      {/* Applicants Modal with Search, Filters & Bulk Shortlist/Reject */}
      {applicantsJob && (
        <div
          className="modal-backdrop-glass"
          onClick={() => setApplicantsJob(null)}
        >
          <motion.div
            className="eligibility-modal"
            style={{ maxWidth: "740px" }}
            initial={{ opacity: 0, scale: 0.95 }}
            animate={{ opacity: 1, scale: 1 }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="d-flex justify-content-between align-items-center mb-3">
              <div>
                <h4 className="fw-bold mb-0">{applicantsJob.title} — Applicants</h4>
                <small className="text-muted">{applicantsJob.companyName}</small>
              </div>
              <button
                className="btn btn-sm btn-light rounded-circle"
                onClick={() => setApplicantsJob(null)}
              >
                <X size={18} />
              </button>
            </div>

            {/* Search & Filter Row */}
            <div className="row g-2 mb-3">
              <div className="col-md-5">
                <input
                  className="form-control form-control-sm"
                  placeholder="Search name, roll #, branch..."
                  value={applicantSearch}
                  onChange={(e) => setApplicantSearch(e.target.value)}
                />
              </div>
              <div className="col-md-3">
                <input
                  type="number"
                  step="0.1"
                  className="form-control form-control-sm"
                  placeholder="Min CGPA"
                  value={applicantMinCgpa}
                  onChange={(e) => setApplicantMinCgpa(e.target.value)}
                />
              </div>
              <div className="col-md-4">
                <select
                  className="form-select form-select-sm"
                  value={applicantStatusFilter}
                  onChange={(e) => setApplicantStatusFilter(e.target.value)}
                >
                  <option value="ALL">All Statuses</option>
                  <option value="APPLIED">APPLIED</option>
                  <option value="SHORTLISTED">SHORTLISTED</option>
                  <option value="INTERVIEW_SCHEDULED">INTERVIEW_SCHEDULED</option>
                  <option value="REJECTED">REJECTED</option>
                  <option value="WITHDRAWN">WITHDRAWN</option>
                </select>
              </div>
            </div>

            {/* Bulk Action Bar */}
            {selectedAppIds.length > 0 && (
              <div className="d-flex align-items-center justify-content-between p-2 mb-3 rounded-3 bg-primary-subtle">
                <span className="small fw-semibold">
                  {selectedAppIds.length} selected
                </span>
                <div className="d-flex gap-2">
                  <button
                    className="btn btn-sm btn-success rounded-pill px-3"
                    onClick={() => handleBulkStatus("SHORTLISTED")}
                  >
                    Bulk Shortlist
                  </button>
                  <button
                    className="btn btn-sm btn-danger rounded-pill px-3"
                    onClick={() => handleBulkStatus("REJECTED")}
                  >
                    Bulk Reject
                  </button>
                </div>
              </div>
            )}

            {loadingApplicants ? (
              <p className="text-muted">Loading applicants...</p>
            ) : filteredApplicants.length === 0 ? (
              <p className="text-muted mb-0">No matching applicants found.</p>
            ) : (
              <div className="d-flex flex-column gap-2">
                {filteredApplicants.map((app) => {
                  const checked = selectedAppIds.includes(app.id);
                  return (
                    <div key={app.id} className="job-mini-card flex-wrap mb-0">
                      <div className="d-flex align-items-center gap-2">
                        <input
                          type="checkbox"
                          className="form-check-input mt-0"
                          checked={checked}
                          onChange={(e) =>
                            setSelectedAppIds((prev) =>
                              e.target.checked
                                ? [...prev, app.id]
                                : prev.filter((id) => id !== app.id)
                            )
                          }
                        />
                        <div>
                          <div className="job-mini-title">
                            {app.studentName} {app.rollNumber ? `(${app.rollNumber})` : ""}
                          </div>
                          <div className="job-mini-meta">
                            {app.department || "Student"} {app.cgpa ? `• CGPA: ${app.cgpa}` : ""} • Status:{" "}
                            <strong>{app.status}</strong>
                          </div>
                        </div>
                      </div>
                      <div className="d-flex gap-2">
                        <button
                          className="btn btn-sm btn-outline-success rounded-pill"
                          onClick={() => handleApplicantStatus(app.id, "SHORTLISTED")}
                        >
                          Shortlist
                        </button>
                        <button
                          className="btn btn-sm btn-outline-danger rounded-pill"
                          onClick={() => handleApplicantStatus(app.id, "REJECTED")}
                        >
                          Reject
                        </button>
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </motion.div>
        </div>
      )}

      {/* 7-Point Eligibility Modal */}
      {selectedEligibility && (
        <div
          className="modal-backdrop-glass"
          onClick={() => setSelectedEligibility(null)}
        >
          <motion.div
            className="eligibility-modal"
            initial={{ opacity: 0, scale: 0.95 }}
            animate={{ opacity: 1, scale: 1 }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="d-flex justify-content-between align-items-start mb-3">
              <div>
                <span className="badge rounded-pill bg-primary-subtle text-primary mb-2">
                  <ShieldCheck size={13} className="me-1" />
                  7-Point Eligibility Check
                </span>
                <h4 className="fw-bold mb-0">{selectedEligibility.jobTitle}</h4>
                <small className="text-muted">{selectedEligibility.companyName}</small>
              </div>
              <button
                className="btn btn-sm btn-light rounded-circle"
                onClick={() => setSelectedEligibility(null)}
              >
                <X size={18} />
              </button>
            </div>

            <div
              className={`alert ${
                modalEligible ? "alert-success" : "alert-danger"
              } d-flex align-items-center gap-2 py-2 rounded-3`}
            >
              {modalEligible ? <CheckCircle2 size={18} /> : <XCircle size={18} />}
              <strong>
                {modalEligible
                  ? "You are eligible to apply for this role!"
                  : "You do not meet all criteria for this role."}
              </strong>
            </div>

            <div className="mt-3">
              {selectedEligibility.criteria.length === 0 ? (
                <p className="text-muted">No strict academic cutoffs set for this job.</p>
              ) : (
                selectedEligibility.criteria.map((c, idx) => (
                  <div
                    key={idx}
                    className={`criterion-row ${c.passed ? "passed" : "failed"}`}
                  >
                    <div>
                      <div className="fw-semibold small">{c.criterionName}</div>
                      <small className="text-muted">
                        Required: <strong>{c.requirement}</strong> • Yours:{" "}
                        <strong>{c.actualValue}</strong>
                      </small>
                    </div>
                    {c.passed ? (
                      <CheckCircle2 size={20} color="#059669" />
                    ) : (
                      <XCircle size={20} color="#dc2626" />
                    )}
                  </div>
                ))
              )}
            </div>

            <div className="d-flex justify-content-end gap-2 mt-4">
              <button
                className="btn btn-light rounded-pill px-4"
                onClick={() => setSelectedEligibility(null)}
              >
                Close
              </button>
              {!appliedJobIds.includes(selectedEligibility.jobId) && (
                <button
                  className="btn-apply px-4"
                  style={{ flex: "unset" }}
                  disabled={!modalEligible}
                  onClick={() => handleApply(selectedEligibility.jobId)}
                >
                  Apply Now
                </button>
              )}
            </div>
          </motion.div>
        </div>
      )}
    </motion.div>
  );
}

export default Jobs;
