import api from "./api";

export interface ResumeAnalysis {
  atsScore: number;
  overallSummary: string;
  detectedSkills: string[];
  missingCriticalKeywords: string[];
  strengths: string[];
  bulletPointSuggestions: string[];
}

export interface SkillGap {
  targetRole: string;
  matchPercentage: number;
  acquiredSkills: string[];
  missingSkills: string[];
  roadmap: {
    week: string;
    goal: string;
    topicsToLearn: string[];
    recommendedProjects: string[];
  }[];
}

export interface InterviewQuestion {
  question: string;
  category: string;
  difficulty: string;
  idealAnswerPoints: string;
}

export interface InterviewPrep {
  jobId: number;
  jobTitle: string;
  companyName: string;
  technicalQuestions: InterviewQuestion[];
  behavioralQuestions: InterviewQuestion[];
  scenarioQuestions: InterviewQuestion[];
}

export const analyzeResume = async (
  studentId: number,
  jobId: number
): Promise<ResumeAnalysis> => {
  const res = await api.post(`/ai/resume-analysis/${studentId}/${jobId}`);
  return res.data.data;
};

export const analyzeSkillGap = async (
  studentId: number,
  targetRole: string
): Promise<SkillGap> => {
  const res = await api.post(
    `/ai/skill-gap/${studentId}?targetRole=${encodeURIComponent(targetRole)}`
  );
  return res.data.data;
};

export const generateInterviewQuestions = async (
  jobId: number
): Promise<InterviewPrep> => {
  const res = await api.post(`/ai/generate-questions/${jobId}`);
  return res.data.data;
};
