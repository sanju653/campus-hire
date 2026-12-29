import api from "./api";

export interface StudentProfile {
  id: number;
  userId: number;
  firstName: string;
  lastName: string;
  email: string;
  phone?: string;
  rollNumber?: string;
  department?: string;
  degree?: string;
  graduationYear?: number;
  cgpa?: number;
  tenthPercentage?: number;
  twelfthPercentage?: number;
  activeBacklogs?: number;
  totalBacklogs?: number;
  isPlaced?: boolean;
  profileCompletionPercentage?: number;
}

export const getStudentByUserId = async (userId: number): Promise<StudentProfile> => {
  const res = await api.get(`/students/user/${userId}`);
  return res.data.data;
};

export const getStudentFullProfileByUserId = async (userId: number) => {
  const res = await api.get(`/students/user/${userId}/full-profile`);
  return res.data.data;
};

export interface StudentProfileRequest {
  userId: number;
  rollNumber: string;
  collegeName: string;
  department: string;
  degree: string;
  graduationYear: number;
  currentSemester?: number;
  cgpa?: number;
  tenthPercentage?: number;
  twelfthPercentage?: number;
  activeBacklogs?: number;
  totalBacklogs?: number;
  bio?: string;
}

export const createStudentProfile = async (
  data: StudentProfileRequest
): Promise<StudentProfile> => {
  const res = await api.post("/students", data);
  return res.data.data;
};

export const updateStudentProfile = async (
  studentId: number,
  data: StudentProfileRequest
): Promise<StudentProfile> => {
  const res = await api.put(`/students/${studentId}`, data);
  return res.data.data;
};

export const addStudentSkill = async (
  studentId: number,
  skillName: string,
  proficiencyLevel = "INTERMEDIATE"
) => {
  const res = await api.post(`/students/${studentId}/skills`, {
    skillName,
    proficiencyLevel,
  });
  return res.data.data;
};

export const deleteStudentSkill = async (studentId: number, skillId: number) => {
  await api.delete(`/students/${studentId}/skills/${skillId}`);
};

export const uploadStudentResume = async (
  studentId: number,
  file: File,
  title: string,
  isDefault = true
) => {
  const formData = new FormData();
  formData.append("file", file);
  formData.append("title", title);
  formData.append("isDefault", String(isDefault));

  const res = await api.post(`/students/${studentId}/resumes`, formData, {
    headers: { "Content-Type": "multipart/form-data" },
  });
  return res.data.data;
};

export const setDefaultStudentResume = async (
  studentId: number,
  resumeId: number
) => {
  const res = await api.patch(
    `/students/${studentId}/resumes/${resumeId}/default`
  );
  return res.data.data;
};

export const deleteStudentResume = async (
  studentId: number,
  resumeId: number
) => {
  await api.delete(`/students/${studentId}/resumes/${resumeId}`);
};

export const getResumeFileUrl = (studentId: number, fileName: string) => {
  const baseUrl = import.meta.env.VITE_API_URL || "http://localhost:8080/api/v1";
  return `${baseUrl}/students/${studentId}/resumes/files/${encodeURIComponent(fileName)}`;
};

// Projects
export const addStudentProject = async (
  studentId: number,
  data: {
    title: string;
    description?: string;
    techStack?: string;
    githubUrl?: string;
    liveUrl?: string;
    isOngoing?: boolean;
  }
) => {
  const res = await api.post(`/students/${studentId}/projects`, data);
  return res.data.data;
};

export const deleteStudentProject = async (studentId: number, projectId: number) => {
  await api.delete(`/students/${studentId}/projects/${projectId}`);
};

// Experience
export const addStudentExperience = async (
  studentId: number,
  data: {
    companyName: string;
    roleTitle: string;
    location?: string;
    employmentType?: string;
    startDate: string;
    endDate?: string;
    isCurrent?: boolean;
    description?: string;
  }
) => {
  const res = await api.post(`/students/${studentId}/experiences`, data);
  return res.data.data;
};

export const deleteStudentExperience = async (studentId: number, experienceId: number) => {
  await api.delete(`/students/${studentId}/experiences/${experienceId}`);
};

// Certifications
export const addStudentCertification = async (
  studentId: number,
  data: {
    certificateName: string;
    issuingOrganization: string;
    issueDate?: string;
    credentialId?: string;
    credentialUrl?: string;
  }
) => {
  const res = await api.post(`/students/${studentId}/certifications`, data);
  return res.data.data;
};

export const deleteStudentCertification = async (studentId: number, certId: number) => {
  await api.delete(`/students/${studentId}/certifications/${certId}`);
};

// Social Links
export const addStudentSocialLink = async (
  studentId: number,
  data: {
    platform: "LINKEDIN" | "GITHUB" | "LEETCODE" | "PORTFOLIO" | "OTHER";
    url: string;
  }
) => {
  const res = await api.post(`/students/${studentId}/social-links`, data);
  return res.data.data;
};

export const deleteStudentSocialLink = async (studentId: number, linkId: number) => {
  await api.delete(`/students/${studentId}/social-links/${linkId}`);
};