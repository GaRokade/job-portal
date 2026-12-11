import axios from "axios";

export const isCanceled = (error) => axios.isCancel(error);

/** Turns any Axios error into { message, fieldErrors, status } using our ApiError shape. */
export function getErrorInfo(error) {
  if (!error?.response) {
    return {
      message: "Cannot reach the server. Check that the backend is running.",
      fieldErrors: {},
      status: null,
    };
  }
  const data = error.response.data;
  return {
    message: (typeof data === "object" && data?.message) || "Something went wrong. Please try again.",
    fieldErrors: (typeof data === "object" && data?.errors) || {},
    status: error.response.status,
  };
}