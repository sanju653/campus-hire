import api from "./api";

export interface PlacementDrive {
  id: number;
  title: string;
  companyId: number;
  companyName: string;
  companyLogoUrl?: string;
  description: string;
  driveDate: string;
  venue: string;
  registrationDeadline: string;
  status: string;
  instructions?: string;
  registeredCount: number;
  attendedCount: number;
}

export interface DriveRegistration {
  registrationId: number;
  driveId: number;
  driveTitle: string;
  companyName: string;
  driveDate: string;
  venue: string;
  instructions?: string;
  studentId: number;
  studentName: string;
  rollNumber: string;
  department: string;
  ticketToken: string;
  qrCodeBase64: string | null;
  registeredAt: string;
}

export interface DriveAttendance {
  attendanceId: number;
  studentId: number;
  studentName: string;
  rollNumber: string;
  department: string;
  driveTitle: string;
  checkedInAt: string;
  scannedBy: string;
  remarks: string;
}

export const getOpenDrives = async (): Promise<PlacementDrive[]> => {
  const res = await api.get("/drives/open");
  return res.data.data;
};

export const registerForDrive = async (
  driveId: number,
  studentId: number
): Promise<DriveRegistration> => {
  const res = await api.post(`/drives/${driveId}/register/${studentId}`);
  return res.data.data;
};

export const checkInStudent = async (
  ticketToken: string,
  scannedBy = "TPO Gate Desk",
  remarks = "Entry Verified"
): Promise<DriveAttendance> => {
  const res = await api.post("/drives/check-in", {
    ticketToken,
    scannedBy,
    remarks,
  });
  return res.data.data;
};

export const createDrive = async (data: {
  title: string;
  companyId: number;
  description?: string;
  driveDate: string;
  venue: string;
  registrationDeadline: string;
  instructions?: string;
  jobIds?: number[];
}): Promise<PlacementDrive> => {
  const res = await api.post("/drives", data);
  return res.data.data;
};
