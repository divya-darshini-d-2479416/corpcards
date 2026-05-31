//communication layer between frontend and backend, using axios with interceptors for auth and error handling
import axios from "axios"; //library for making HTTP requests

const api = axios.create({
  baseURL: "http://localhost:8082/api",
  headers: { "Content-Type": "application/json" },
  timeout: 30000,
});

// Request interceptor: add auth token to headers if exists
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("cc_token");
    if (token) config.headers.Authorization = `Bearer ${token}`;
    return config;
  },

  (error) => Promise.reject(error),
);

//if 401 error, clear auth and redirect to login
api.interceptors.response.use(
  (response) => response,

  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem("cc_token");
      localStorage.removeItem("cc_user");
      window.location.href = "/login";
    }
    return Promise.reject(error); //pass error to caller for handling in UI
  },
);

export default api;

// Authentication
export const authApi = {
  login: (data) => api.post("/auth/login", data),
  register: (data) => api.post("/auth/register", data),
};

// Users
export const usersApi = {
  getOrgRole: (userId) => api.get(`/organizations/roles/user/${userId}`),
  getAll: (page = 0, size = 20) => api.get(`/users?page=${page}&size=${size}`),
  getById: (id) => api.get(`/users/${id}`),
  update: (id, data) => api.put(`/users/${id}`, data),
  delete: (id) => api.delete(`/users/${id}`),
  changePass: (id, data) => api.put(`/users/${id}/password`, data),
};

// Organizations
export const orgsApi = {
  getAll: () => api.get("/organizations"),
  getById: (id) => api.get(`/organizations/${id}`),
  create: (data) => api.post("/organizations", data),
  getPrograms: (orgId) => api.get(`/organizations/${orgId}/programs`),
  createProgram: (orgId, data) =>
    api.post(`/organizations/${orgId}/programs`, data),
  getDepts: (orgId) => api.get(`/organizations/${orgId}/departments`),
  createDept: (orgId, data) =>
    api.post(`/organizations/${orgId}/departments`, data),
  assignRole: (data) => api.post("/organizations/roles", data),
  getUserRoles: (userId) => api.get(`/organizations/roles/user/${userId}`),
};

// Cards
export const programsApi = {
  getAll: (page = 0) => api.get(`/programs?page=${page}`),
  getById: (id) => api.get(`/programs/${id}`),
  create: (data) => api.post("/programs", data),
};

export const cardsApi = {
  submitRequest: (data) => api.post("/cards/requests", data),
  getMyRequests: (page = 0) => api.get(`/cards/requests/my?page=${page}`),
  getCardRequests: (page = 0) => api.get(`/cards/requests/my?page=${page}`),
  getAllRequests: (page = 0) => api.get(`/cards/requests/all?page=${page}`),
  getPendingRequests: (page = 0) =>
    api.get(`/cards/requests/all?status=SUBMITTED&page=${page}`),
  reviewRequest: (id, data) => api.put(`/cards/requests/${id}/review`, data),
  cancelCardRequest: (id) => api.put(`/cards/requests/${id}/cancel`, {}),
  requestCard: (data) => api.post("/cards/requests", data),
  issueCard: (data) => api.post("/cards/issuance", data),
  activate: (id, data) => api.post(`/cards/accounts/${id}/activate`, data),
  updateStatus: (id, data) => api.put(`/cards/accounts/${id}/status`, data),
  updateLimit: (id, data) => api.put(`/cards/accounts/${id}/limit`, data),
  getById: (id) => api.get(`/cards/accounts/${id}`),
  getMyAccounts: (page = 0) => api.get(`/cards/accounts/my?page=${page}`),
  getByProgram: (pid, page = 0) =>
    api.get(`/cards/accounts/program/${pid}?page=${page}`),
};

// Controls
export const controlsApi = {
  createControl: (cardId, data) =>
    api.post(`/cards/accounts/${cardId}/controls`, data),
  getControls: (cardId) => api.get(`/cards/accounts/${cardId}/controls`),
  deleteControl: (controlId) => api.delete(`/controls/${controlId}`),
  createMCC: (programId, data) =>
    api.post(`/programs/${programId}/mcc-rules`, data),
  getMCCs: (programId) => api.get(`/programs/${programId}/mcc-rules`),
};

// Transactions
export const txnApi = {
  simulate: (data) => api.post("/transactions/simulate", data),
  getByCard: (cardId, page = 0) =>
    api.get(`/transactions/card/${cardId}?page=${page}`),
  getAll: (page = 0) => api.get(`/transactions/all?page=${page}`),
  getById: (id) => api.get(`/transactions/${id}`),
  createFeed: (data) => api.post("/transactions/feeds", data),
  attachReceipt: (data) => api.post("/transactions/receipts", data),
  uploadReceipt: (txnId, file) => {
    const formData = new FormData(); //formData is used to send files in multipart/form-data format
    formData.append("txnId", txnId);
    formData.append("file", file);
    return api.post("/transactions/receipts/upload", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });
  },
  downloadReceipt: (receiptId) =>
    api.get(`/transactions/receipts/${receiptId}/file`, {
      responseType: "blob", //blob is used to handle binary data like files in the response
    }),
};

// Expenses
export const expensesApi = {
  createLine: (data) => api.post("/expenses/lines", data),
  getMyLines: () => api.get("/expenses/lines/my"),
  createReport: (data) => api.post("/expenses/reports", data),
  submitReport: (id) => api.post(`/expenses/reports/${id}/submit`),
  decide: (id, data) => api.post(`/expenses/reports/${id}/decision`, data),
  getMyReports: (page = 0) => api.get(`/expenses/reports/my?page=${page}`),
  getPendingApprovals: (page = 0) =>
    api.get(`/expenses/reports/pending-approvals?page=${page}`),
  getById: (id) => api.get(`/expenses/reports/${id}`),
  getPolicyChecks: (id) => api.get(`/expenses/reports/${id}/policy-checks`),
};

// Statements
export const statementsApi = {
  genCard: (cardId, from, to) =>
    api.post(`/statements/cards/${cardId}/generate?from=${from}&to=${to}`),
  getCard: (cardId, page = 0) =>
    api.get(`/statements/cards/${cardId}?page=${page}`),
  genProg: (pid, from, to) =>
    api.post(`/statements/programs/${pid}/generate?from=${from}&to=${to}`),
  getProg: (pid, page = 0) =>
    api.get(`/statements/programs/${pid}?page=${page}`),
  createExp: (rid, type) => api.post(`/statements/exports/${rid}?type=${type}`),
  getExports: (page = 0) => api.get(`/statements/exports?page=${page}`),
};

// Disputes
export const disputesApi = {
  open: (data) => api.post("/disputes", data),
  updateStatus: (id, data) => api.put(`/disputes/${id}/status`, data),
  addDoc: (id, data) => api.post(`/disputes/${id}/documents`, data),
  getOpen: (page = 0) => api.get(`/disputes/open?page=${page}`),
  getMy: (page = 0) => api.get(`/disputes/my?page=${page}`),
  getDocs: (id) => api.get(`/disputes/${id}/documents`),
};

// Breaches
export const breachesApi = {
  getAll: (page = 0) => api.get(`/breaches?page=${page}`),
  dispose: (id, disposition) =>
    api.put(`/breaches/${id}/dispose?disposition=${disposition}`),
  scan: () => api.post("/breaches/scan"),
};

// Compliance
export const complianceApi = {
  createRule: (pid, data) =>
    api.post(`/compliance/programs/${pid}/rules`, data),
  getRules: (pid) => api.get(`/compliance/programs/${pid}/rules`),
  getBreaches: (page = 0) => api.get(`/compliance/breaches?page=${page}`),
  dispose: (id, data) => api.put(`/compliance/breaches/${id}/dispose`, data),
};

// Analytics
export const analyticsApi = {
  generate: (pid, orgId, period) =>
    api.post(
      `/analytics/programs/${pid}/generate?orgId=${orgId}&periodLabel=${period}`,
    ),
  getByProg: (pid, page = 0) =>
    api.get(`/analytics/programs/${pid}?page=${page}`),
  getByOrg: (orgId, page = 0) =>
    api.get(`/analytics/orgs/${orgId}?page=${page}`),
};

// Notifications
export const notifApi = {
  getAll: (page = 0) => api.get(`/notifications?page=${page}`),
  getUnread: (page = 0) => api.get(`/notifications/unread?page=${page}`),
  getCount: () => api.get("/notifications/unread/count"),
  markRead: (id) => api.put(`/notifications/${id}/read`),
  markAllRead: () => api.put("/notifications/read-all"),
};
