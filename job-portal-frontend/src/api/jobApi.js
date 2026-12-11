import axiosClient from "./axiosClient";

export const searchJobs = (params, signal) =>
  axiosClient.get("/jobs", { params, signal }).then((res) => res.data);

export const getJob = (id, signal) =>
  axiosClient.get(`/jobs/${id}`, { signal }).then((res) => res.data);