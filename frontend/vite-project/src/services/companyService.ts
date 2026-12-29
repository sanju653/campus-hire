import api from "./api";

export interface Company {
  id: number;
  name: string;
  industry?: string;
  description?: string;
  website?: string;
  logoUrl?: string;
  location?: string;
  verificationStatus: "PENDING" | "VERIFIED" | "REJECTED";
}

export interface CompanyRequest {
  name: string;
  industry?: string;
  description?: string;
  website?: string;
  logoUrl?: string;
  location?: string;
}

export interface RecruiterRequest {
  userId: number;
  companyId: number;
  designation?: string;
}

export const createCompany = async (data: CompanyRequest): Promise<Company> => {
  const res = await api.post("/companies", data);
  return res.data.data;
};

export const getAllCompanies = async (): Promise<Company[]> => {
  const res = await api.get("/companies");
  return res.data.data;
};

export const getVerifiedCompanies = async (): Promise<Company[]> => {
  const res = await api.get("/companies/verified");
  return res.data.data;
};

export const verifyCompany = async (
  companyId: number,
  status: "VERIFIED" | "REJECTED"
): Promise<Company> => {
  const res = await api.patch(`/companies/${companyId}/verify?status=${status}`);
  return res.data.data;
};

export const onboardRecruiter = async (data: RecruiterRequest) => {
  const res = await api.post("/recruiters", data);
  return res.data.data;
};
