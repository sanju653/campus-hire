import { useEffect, useState } from "react";
import { motion } from "framer-motion";
import { BookOpen, CheckCircle2, FileSearch, MessageSquare, Sparkles, Target, XCircle } from "lucide-react";
import toast from "react-hot-toast";
import useAuthStore from "../store/authStore";
import { getStudentByUserId } from "../services/studentService";
import { getPublishedJobs, type Job } from "../services/jobService";
import {
  analyzeResume,
  analyzeSkillGap,
  generateInterviewQuestions,
  type InterviewPrep,
  type ResumeAnalysis,
  type SkillGap,
} from "../services/aiService";

type TabType = "ats" | "roadmap" | "interview";

function AiSuite() {
  const user = useAuthStore((state) => state.user);
  const [activeTab, setActiveTab] = useState<TabType>("ats");

  const [studentId, setStudentId] = useState<number | null>(null);
  const [jobs, setJobs] = useState<Job[]>([]);
  const [selectedJobId, setSelectedJobId] = useState<number | "">("");
  const [targetRole, setTargetRole] = useState("Full Stack Java Developer");
  const [loading, setLoading] = useState(false);

  const [atsResult, setAtsResult] = useState<ResumeAnalysis | null>(null);
  const [skillGapResult, setSkillGapResult] = useState<SkillGap | null>(null);
  const [interviewPrep, setInterviewPrep] = useState<InterviewPrep | null>(null);

  useEffect(() => {
    const init = async () => {
      if (!user) return;
      try {
        const [jobsData, studentData] = await Promise.all([
          getPublishedJobs(),
          getStudentByUserId(user.userId).catch(() => null),
        ]);
        setJobs(jobsData);
        if (jobsData.length > 0) setSelectedJobId(jobsData[0].id);
        if (studentData) setStudentId(studentData.id);
      } catch {
        toast.error("Failed to load AI Suite data");
      }
    };
    init();
  }, [user]);

  const handleRunAts = async () => {
    if (!studentId || !selectedJobId) {
      toast.error("Complete your profile & upload a default resume first!");
      return;
    }
    setLoading(true);
    try {
      const data = await analyzeResume(studentId, Number(selectedJobId));
      setAtsResult(data);
      toast.success("ATS Resume Analysis complete!");
    } catch (err: any) {
      toast.error(err.response?.data?.message || "ATS analysis failed");
    } finally {
      setLoading(false);
    }
  };

  const handleRunSkillGap = async () => {
    if (!studentId) {
      toast.error("Please complete your Student Profile first!");
      return;
    }
    setLoading(true);
    try {
      const data = await analyzeSkillGap(studentId, targetRole);
      setSkillGapResult(data);
      toast.success("4-Week Learning Roadmap generated!");
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Skill-gap analysis failed");
    } finally {
      setLoading(false);
    }
  };

  const handleGenerateQuestions = async () => {
    if (!selectedJobId) {
      toast.error("Select a job first!");
      return;
    }
    setLoading(true);
    try {
      const data = await generateInterviewQuestions(Number(selectedJobId));
      setInterviewPrep(data);
      toast.success("Mock interview kit ready!");
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Could not generate questions");
    } finally {
      setLoading(false);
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
          <h1 className="d-flex align-items-center gap-2">
            <Sparkles size={24} color="#7c3aed" />
            AI Career Suite
          </h1>
          <p>Powered by Google Gemini with dynamic heuristic fallback.</p>
        </div>
      </div>

      {/* Tabs */}
      <div className="jobs-toolbar">
        <div className="filter-pills">
          <button
            className={`filter-pill ${activeTab === "ats" ? "active" : ""}`}
            onClick={() => setActiveTab("ats")}
          >
            <FileSearch size={14} className="me-1" />
            ATS Resume Scanner
          </button>
          <button
            className={`filter-pill ${activeTab === "roadmap" ? "active" : ""}`}
            onClick={() => setActiveTab("roadmap")}
          >
            <Target size={14} className="me-1" />
            Skill-Gap &amp; Roadmap
          </button>
          <button
            className={`filter-pill ${activeTab === "interview" ? "active" : ""}`}
            onClick={() => setActiveTab("interview")}
          >
            <MessageSquare size={14} className="me-1" />
            Mock Interview Prep
          </button>
        </div>
      </div>

      {/* TAB 1: ATS Resume Scanner */}
      {activeTab === "ats" && (
        <div className="glass-panel">
          <h2 className="h5 fw-bold mb-3">ATS Resume Scanner</h2>
          <div className="d-flex flex-wrap gap-2 mb-4">
            <select
              className="form-select rounded-pill"
              style={{ maxWidth: "380px" }}
              value={selectedJobId}
              onChange={(e) => setSelectedJobId(Number(e.target.value))}
            >
              {jobs.map((j) => (
                <option key={j.id} value={j.id}>
                  {j.title} — {j.companyName}
                </option>
              ))}
            </select>
            <button
              className="btn-apply px-4"
              style={{ flex: "unset" }}
              disabled={loading}
              onClick={handleRunAts}
            >
              {loading ? "Scanning PDF..." : "Analyze Default Resume"}
            </button>
          </div>

          {atsResult && (
            <div className="d-flex flex-column gap-3">
              <div className="p-3 rounded-4 bg-white border d-flex align-items-center justify-content-between flex-wrap gap-3">
                <div>
                  <div className="text-muted small fw-semibold">ATS MATCH SCORE</div>
                  <div className="display-6 fw-bold text-primary">
                    {atsResult.atsScore}%
                  </div>
                </div>
                <p className="mb-0 text-secondary" style={{ maxWidth: "600px" }}>
                  {atsResult.overallSummary}
                </p>
              </div>

              <div className="row g-3">
                <div className="col-md-6">
                  <div className="p-3 rounded-4 bg-white border h-100">
                    <h6 className="fw-bold text-success d-flex align-items-center gap-1">
                      <CheckCircle2 size={16} /> Detected Skills
                    </h6>
                    <div className="skill-tags">
                      {atsResult.detectedSkills.map((s, i) => (
                        <span key={i} className="skill-tag bg-success-subtle text-success">
                          {s}
                        </span>
                      ))}
                    </div>
                  </div>
                </div>
                <div className="col-md-6">
                  <div className="p-3 rounded-4 bg-white border h-100">
                    <h6 className="fw-bold text-danger d-flex align-items-center gap-1">
                      <XCircle size={16} /> Missing Critical Keywords
                    </h6>
                    <div className="skill-tags">
                      {atsResult.missingCriticalKeywords.map((s, i) => (
                        <span key={i} className="skill-tag bg-danger-subtle text-danger">
                          {s}
                        </span>
                      ))}
                    </div>
                  </div>
                </div>
              </div>

              <div className="p-3 rounded-4 bg-white border">
                <h6 className="fw-bold mb-2">Resume Bullet Suggestions</h6>
                <ul className="mb-0 small text-secondary">
                  {atsResult.bulletPointSuggestions.map((b, i) => (
                    <li key={i} className="mb-1">{b}</li>
                  ))}
                </ul>
              </div>
            </div>
          )}
        </div>
      )}

      {/* TAB 2: Skill-Gap & 4-Week Roadmap */}
      {activeTab === "roadmap" && (
        <div className="glass-panel">
          <h2 className="h5 fw-bold mb-3">Skill-Gap &amp; 4-Week Learning Roadmap</h2>
          <div className="d-flex flex-wrap gap-2 mb-4">
            <input
              type="text"
              className="form-control rounded-pill px-3"
              style={{ maxWidth: "360px" }}
              value={targetRole}
              onChange={(e) => setTargetRole(e.target.value)}
              placeholder="Target Role (e.g. Full Stack Java Developer)"
            />
            <button
              className="btn-apply px-4"
              style={{ flex: "unset" }}
              disabled={loading}
              onClick={handleRunSkillGap}
            >
              {loading ? "Generating..." : "Generate 4-Week Plan"}
            </button>
          </div>

          {skillGapResult && (
            <div className="d-flex flex-column gap-3">
              <div className="p-3 rounded-4 bg-white border d-flex justify-content-between align-items-center">
                <div>
                  <div className="small text-muted">ROLE READINESS</div>
                  <h4 className="fw-bold mb-0">{skillGapResult.targetRole}</h4>
                </div>
                <span className="ctc-pill fs-6">
                  {skillGapResult.matchPercentage}% Match
                </span>
              </div>

              <div className="row g-3">
                {skillGapResult.roadmap.map((w, idx) => (
                  <div key={idx} className="col-md-6">
                    <div className="p-3 rounded-4 bg-white border h-100">
                      <div className="fw-bold text-primary mb-1 d-flex align-items-center gap-1">
                        <BookOpen size={15} /> {w.week}
                      </div>
                      <p className="small text-muted mb-2">{w.goal}</p>
                      <div className="small fw-semibold">Topics:</div>
                      <ul className="small text-secondary mb-2">
                        {w.topicsToLearn.map((t, i) => (
                          <li key={i}>{t}</li>
                        ))}
                      </ul>
                      <div className="small fw-semibold">Project:</div>
                      <div className="small text-success">
                        {w.recommendedProjects.join(", ")}
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      )}

      {/* TAB 3: Mock Interview Prep */}
      {activeTab === "interview" && (
        <div className="glass-panel">
          <h2 className="h5 fw-bold mb-3">AI Mock Interview Generator</h2>
          <div className="d-flex flex-wrap gap-2 mb-4">
            <select
              className="form-select rounded-pill"
              style={{ maxWidth: "380px" }}
              value={selectedJobId}
              onChange={(e) => setSelectedJobId(Number(e.target.value))}
            >
              {jobs.map((j) => (
                <option key={j.id} value={j.id}>
                  {j.title} — {j.companyName}
                </option>
              ))}
            </select>
            <button
              className="btn-apply px-4"
              style={{ flex: "unset" }}
              disabled={loading}
              onClick={handleGenerateQuestions}
            >
              {loading ? "Generating Kit..." : "Generate Questions"}
            </button>
          </div>

          {interviewPrep && (
            <div className="d-flex flex-column gap-4">
              {[
                { title: "Technical Questions", list: interviewPrep.technicalQuestions },
                { title: "Behavioral Questions", list: interviewPrep.behavioralQuestions },
                { title: "Scenario / Design Questions", list: interviewPrep.scenarioQuestions },
              ].map((section) => (
                <div key={section.title}>
                  <h6 className="fw-bold mb-2">{section.title}</h6>
                  <div className="d-flex flex-column gap-2">
                    {section.list.map((q, idx) => (
                      <details
                        key={idx}
                        className="p-3 rounded-4 bg-white border"
                      >
                        <summary className="fw-semibold small" style={{ cursor: "pointer" }}>
                          [{q.difficulty}] {q.question}
                        </summary>
                        <div className="mt-2 pt-2 border-top small text-secondary">
                          <strong>Ideal Answer Points:</strong> {q.idealAnswerPoints}
                        </div>
                      </details>
                    ))}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </motion.div>
  );
}

export default AiSuite;
