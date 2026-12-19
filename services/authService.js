import {
  reporterApi,
  coordinatorApi,
  technicianApi,
} from "./api";

export const loginUser = async (role, email, password) => {
  let api;

  if (role === "REPORTER") {
    api = reporterApi;
  } else if (role === "COORDINATOR") {
    api = coordinatorApi;
  } else if (role === "TECHNICIAN") {
    api = technicianApi;
  } else {
    throw new Error("Invalid user role");
  }

  const response = await api.post("/api/auth/login", {
    email,
    password,
  });

  const data = response.data;

  const token = data.token || data.accessToken;

  if (!token) {
    throw new Error("Login succeeded but the response did not contain a JWT token.");
  }

  const storageKey = `${role.toLowerCase()}Token`;

  localStorage.setItem(storageKey, token);

  localStorage.setItem(
    `${role.toLowerCase()}User`,
    JSON.stringify(data)
  );

  return data;
};

export const registerReporter = async (userData) => {
  const response = await reporterApi.post(
    "/api/auth/register",
    userData
  );

  return response.data;
};

export const logoutUser = (role) => {
  const key = role.toLowerCase();

  localStorage.removeItem(`${key}Token`);
  localStorage.removeItem(`${key}User`);
};

export const getLoggedInUser = (role) => {
  const user = localStorage.getItem(
    `${role.toLowerCase()}User`
  );

  return user ? JSON.parse(user) : null;
};