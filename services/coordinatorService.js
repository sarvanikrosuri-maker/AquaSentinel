import { coordinatorApi } from "./api";

export const getReporters = async () => {
  const response = await coordinatorApi.get("/api/reporters");
  return response.data;
};

export const getTechnicians = async () => {
  const response = await coordinatorApi.get("/api/technicians");
  return response.data;
};

export const getAllIssues = async () => {
  const response = await coordinatorApi.get("/api/issues");
  return response.data;
};

export const getIssueDetails = async (issueId) => {
  const response = await coordinatorApi.get(
    `/api/issues/${issueId}`
  );

  return response.data;
};

export const reviewIssue = async (
  issueId,
  decision,
  coordinatorId
) => {
  const response = await coordinatorApi.put(
    `/api/issues/${issueId}/review`,
    null,
    {
      params: { decision, coordinatorId },
    }
  );

  return response.data;
};

export const updatePriority = async (issueId, priority) => {
  const response = await coordinatorApi.put(
    `/api/issues/${issueId}/priority`,
    null,
    {
      params: { priority },
    }
  );

  return response.data;
};

export const assignTechnician = async (issueId, technicianId) => {
  const response = await coordinatorApi.post(
    `/api/work-orders/issues/${issueId}/assignments`,
    null,
    {
      params: { technicianId },
    }
  );

  return response.data;
};

export const getWorkOrders = async () => {
  const response = await coordinatorApi.get("/api/work-orders");
  return response.data;
};

export const updateWorkOrderStatus = async (
  workOrderId,
  status
) => {
  const response = await coordinatorApi.patch(
    `/api/work-orders/${workOrderId}/status`,
    { status }
  );

  return response.data;
};

export const getNotifications = async (userId) => {
  const response = await coordinatorApi.get(
    `/api/notifications/${userId}`
  );

  return response.data;
};

export const markCoordinatorNotificationRead = async (
  notificationId
) => {
  const response = await coordinatorApi.patch(
    `/api/notifications/${notificationId}/read`
  );

  return response.data;
};

export const getFeedback = async () => {
  const response = await coordinatorApi.get("/api/feedback");
  return response.data;
};

export const getOverviewReport = async () => {
  const response = await coordinatorApi.get("/api/reports/overview");
  return response.data;
};

export const getTechnicianReport = async () => {
  const response = await coordinatorApi.get("/api/reports/technicians");
  return response.data;
};

export const getFeedbackReport = async () => {
  const response = await coordinatorApi.get("/api/reports/feedback");
  return response.data;
};