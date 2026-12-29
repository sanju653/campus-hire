import api from "./api";

export interface JobApplication {
  id: number;
  jobId: number;
  jobTitle: string;
  companyName: string;
  status: string;
  appliedAt: string;
}

export const getStudentApplications = async (
  studentId: number
): Promise<JobApplication[]> => {
  const res = await api.get(`/applications/student/${studentId}`);
  return res.data.data;
};

export const applyForJob = async (
  jobId: number,
  studentId: number,
  resumeId?: number
) => {
  const res = await api.post("/applications/apply", {
    jobId,
    studentId,
    resumeId: resumeId ?? null,
  });
  return res.data.data;
};

export interface StatusHistory {
  id: number;
  previousStatus: string | null;
  newStatus: string;
  comment: string;
  changedAt: string;
}

export const getApplicationHistory = async (
  applicationId: number
): Promise<StatusHistory[]> => {
  const res = await api.get(`/applications/${applicationId}/history`);
  return res.data.data;
};

export interface JobApplicant extends JobApplication {
  studentId: number;
  studentName: string;
  studentEmail?: string;
  rollNumber?: string;
  department?: string;
  cgpa?: number;
}

export const getJobApplicants = async (
  jobId: number
): Promise<JobApplicant[]> => {
  const res = await api.get(`/applications/job/${jobId}`);
  return res.data.data;
};

export const updateApplicationStatus = async (
  applicationId: number,
  status: string,
  comment?: string
) => {
  const res = await api.patch(`/applications/${applicationId}/status`, {
    status,
    comment: comment || `Status updated to ${status}`,
  });
  return res.data.data;
};

export const withdrawApplication = async (
  applicationId: number,
  studentId: number
) => {
  const res = await api.patch(
    `/applications/${applicationId}/withdraw?studentId=${studentId}`
  );
  return res.data.data;
};

export const bulkUpdateApplicationStatus = async (
  applicationIds: number[],
  status: string,
  comment?: string
) => {
  const res = await api.patch("/applications/bulk-status", {
    applicationIds,
    status,
    comment,
  });
  return res.data.data;
};