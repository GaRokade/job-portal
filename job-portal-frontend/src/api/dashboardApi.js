import axiosClient from "./axiosClient";

export const getJson = (path, signal) =>
  axiosClient.get(path, { signal }).then((res) => res.data);