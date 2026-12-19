import { technicianApi } from "./api";

export const getAssignments = async () => {
  const response = await technicianApi.get(
    "/api/technician/assignments"
  );

  return response.data;
};

export const acceptWorkOrder = async (workOrderId) => {
  const response = await technicianApi.patch(
    `/api/technician/work-orders/${workOrderId}/accept`
  );

  return response.data;
};

export const rejectWorkOrder = async (workOrderId) => {
  const response = await technicianApi.patch(
    `/api/technician/work-orders/${workOrderId}/reject`
  );

  return response.data;
};

export const updateWorkProgress = async (workOrderId) => {
  const response = await technicianApi.patch(
    `/api/technician/work-orders/${workOrderId}/progress`
  );

  return response.data;
};

export const completeWorkOrder = async (
  workOrderId,
  completionData
) => {
  const response = await technicianApi.patch(
    `/api/technician/work-orders/${workOrderId}/complete`,
    completionData
  );

  return response.data;
};

export const getTechnicianFeedback = async () => {
  const response = await technicianApi.get(
    "/api/technician/feedback"
  );

  return response.data;
};