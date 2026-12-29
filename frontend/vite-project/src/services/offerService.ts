import api from "./api";

export interface Offer {
  id: number;
  companyId: number;
  companyName: string;
  studentId: number;
  studentName: string;
  jobId: number;
  jobTitle: string;
  ctc: number;
  baseSalary?: number;
  joiningDate?: string;
  acceptanceDeadline: string;
  offerLetterUrl?: string;
  status: "PENDING" | "ACCEPTED" | "DECLINED" | "EXPIRED";
}

export const getOffersByStudent = async (
  studentId: number
): Promise<Offer[]> => {
  const res = await api.get(`/offers/student/${studentId}`);
  return res.data.data;
};

export const acceptOffer = async (offerId: number): Promise<Offer> => {
  const res = await api.patch(`/offers/${offerId}/accept`);
  return res.data.data;
};

export const declineOffer = async (offerId: number): Promise<Offer> => {
  const res = await api.patch(`/offers/${offerId}/decline`);
  return res.data.data;
};

export const createOffer = async (data: {
  companyId: number;
  studentId: number;
  jobId: number;
  ctc: number;
  baseSalary?: number;
  joiningDate?: string;
  acceptanceDeadline: string;
  offerLetterUrl?: string;
}): Promise<Offer> => {
  const res = await api.post("/offers", data);
  return res.data.data;
};
