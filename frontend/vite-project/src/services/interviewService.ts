import api from "./api";

export interface Interview {
  id: number;
  applicationId: number;
  jobTitle: string;
  companyName: string;
  roundName: string;
  roundType: string;
  interviewerName: string;
  interviewerEmail?: string;
  scheduledAt: string;
  interviewType: string;
  meetingLink?: string;
  venue?: string;
  status: string;
}

export const getInterviewsByStudent = async (
  studentId: number
): Promise<Interview[]> => {
  const res = await api.get(`/interviews/student/${studentId}`);
  return res.data.data;
};

export interface RecruitmentRound {
  id: number;
  roundNumber: number;
  roundName: string;
  roundType: string;
  description?: string;
}

export const getRoundsByJob = async (
  jobId: number
): Promise<RecruitmentRound[]> => {
  const res = await api.get(`/jobs/${jobId}/rounds`);
  return res.data.data;
};

export const addRoundToJob = async (
  jobId: number,
  data: {
    roundNumber: number;
    roundName: string;
    roundType: "ONLINE_ASSESSMENT" | "TECHNICAL_INTERVIEW" | "HR_INTERVIEW";
    description?: string;
  }
): Promise<RecruitmentRound> => {
  const res = await api.post(`/jobs/${jobId}/rounds`, data);
  return res.data.data;
};

export const scheduleInterview = async (data: {
  applicationId: number;
  roundId: number;
  interviewerName: string;
  interviewerEmail?: string;
  scheduledAt: string;
  interviewType: "ONLINE" | "IN_PERSON";
  meetingLink?: string;
  venue?: string;
}) => {
  const res = await api.post("/interviews/schedule", data);
  return res.data.data;
};

export const submitInterviewFeedback = async (
  interviewId: number,
  data: {
    technicalScore?: number;
    communicationScore?: number;
    overallRating: number;
    recommendation: "STRONG_HIRE" | "HIRE" | "LEAN_REJECT" | "REJECT";
    feedbackComments?: string;
  }
) => {
  const res = await api.post(`/interviews/${interviewId}/feedback`, data);
  return res.data.data;
};

export const getInterviewsByJob = async (
  jobId: number
): Promise<Interview[]> => {
  const res = await api.get(`/interviews/job/${jobId}`);
  return res.data.data;
};

export const rescheduleInterview = async (
  interviewId: number,
  data: {
    scheduledAt: string;
    interviewType?: "ONLINE" | "IN_PERSON";
    meetingLink?: string;
    venue?: string;
  }
): Promise<Interview> => {
  const res = await api.patch(`/interviews/${interviewId}/reschedule`, data);
  return res.data.data;
};
