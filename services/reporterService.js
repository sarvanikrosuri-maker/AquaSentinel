import { reporterApi } from "./api";

export const submitComplaint = async (formData) => {
  const response = await reporterApi.post(
    "/api/reporter/issues",
    formData
  );

  return response.data;
};

export const getReporterComplaints = async (reporterId) => {
  const response = await reporterApi.get(
    `/api/reporter/issues/${reporterId}`
  );

  return response.data;
};

export const getComplaintDetails = async (reporterId, issueId) => {
  const response = await reporterApi.get(
    `/api/reporter/issues/${reporterId}/${issueId}`
  );

  return response.data;
};

export const getComplaintTimeline = async (issueId, reporterId) => {
  const response = await reporterApi.get(
    `/api/reporter/issues/${issueId}/timeline`,
    {
      params: { reporterId },
    }
  );

  return response.data;
};

export const uploadComplaintMedia = async (
  issueId,
  reporterId,
  file
) => {
  const formData = new FormData();
  formData.append("file", file);

  const response = await reporterApi.post(
    `/api/reporter/issues/${issueId}/media`,
    formData,
    {
      params: { reporterId },
      headers: {
        "Content-Type": "multipart/form-data",
      },
    }
  );

  return response.data;
};

export const getReporterNotifications = async (reporterId) => {
  const response = await reporterApi.get(
    `/api/reporter/notifications/${reporterId}`
  );

  return response.data;
};

export const markNotificationRead = async (
  notificationId,
  reporterId
) => {
  const response = await reporterApi.patch(
    `/api/reporter/notifications/${notificationId}/read`,
    null,
    {
      params: { reporterId },
    }
  );

  return response.data;
};

export const submitFeedback = async (feedback) => {
  const response = await reporterApi.post(
    "/api/reporter/feedback",
    feedback
  );

  return response.data;
};

export const getReporterFeedback = async (reporterId) => {
  const response = await reporterApi.get(
    `/api/reporter/feedback/${reporterId}`
  );

  return response.data;
};

export const getPendingFeedback = async (reporterId) => {
  const response = await reporterApi.get(
    `/api/reporter/feedback/pending/${reporterId}`
  );

  return response.data;
};