import { useEffect, useState } from "react";
import { CheckCircle2, Plus, Search, ShieldAlert, Trash2, UserCheck, UserX } from "lucide-react";
import toast from "react-hot-toast";
import {
  type AccountStatus,
  type AdminUser,
  getAllUsers,
  updateAccountStatus,
  updateUserRole,
} from "../services/adminService";
import {
  addBatch,
  addCollege,
  addDepartment,
  type Batch,
  type College,
  deleteBatch,
  deleteCollege,
  deleteDepartment,
  type Department,
  getBatches,
  getColleges,
  getDepartments,
} from "../services/masterService";

function AdminUsers() {
  const [users, setUsers] = useState<AdminUser[]>([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState("");
  const [updatingId, setUpdatingId] = useState<number | null>(null);

  // Master Data State
  const [colleges, setColleges] = useState<College[]>([]);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [batches, setBatches] = useState<Batch[]>([]);
  const [newCollege, setNewCollege] = useState("");
  const [newDept, setNewDept] = useState("");
  const [newBatch, setNewBatch] = useState("");

  const loadMasterData = async () => {
    try {
      const [c, d, b] = await Promise.all([getColleges(), getDepartments(), getBatches()]);
      setColleges(c);
      setDepartments(d);
      setBatches(b);
    } catch {
      // Ignore
    }
  };

  const loadUsers = async () => {
    setLoading(true);
    try {
      const data = await getAllUsers();
      setUsers(data);
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to load users.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadUsers();
    loadMasterData();
  }, []);

  const handleStatusChange = async (userId: number, status: AccountStatus) => {
    setUpdatingId(userId);
    try {
      const updated = await updateAccountStatus(userId, status);
      setUsers((prev) => prev.map((u) => (u.id === userId ? updated : u)));
      toast.success(`Account status updated to ${updated.accountStatus}`);
    } catch (err: any) {
      toast.error(
        err.response?.data?.message || "Failed to update account status."
      );
    } finally {
      setUpdatingId(null);
    }
  };

  const handleRoleChange = async (userId: number, role: string) => {
    setUpdatingId(userId);
    try {
      const updated = await updateUserRole(userId, role);
      setUsers((prev) => prev.map((u) => (u.id === userId ? updated : u)));
      toast.success(`Role updated to ${updated.role}`);
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to update role.");
    } finally {
      setUpdatingId(null);
    }
  };

  const filteredUsers = users.filter((u) => {
    const q = search.toLowerCase();
    return (
      u.email.toLowerCase().includes(q) ||
      `${u.firstName} ${u.lastName}`.toLowerCase().includes(q) ||
      u.role.toLowerCase().includes(q)
    );
  });

  const statusBadgeColor = (status: AccountStatus) => {
    if (status === "ACTIVE") return { background: "#dcfce7", color: "#166534" };
    if (status === "SUSPENDED") return { background: "#fef3c7", color: "#92400e" };
    return { background: "#fee2e2", color: "#991b1b" };
  };

  return (
    <div style={{ padding: "1.5rem" }}>
      <div
        style={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          flexWrap: "wrap",
          gap: "1rem",
          marginBottom: "1.25rem",
        }}
      >
        <div>
          <h2 style={{ margin: 0 }}>Account Management</h2>
          <p style={{ margin: "0.25rem 0 0", color: "#64748b", fontSize: "0.9rem" }}>
            Activate, suspend, or deactivate user accounts
          </p>
        </div>

        <div
          style={{
            display: "flex",
            alignItems: "center",
            gap: "0.5rem",
            background: "#fff",
            border: "1px solid #e2e8f0",
            borderRadius: "999px",
            padding: "0.45rem 0.9rem",
            minWidth: 240,
          }}
        >
          <Search size={16} color="#64748b" />
          <input
            type="text"
            placeholder="Search name, email, or role..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            style={{ border: "none", outline: "none", width: "100%", fontSize: "0.9rem" }}
          />
        </div>
      </div>

      <div
        style={{
          background: "#fff",
          borderRadius: "14px",
          border: "1px solid #e2e8f0",
          overflowX: "auto",
        }}
      >
        {loading ? (
          <div style={{ padding: "2rem", textAlign: "center", color: "#64748b" }}>
            Loading users...
          </div>
        ) : (
          <table style={{ width: "100%", borderCollapse: "collapse", fontSize: "0.9rem" }}>
            <thead>
              <tr style={{ background: "#f8fafc", textAlign: "left" }}>
                <th style={{ padding: "0.85rem 1rem" }}>Name</th>
                <th style={{ padding: "0.85rem 1rem" }}>Email</th>
                <th style={{ padding: "0.85rem 1rem" }}>Role</th>
                <th style={{ padding: "0.85rem 1rem" }}>Verified</th>
                <th style={{ padding: "0.85rem 1rem" }}>Status</th>
                <th style={{ padding: "0.85rem 1rem" }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {filteredUsers.map((u) => (
                <tr key={u.id} style={{ borderTop: "1px solid #f1f5f9" }}>
                  <td style={{ padding: "0.85rem 1rem", fontWeight: 500 }}>
                    {u.firstName} {u.lastName}
                  </td>
                  <td style={{ padding: "0.85rem 1rem", color: "var(--text-secondary)" }}>{u.email}</td>
                  <td style={{ padding: "0.85rem 1rem" }}>
                    <select
                      disabled={updatingId === u.id}
                      value={u.role}
                      onChange={(e) => handleRoleChange(u.id, e.target.value)}
                      style={{
                        padding: "0.25rem 0.5rem",
                        borderRadius: "6px",
                        border: "1px solid #cbd5e1",
                        fontSize: "0.82rem",
                        background: "#fff",
                      }}
                    >
                      <option value="STUDENT">STUDENT</option>
                      <option value="RECRUITER">RECRUITER</option>
                      <option value="TPO_ADMIN">TPO_ADMIN</option>
                      <option value="ADMIN">ADMIN</option>
                    </select>
                  </td>
                  <td style={{ padding: "0.85rem 1rem" }}>
                    {u.emailVerified ? (
                      <span style={{ color: "#16a34a", display: "inline-flex", gap: 4, alignItems: "center" }}>
                        <CheckCircle2 size={15} /> Yes
                      </span>
                    ) : (
                      <span style={{ color: "#94a3b8" }}>Pending</span>
                    )}
                  </td>
                  <td style={{ padding: "0.85rem 1rem" }}>
                    <span
                      style={{
                        ...statusBadgeColor(u.accountStatus),
                        padding: "0.2rem 0.65rem",
                        borderRadius: "999px",
                        fontSize: "0.78rem",
                        fontWeight: 600,
                      }}
                    >
                      {u.accountStatus}
                    </span>
                  </td>
                  <td style={{ padding: "0.85rem 1rem" }}>
                    <div style={{ display: "flex", gap: "0.4rem", flexWrap: "wrap" }}>
                      {u.accountStatus !== "ACTIVE" && (
                        <button
                          disabled={updatingId === u.id}
                          onClick={() => handleStatusChange(u.id, "ACTIVE")}
                          style={{
                            display: "inline-flex",
                            alignItems: "center",
                            gap: 4,
                            padding: "0.3rem 0.6rem",
                            borderRadius: "6px",
                            border: "1px solid #bbf7d0",
                            background: "#f0fdf4",
                            color: "#166534",
                            cursor: "pointer",
                            fontSize: "0.8rem",
                          }}
                        >
                          <UserCheck size={14} /> Activate
                        </button>
                      )}
                      {u.accountStatus !== "SUSPENDED" && (
                        <button
                          disabled={updatingId === u.id}
                          onClick={() => handleStatusChange(u.id, "SUSPENDED")}
                          style={{
                            display: "inline-flex",
                            alignItems: "center",
                            gap: 4,
                            padding: "0.3rem 0.6rem",
                            borderRadius: "6px",
                            border: "1px solid #fde68a",
                            background: "#fffbeb",
                            color: "#92400e",
                            cursor: "pointer",
                            fontSize: "0.8rem",
                          }}
                        >
                          <ShieldAlert size={14} /> Suspend
                        </button>
                      )}
                      {u.accountStatus !== "DEACTIVATED" && (
                        <button
                          disabled={updatingId === u.id}
                          onClick={() => handleStatusChange(u.id, "DEACTIVATED")}
                          style={{
                            display: "inline-flex",
                            alignItems: "center",
                            gap: 4,
                            padding: "0.3rem 0.6rem",
                            borderRadius: "6px",
                            border: "1px solid #fecaca",
                            background: "#fef2f2",
                            color: "#991b1b",
                            cursor: "pointer",
                            fontSize: "0.8rem",
                          }}
                        >
                          <UserX size={14} /> Deactivate
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
              {filteredUsers.length === 0 && (
                <tr>
                  <td
                    colSpan={6}
                    style={{ padding: "2rem", textAlign: "center", color: "#64748b" }}
                  >
                    No matching users found.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        )}
      </div>

      {/* Master Data Management (Colleges, Departments, Batches) */}
      <div style={{ marginTop: "2rem" }}>
        <h3 style={{ marginBottom: "0.25rem" }}>Academic Master Data</h3>
        <p style={{ color: "#64748b", fontSize: "0.9rem", marginBottom: "1rem" }}>
          Standardized dropdown options used in Student Profiles and Job Eligibility
        </p>

        <div className="row g-3">
          {/* Colleges */}
          <div className="col-md-4">
            <div className="glass-panel h-100">
              <h5 className="fw-bold mb-3">Colleges</h5>
              <div className="d-flex gap-2 mb-3">
                <input
                  className="form-control form-control-sm"
                  placeholder="Add college..."
                  value={newCollege}
                  onChange={(e) => setNewCollege(e.target.value)}
                />
                <button
                  className="btn btn-sm btn-primary"
                  onClick={async () => {
                    if (!newCollege.trim()) return;
                    try {
                      const created = await addCollege(newCollege.trim());
                      setColleges((prev) => [...prev, created]);
                      setNewCollege("");
                      toast.success("College added");
                    } catch (err: any) {
                      toast.error(err.response?.data?.message || "Failed");
                    }
                  }}
                >
                  <Plus size={14} />
                </button>
              </div>
              <div className="d-flex flex-column gap-2">
                {colleges.map((c) => (
                  <div key={c.id} className="d-flex justify-content-between align-items-center small p-2 bg-white rounded border">
                    <span>{c.name}</span>
                    <Trash2
                      size={14}
                      className="text-danger"
                      style={{ cursor: "pointer" }}
                      onClick={async () => {
                        await deleteCollege(c.id);
                        setColleges((prev) => prev.filter((x) => x.id !== c.id));
                      }}
                    />
                  </div>
                ))}
              </div>
            </div>
          </div>

          {/* Departments */}
          <div className="col-md-4">
            <div className="glass-panel h-100">
              <h5 className="fw-bold mb-3">Departments / Branches</h5>
              <div className="d-flex gap-2 mb-3">
                <input
                  className="form-control form-control-sm"
                  placeholder="e.g. AIML"
                  value={newDept}
                  onChange={(e) => setNewDept(e.target.value)}
                />
                <button
                  className="btn btn-sm btn-primary"
                  onClick={async () => {
                    if (!newDept.trim()) return;
                    try {
                      const created = await addDepartment(newDept.trim());
                      setDepartments((prev) => [...prev, created]);
                      setNewDept("");
                      toast.success("Department added");
                    } catch (err: any) {
                      toast.error(err.response?.data?.message || "Failed");
                    }
                  }}
                >
                  <Plus size={14} />
                </button>
              </div>
              <div className="d-flex flex-wrap gap-2">
                {departments.map((d) => (
                  <span key={d.id} className="skill-tag d-inline-flex align-items-center gap-2 py-1 px-3">
                    {d.name}
                    <Trash2
                      size={12}
                      style={{ cursor: "pointer" }}
                      onClick={async () => {
                        await deleteDepartment(d.id);
                        setDepartments((prev) => prev.filter((x) => x.id !== d.id));
                      }}
                    />
                  </span>
                ))}
              </div>
            </div>
          </div>

          {/* Batches */}
          <div className="col-md-4">
            <div className="glass-panel h-100">
              <h5 className="fw-bold mb-3">Graduation Batches</h5>
              <div className="d-flex gap-2 mb-3">
                <input
                  type="number"
                  className="form-control form-control-sm"
                  placeholder="e.g. 2029"
                  value={newBatch}
                  onChange={(e) => setNewBatch(e.target.value)}
                />
                <button
                  className="btn btn-sm btn-primary"
                  onClick={async () => {
                    if (!newBatch) return;
                    try {
                      const created = await addBatch(Number(newBatch));
                      setBatches((prev) => [...prev, created]);
                      setNewBatch("");
                      toast.success("Batch added");
                    } catch (err: any) {
                      toast.error(err.response?.data?.message || "Failed");
                    }
                  }}
                >
                  <Plus size={14} />
                </button>
              </div>
              <div className="d-flex flex-wrap gap-2">
                {batches.map((b) => (
                  <span key={b.id} className="skill-tag d-inline-flex align-items-center gap-2 py-1 px-3">
                    {b.graduationYear}
                    <Trash2
                      size={12}
                      style={{ cursor: "pointer" }}
                      onClick={async () => {
                        await deleteBatch(b.id);
                        setBatches((prev) => prev.filter((x) => x.id !== b.id));
                      }}
                    />
                  </span>
                ))}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default AdminUsers;
