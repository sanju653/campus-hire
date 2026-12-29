import api from "./api";

export interface College {
  id: number;
  name: string;
  code?: string;
}

export interface Department {
  id: number;
  name: string;
}

export interface Batch {
  id: number;
  graduationYear: number;
}

export const getColleges = async (): Promise<College[]> => {
  const res = await api.get("/master/colleges");
  return res.data.data;
};

export const addCollege = async (name: string, code?: string): Promise<College> => {
  const res = await api.post("/master/colleges", { name, code });
  return res.data.data;
};

export const deleteCollege = async (id: number): Promise<void> => {
  await api.delete(`/master/colleges/${id}`);
};

export const getDepartments = async (): Promise<Department[]> => {
  const res = await api.get("/master/departments");
  return res.data.data;
};

export const addDepartment = async (name: string): Promise<Department> => {
  const res = await api.post("/master/departments", { name });
  return res.data.data;
};

export const deleteDepartment = async (id: number): Promise<void> => {
  await api.delete(`/master/departments/${id}`);
};

export const getBatches = async (): Promise<Batch[]> => {
  const res = await api.get("/master/batches");
  return res.data.data;
};

export const addBatch = async (graduationYear: number): Promise<Batch> => {
  const res = await api.post("/master/batches", { graduationYear });
  return res.data.data;
};

export const deleteBatch = async (id: number): Promise<void> => {
  await api.delete(`/master/batches/${id}`);
};
