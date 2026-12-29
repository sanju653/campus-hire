import api from "./api";

export interface Job {
  id: number;
  companyName: string;
  title: string;
  location: string;
  jobType: string;
  workMode: string;
  ctc: number;
  stipend?: number;
  deadline: string;
  status: string;
  minCgpa?: number;
  maxActiveBacklogs?: number;
  eligibleDepartments?: string;
  eligibleBatchYear?: number;
  skills: { id?: number; skillName: string }[];
}

export const getPublishedJobs = async (): Promise<Job[]> => {
  const res = await api.get("/jobs/published");
  return res.data.data;
};

export const getAllJobs = async (): Promise<Job[]> => {
  const res = await api.get("/jobs");
  return res.data.data;
};

export const checkEligibility = async (jobId: number, studentId: number) => {
  const res = await api.get(`/jobs/${jobId}/eligibility/${studentId}`);
  return res.data.data;
};

export interface CreateJobRequest {
  companyId: number;
  recruiterId?: number;
  title: string;
  description: string;
  responsibilities?: string;
  jobType: "FULL_TIME" | "INTERNSHIP" | "PPO";
  workMode: "ON_SITE" | "HYBRID" | "REMOTE";
  location: string;
  ctc: number;
  deadline: string;
  minCgpa?: number;
  maxActiveBacklogs?: number;
  eligibleDepartments?: string;
  eligibleBatchYear?: number;
  skills?: { skillName: string; isRequired?: boolean }[];
}

export interface VerifiedCompany {
  id: number;
  name: string;
}

export const createJob = async (data: CreateJobRequest): Promise<Job> => {
  const res = await api.post("/jobs", data);
  return res.data.data;
};

export const updateJobStatus = async (
  jobId: number,
  status: "PUBLISHED" | "CLOSED" | "ARCHIVED"
): Promise<Job> => {
  const res = await api.patch(`/jobs/${jobId}/status?status=${status}`);
  return res.data.data;
};

export const getVerifiedCompanies = async (): Promise<VerifiedCompany[]> => {
  const res = await api.get("/companies/verified");
  return res.data.data;
};

export const getRecruiterByUserId = async (userId: number) => {
  const res = await api.get(`/recruiters/user/${userId}`);
  return res.data.data;
};

export interface JobRecommendation {
  jobId: number;
  jobTitle: string;
  companyName: string;
  location: string;
  workMode: string;
  ctc: number;
  deadline: string;
  matchScore: number;
  eligible: boolean;
  matchedSkills: string[];
  missingSkills: string[];
}

export const getJobRecommendations = async (
  studentId: number
): Promise<JobRecommendation[]> => {
  const res = await api.get(`/jobs/recommendations/${studentId}`);
  return res.data.data;
};

export const getJobsByCompany = async (companyId: number): Promise<Job[]> => {
  const res = await api.get(`/jobs/company/${companyId}`);
  return res.data.data;
};

export const updateJob = async (
  jobId: number,
  data: CreateJobRequest
): Promise<Job> => {
  const res = await api.put(`/jobs/${jobId}`, data);
  return res.data.data;
};

export const toggleJobBookmark = async (
  jobId: number,
  studentId: number
): Promise<boolean> => {
  const res = await api.post(`/jobs/${jobId}/bookmark/${studentId}`);
  return res.data.data;
};

export const getBookmarkedJobIds = async (
  studentId: number
): Promise<number[]> => {
  const res = await api.get(`/jobs/bookmarks/${studentId}`);
  return res.data.data;
};