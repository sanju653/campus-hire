import api from "./api";

export interface PlacementAnalytics {
  totalStudents: number;
  placedStudents: number;
  unplacedStudents: number;
  placementPercentage: number;
  totalCompanies: number;
  totalOffers: number;
  activeJobs: number;
  highestPackage: number;
  averagePackage: number;
  medianPackage: number;
  departmentStats: { department: string; placedCount: number }[];
  topCompanies: { companyName: string; hiresCount: number }[];
}

export const getPlacementOverview = async (): Promise<PlacementAnalytics> => {
  const res = await api.get("/analytics/overview");
  return res.data.data;
};

export const downloadPlacementCsv = async (): Promise<void> => {
  const res = await api.get("/analytics/export/csv", { responseType: "blob" });
  const blob = new Blob([res.data], { type: "text/csv;charset=utf-8;" });
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.setAttribute("download", "placement_report.csv");
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
};
