import { useEffect, useState } from "react";
import { motion } from "framer-motion";
import {
  Award,
  Briefcase,
  ExternalLink,
  FileUp,
  FolderGit2,
  Link2,
  Plus,
  Save,
  Star,
  Trash2,
  User,
} from "lucide-react";
import toast from "react-hot-toast";
import useAuthStore from "../store/authStore";
import {
  addStudentCertification,
  addStudentExperience,
  addStudentProject,
  addStudentSkill,
  addStudentSocialLink,
  createStudentProfile,
  deleteStudentCertification,
  deleteStudentExperience,
  deleteStudentProject,
  deleteStudentResume,
  deleteStudentSkill,
  deleteStudentSocialLink,
  getResumeFileUrl,
  getStudentFullProfileByUserId,
  setDefaultStudentResume,
  updateStudentProfile,
  uploadStudentResume,
} from "../services/studentService";
import {
  type Batch,
  type College,
  type Department,
  getBatches,
  getColleges,
  getDepartments,
} from "../services/masterService";

function Profile() {
  const user = useAuthStore((state) => state.user);

  const [studentId, setStudentId] = useState<number | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  // Master Data Dropdown Options
  const [colleges, setColleges] = useState<College[]>([]);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [batches, setBatches] = useState<Batch[]>([]);

  // Academic Form
  const [rollNumber, setRollNumber] = useState("");
  const [collegeName, setCollegeName] = useState("");
  const [department, setDepartment] = useState("");
  const [degree, setDegree] = useState("B.Tech");
  const [graduationYear, setGraduationYear] = useState<number | "">(2026);
  const [cgpa, setCgpa] = useState<number | "">(8.0);
  const [tenthPercentage, setTenthPercentage] = useState<number | "">(85);
  const [twelfthPercentage, setTwelfthPercentage] = useState<number | "">(85);
  const [activeBacklogs, setActiveBacklogs] = useState<number | "">(0);
  const [totalBacklogs, setTotalBacklogs] = useState<number | "">(0);
  const [bio, setBio] = useState("");

  // Sub-sections (updated locally without full-page reload)
  const [skills, setSkills] = useState<{ id: number; skillName: string }[]>([]);
  const [newSkill, setNewSkill] = useState("");

  const [resumes, setResumes] = useState<
    { id: number; title: string; fileName: string; isDefault: boolean }[]
  >([]);
  const [resumeTitle, setResumeTitle] = useState("Main Resume");
  const [resumeFile, setResumeFile] = useState<File | null>(null);
  const [uploading, setUploading] = useState(false);

  const [projects, setProjects] = useState<any[]>([]);
  const [projTitle, setProjTitle] = useState("");
  const [projStack, setProjStack] = useState("");
  const [projGithub, setProjGithub] = useState("");

  const [experiences, setExperiences] = useState<any[]>([]);
  const [expCompany, setExpCompany] = useState("");
  const [expRole, setExpRole] = useState("");
  const [expStartDate, setExpStartDate] = useState("");

  const [certifications, setCertifications] = useState<any[]>([]);
  const [certName, setCertName] = useState("");
  const [certOrg, setCertOrg] = useState("");

  const [socialLinks, setSocialLinks] = useState<any[]>([]);
  const [socialPlatform, setSocialPlatform] = useState<"LINKEDIN" | "GITHUB" | "LEETCODE" | "PORTFOLIO">("GITHUB");
  const [socialUrl, setSocialUrl] = useState("");

  useEffect(() => {
    const init = async () => {
      if (!user) return;
      setLoading(true);
      try {
        const [colList, deptList, batchList] = await Promise.all([
          getColleges().catch(() => []),
          getDepartments().catch(() => []),
          getBatches().catch(() => []),
        ]);
        setColleges(colList);
        setDepartments(deptList);
        setBatches(batchList);

        try {
          const full = await getStudentFullProfileByUserId(user.userId);
          setStudentId(full.id);
          setRollNumber(full.rollNumber || "");
          setCollegeName(full.collegeName || colList[0]?.name || "");
          setDepartment(full.department || deptList[0]?.name || "");
          setDegree(full.degree || "B.Tech");
          setGraduationYear(full.graduationYear || batchList[0]?.graduationYear || 2026);
          setCgpa(full.cgpa ?? 8.0);
          setTenthPercentage(full.tenthPercentage ?? 85);
          setTwelfthPercentage(full.twelfthPercentage ?? 85);
          setActiveBacklogs(full.activeBacklogs ?? 0);
          setTotalBacklogs(full.totalBacklogs ?? 0);
          setBio(full.bio || "");
          setSkills(full.skills || []);
          setResumes(full.resumes || []);
          setProjects(full.projects || []);
          setExperiences(full.experiences || []);
          setCertifications(full.certifications || []);
          setSocialLinks(full.socialLinks || []);
        } catch (err: any) {
          if (err.response?.status === 404) {
            if (colList.length > 0) setCollegeName(colList[0].name);
            if (deptList.length > 0) setDepartment(deptList[0].name);
            if (batchList.length > 0) setGraduationYear(batchList[0].graduationYear);
          } else {
            toast.error("Failed to load profile");
          }
        }
      } finally {
        setLoading(false);
      }
    };
    init();
  }, [user]);

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return;
    setSaving(true);
    try {
      const payload = {
        userId: user.userId,
        rollNumber,
        collegeName,
        department,
        degree,
        graduationYear: Number(graduationYear),
        cgpa: Number(cgpa),
        tenthPercentage: Number(tenthPercentage),
        twelfthPercentage: Number(twelfthPercentage),
        activeBacklogs: Number(activeBacklogs),
        totalBacklogs: Number(totalBacklogs),
        bio,
      };

      if (studentId) {
        await updateStudentProfile(studentId, payload);
        toast.success("Profile updated!");
      } else {
        const created = await createStudentProfile(payload);
        setStudentId(created.id);
        toast.success("Student profile created!");
      }
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to save profile");
    } finally {
      setSaving(false);
    }
  };

  const handleAddSkill = async () => {
    if (!studentId || !newSkill.trim()) return;
    try {
      const created = await addStudentSkill(studentId, newSkill.trim());
      setSkills((prev) => [...prev, created]);
      setNewSkill("");
      toast.success("Skill added");
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Could not add skill");
    }
  };

  const handleDeleteSkill = async (skillId: number) => {
    if (!studentId) return;
    try {
      await deleteStudentSkill(studentId, skillId);
      setSkills((prev) => prev.filter((s) => s.id !== skillId));
    } catch {
      toast.error("Could not delete skill");
    }
  };

  const handleUploadResume = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!studentId || !resumeFile) {
      toast.error("Save your profile first and select a PDF file!");
      return;
    }
    setUploading(true);
    try {
      const created = await uploadStudentResume(studentId, resumeFile, resumeTitle, true);
      setResumes((prev) =>
        [...prev.map((r) => ({ ...r, isDefault: created.isDefault ? false : r.isDefault })), created]
      );
      setResumeFile(null);
      toast.success("Resume PDF uploaded!");
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Resume upload failed");
    } finally {
      setUploading(false);
    }
  };

  const handleSetDefaultResume = async (resumeId: number) => {
    if (!studentId) return;
    try {
      await setDefaultStudentResume(studentId, resumeId);
      setResumes((prev) =>
        prev.map((r) => ({ ...r, isDefault: r.id === resumeId }))
      );
      toast.success("Default resume updated");
    } catch {
      toast.error("Could not set default resume");
    }
  };

  const handleDeleteResume = async (resumeId: number) => {
    if (!studentId) return;
    try {
      await deleteStudentResume(studentId, resumeId);
      setResumes((prev) => prev.filter((r) => r.id !== resumeId));
    } catch {
      toast.error("Could not delete resume");
    }
  };

  const handleAddProject = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!studentId || !projTitle.trim()) return;
    try {
      const created = await addStudentProject(studentId, {
        title: projTitle.trim(),
        techStack: projStack.trim() || undefined,
        githubUrl: projGithub.trim() || undefined,
      });
      setProjects((prev) => [...prev, created]);
      setProjTitle("");
      setProjStack("");
      setProjGithub("");
      toast.success("Project added!");
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Could not add project");
    }
  };

  const handleAddExperience = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!studentId || !expCompany.trim() || !expRole.trim() || !expStartDate) return;
    try {
      const created = await addStudentExperience(studentId, {
        companyName: expCompany.trim(),
        roleTitle: expRole.trim(),
        employmentType: "INTERNSHIP",
        startDate: expStartDate,
      });
      setExperiences((prev) => [...prev, created]);
      setExpCompany("");
      setExpRole("");
      setExpStartDate("");
      toast.success("Experience added!");
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Could not add experience");
    }
  };

  const handleAddCert = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!studentId || !certName.trim() || !certOrg.trim()) return;
    try {
      const created = await addStudentCertification(studentId, {
        certificateName: certName.trim(),
        issuingOrganization: certOrg.trim(),
      });
      setCertifications((prev) => [...prev, created]);
      setCertName("");
      setCertOrg("");
      toast.success("Certification added!");
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Could not add certification");
    }
  };

  const handleAddSocial = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!studentId || !socialUrl.trim()) return;
    try {
      const created = await addStudentSocialLink(studentId, {
        platform: socialPlatform,
        url: socialUrl.trim(),
      });
      setSocialLinks((prev) => [...prev, created]);
      setSocialUrl("");
      toast.success("Social link added!");
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Could not add link");
    }
  };

  if (loading) return <p className="text-muted">Loading profile...</p>;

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
            <User size={24} color="#7c3aed" />
            My Student Profile
          </h1>
          <p>Keep your academic scores, skills, projects, experience, and resume updated.</p>
        </div>
      </div>

      {/* Academic Details Form */}
      <form onSubmit={handleSaveProfile} className="glass-panel">
        <h2 className="h5 fw-bold mb-3">Academic &amp; Eligibility Details</h2>
        <div className="row g-3">
          <div className="col-md-4">
            <label className="form-label small fw-semibold">Roll Number *</label>
            <input className="form-control" required value={rollNumber} onChange={(e) => setRollNumber(e.target.value)} />
          </div>

          <div className="col-md-4">
            <label className="form-label small fw-semibold">College Name *</label>
            {colleges.length > 0 ? (
              <select className="form-select" required value={collegeName} onChange={(e) => setCollegeName(e.target.value)}>
                <option value="">Select College</option>
                {colleges.map((c) => (
                  <option key={c.id} value={c.name}>{c.name}</option>
                ))}
              </select>
            ) : (
              <input className="form-control" required value={collegeName} onChange={(e) => setCollegeName(e.target.value)} />
            )}
          </div>

          <div className="col-md-4">
            <label className="form-label small fw-semibold">Department / Branch *</label>
            {departments.length > 0 ? (
              <select className="form-select" required value={department} onChange={(e) => setDepartment(e.target.value)}>
                <option value="">Select Department</option>
                {departments.map((d) => (
                  <option key={d.id} value={d.name}>{d.name}</option>
                ))}
              </select>
            ) : (
              <input className="form-control" required placeholder="e.g. CSE, IT, BCA" value={department} onChange={(e) => setDepartment(e.target.value)} />
            )}
          </div>

          <div className="col-md-3">
            <label className="form-label small fw-semibold">Degree *</label>
            <input className="form-control" required value={degree} onChange={(e) => setDegree(e.target.value)} />
          </div>

          <div className="col-md-3">
            <label className="form-label small fw-semibold">Graduation Year *</label>
            {batches.length > 0 ? (
              <select className="form-select" required value={graduationYear} onChange={(e) => setGraduationYear(Number(e.target.value))}>
                <option value="">Select Batch</option>
                {batches.map((b) => (
                  <option key={b.id} value={b.graduationYear}>{b.graduationYear}</option>
                ))}
              </select>
            ) : (
              <input type="number" className="form-control" required value={graduationYear} onChange={(e) => setGraduationYear(e.target.value ? Number(e.target.value) : "")} />
            )}
          </div>

          <div className="col-md-2">
            <label className="form-label small fw-semibold">CGPA</label>
            <input type="number" step="0.01" className="form-control" value={cgpa} onChange={(e) => setCgpa(e.target.value ? Number(e.target.value) : "")} />
          </div>
          <div className="col-md-2">
            <label className="form-label small fw-semibold">10th %</label>
            <input type="number" step="0.1" className="form-control" value={tenthPercentage} onChange={(e) => setTenthPercentage(e.target.value ? Number(e.target.value) : "")} />
          </div>
          <div className="col-md-2">
            <label className="form-label small fw-semibold">12th %</label>
            <input type="number" step="0.1" className="form-control" value={twelfthPercentage} onChange={(e) => setTwelfthPercentage(e.target.value ? Number(e.target.value) : "")} />
          </div>
          <div className="col-md-3">
            <label className="form-label small fw-semibold">Active Backlogs</label>
            <input type="number" className="form-control" value={activeBacklogs} onChange={(e) => setActiveBacklogs(e.target.value !== "" ? Number(e.target.value) : "")} />
          </div>
          <div className="col-md-3">
            <label className="form-label small fw-semibold">Total Backlog History</label>
            <input type="number" className="form-control" value={totalBacklogs} onChange={(e) => setTotalBacklogs(e.target.value !== "" ? Number(e.target.value) : "")} />
          </div>
          <div className="col-md-6">
            <label className="form-label small fw-semibold">Short Bio</label>
            <input className="form-control" value={bio} onChange={(e) => setBio(e.target.value)} placeholder="Aspiring Java Full-Stack Developer" />
          </div>
        </div>
        <div className="mt-3">
          <button type="submit" className="btn-apply px-4" style={{ flex: "unset" }} disabled={saving}>
            <Save size={15} className="me-1" />
            {saving ? "Saving..." : studentId ? "Update Profile" : "Create Profile"}
          </button>
        </div>
      </form>

      {studentId && (
        <>
          {/* Skills & Resumes Row */}
          <div className="dashboard-main-grid" style={{ gridTemplateColumns: "1fr 1fr" }}>
            <div className="glass-panel">
              <h2 className="h5 fw-bold mb-3">Skills</h2>
              <div className="d-flex gap-2 mb-3">
                <input
                  className="form-control rounded-pill px-3"
                  placeholder="Add skill (e.g. Spring Boot)"
                  value={newSkill}
                  onChange={(e) => setNewSkill(e.target.value)}
                  onKeyDown={(e) => {
                    if (e.key === "Enter") {
                      e.preventDefault();
                      handleAddSkill();
                    }
                  }}
                />
                <button type="button" className="btn-apply px-3" style={{ flex: "unset" }} onClick={handleAddSkill}>
                  <Plus size={16} />
                </button>
              </div>
              <div className="skill-tags">
                {skills.map((s) => (
                  <span key={s.id} className="skill-tag d-inline-flex align-items-center gap-2 py-1 px-3">
                    {s.skillName}
                    <Trash2
                      size={13}
                      style={{ cursor: "pointer" }}
                      onClick={() => handleDeleteSkill(s.id)}
                    />
                  </span>
                ))}
              </div>
            </div>

            <div className="glass-panel">
              <h2 className="h5 fw-bold mb-3">Resumes (PDF)</h2>
              <form onSubmit={handleUploadResume} className="d-flex flex-column gap-2 mb-3">
                <input
                  className="form-control"
                  placeholder="Resume Title"
                  value={resumeTitle}
                  onChange={(e) => setResumeTitle(e.target.value)}
                />
                <input
                  type="file"
                  accept="application/pdf"
                  className="form-control"
                  onChange={(e) => setResumeFile(e.target.files?.[0] || null)}
                />
                <button type="submit" className="btn-apply" disabled={uploading}>
                  <FileUp size={15} className="me-1" />
                  {uploading ? "Uploading..." : "Upload & Set Default"}
                </button>
              </form>

              {resumes.map((r) => (
                <div key={r.id} className="job-mini-card">
                  <div>
                    <div className="job-mini-title">{r.title}</div>
                    <div className="job-mini-meta">{r.fileName}</div>
                  </div>
                  <div className="d-flex align-items-center gap-2">
                    <a
                      href={getResumeFileUrl(studentId, r.fileName)}
                      target="_blank"
                      rel="noreferrer"
                      className="btn btn-sm btn-outline-secondary rounded-pill"
                      title="Preview PDF"
                    >
                      <ExternalLink size={13} />
                    </a>
                    {r.isDefault ? (
                      <span className="ctc-pill">Default ✓</span>
                    ) : (
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-primary rounded-pill"
                        onClick={() => handleSetDefaultResume(r.id)}
                      >
                        <Star size={13} />
                      </button>
                    )}
                    <button
                      type="button"
                      className="btn btn-sm btn-outline-danger rounded-pill"
                      onClick={() => handleDeleteResume(r.id)}
                    >
                      <Trash2 size={13} />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Projects & Experience Row */}
          <div className="dashboard-main-grid" style={{ gridTemplateColumns: "1fr 1fr" }}>
            <div className="glass-panel">
              <h2 className="h5 fw-bold mb-3 d-flex align-items-center gap-2">
                <FolderGit2 size={18} color="#7c3aed" /> Projects
              </h2>
              <form onSubmit={handleAddProject} className="d-flex flex-column gap-2 mb-3">
                <input className="form-control" required placeholder="Project Title *" value={projTitle} onChange={(e) => setProjTitle(e.target.value)} />
                <input className="form-control" placeholder="Tech Stack (e.g. React, Spring Boot)" value={projStack} onChange={(e) => setProjStack(e.target.value)} />
                <div className="d-flex gap-2">
                  <input className="form-control" placeholder="GitHub URL" value={projGithub} onChange={(e) => setProjGithub(e.target.value)} />
                  <button type="submit" className="btn-apply px-3" style={{ flex: "unset" }}><Plus size={16} /></button>
                </div>
              </form>
              {projects.map((p) => (
                <div key={p.id} className="job-mini-card">
                  <div>
                    <div className="job-mini-title">{p.title}</div>
                    <div className="job-mini-meta">{p.techStack}</div>
                  </div>
                  <button
                    type="button"
                    className="btn btn-sm btn-outline-danger rounded-pill"
                    onClick={async () => {
                      await deleteStudentProject(studentId, p.id);
                      setProjects((prev) => prev.filter((x) => x.id !== p.id));
                    }}
                  >
                    <Trash2 size={13} />
                  </button>
                </div>
              ))}
            </div>

            <div className="glass-panel">
              <h2 className="h5 fw-bold mb-3 d-flex align-items-center gap-2">
                <Briefcase size={18} color="#2563eb" /> Internships &amp; Experience
              </h2>
              <form onSubmit={handleAddExperience} className="d-flex flex-column gap-2 mb-3">
                <input className="form-control" required placeholder="Company Name *" value={expCompany} onChange={(e) => setExpCompany(e.target.value)} />
                <input className="form-control" required placeholder="Role Title *" value={expRole} onChange={(e) => setExpRole(e.target.value)} />
                <div className="d-flex gap-2">
                  <input type="date" className="form-control" required value={expStartDate} onChange={(e) => setExpStartDate(e.target.value)} />
                  <button type="submit" className="btn-apply px-3" style={{ flex: "unset" }}><Plus size={16} /></button>
                </div>
              </form>
              {experiences.map((ex) => (
                <div key={ex.id} className="job-mini-card">
                  <div>
                    <div className="job-mini-title">{ex.roleTitle}</div>
                    <div className="job-mini-meta">{ex.companyName} • From {ex.startDate}</div>
                  </div>
                  <button
                    type="button"
                    className="btn btn-sm btn-outline-danger rounded-pill"
                    onClick={async () => {
                      await deleteStudentExperience(studentId, ex.id);
                      setExperiences((prev) => prev.filter((x) => x.id !== ex.id));
                    }}
                  >
                    <Trash2 size={13} />
                  </button>
                </div>
              ))}
            </div>
          </div>

          {/* Certifications & Social Links Row */}
          <div className="dashboard-main-grid" style={{ gridTemplateColumns: "1fr 1fr" }}>
            <div className="glass-panel">
              <h2 className="h5 fw-bold mb-3 d-flex align-items-center gap-2">
                <Award size={18} color="#059669" /> Certifications
              </h2>
              <form onSubmit={handleAddCert} className="d-flex flex-column gap-2 mb-3">
                <input className="form-control" required placeholder="Certificate Name *" value={certName} onChange={(e) => setCertName(e.target.value)} />
                <div className="d-flex gap-2">
                  <input className="form-control" required placeholder="Issuing Organization *" value={certOrg} onChange={(e) => setCertOrg(e.target.value)} />
                  <button type="submit" className="btn-apply px-3" style={{ flex: "unset" }}><Plus size={16} /></button>
                </div>
              </form>
              {certifications.map((c) => (
                <div key={c.id} className="job-mini-card">
                  <div>
                    <div className="job-mini-title">{c.certificateName}</div>
                    <div className="job-mini-meta">{c.issuingOrganization}</div>
                  </div>
                  <button
                    type="button"
                    className="btn btn-sm btn-outline-danger rounded-pill"
                    onClick={async () => {
                      await deleteStudentCertification(studentId, c.id);
                      setCertifications((prev) => prev.filter((x) => x.id !== c.id));
                    }}
                  >
                    <Trash2 size={13} />
                  </button>
                </div>
              ))}
            </div>

            <div className="glass-panel">
              <h2 className="h5 fw-bold mb-3 d-flex align-items-center gap-2">
                <Link2 size={18} color="#d97706" /> Social &amp; Coding Profiles
              </h2>
              <form onSubmit={handleAddSocial} className="d-flex gap-2 mb-3">
                <select className="form-select" style={{ maxWidth: "140px" }} value={socialPlatform} onChange={(e) => setSocialPlatform(e.target.value as any)}>
                  <option value="GITHUB">GITHUB</option>
                  <option value="LINKEDIN">LINKEDIN</option>
                  <option value="LEETCODE">LEETCODE</option>
                  <option value="PORTFOLIO">PORTFOLIO</option>
                </select>
                <input className="form-control" required placeholder="Profile URL" value={socialUrl} onChange={(e) => setSocialUrl(e.target.value)} />
                <button type="submit" className="btn-apply px-3" style={{ flex: "unset" }}><Plus size={16} /></button>
              </form>
              {socialLinks.map((l) => (
                <div key={l.id} className="job-mini-card">
                  <div>
                    <div className="job-mini-title">{l.platform}</div>
                    <a href={l.url} target="_blank" rel="noreferrer" className="job-mini-meta text-decoration-none">
                      {l.url}
                    </a>
                  </div>
                  <button
                    type="button"
                    className="btn btn-sm btn-outline-danger rounded-pill"
                    onClick={async () => {
                      await deleteStudentSocialLink(studentId, l.id);
                      setSocialLinks((prev) => prev.filter((x) => x.id !== l.id));
                    }}
                  >
                    <Trash2 size={13} />
                  </button>
                </div>
              ))}
            </div>
          </div>
        </>
      )}
    </motion.div>
  );
}

export default Profile;
