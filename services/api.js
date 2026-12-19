import axios from "axios";

const reporterApi = axios.create({
  baseURL: "http://localhost:8081",
  headers: {
    "Content-Type": "application/json",
  },
});

const coordinatorApi = axios.create({
  baseURL: "http://localhost:8082",
  headers: {
    "Content-Type": "application/json",
  },
});

const technicianApi = axios.create({
  baseURL: "http://localhost:8083",
  headers: {
    "Content-Type": "application/json",
  },
});

// Automatically attach the correct JWT token
reporterApi.interceptors.request.use((config) => {
  const token = localStorage.getItem("reporterToken");

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  return config;
});

coordinatorApi.interceptors.request.use((config) => {
  const token = localStorage.getItem("coordinatorToken");

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  return config;
});

technicianApi.interceptors.request.use((config) => {
  const token = localStorage.getItem("technicianToken");

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  return config;
});

export {
  reporterApi,
  coordinatorApi,
  technicianApi,
};