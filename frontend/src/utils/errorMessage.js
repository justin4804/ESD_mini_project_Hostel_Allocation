/** Turns any axios error into a readable message, using the backend's ErrorResponse when present. */
export function errorMessage(err) {
  const data = err?.response?.data;
  if (data?.fieldErrors && Object.keys(data.fieldErrors).length > 0) {
    return Object.values(data.fieldErrors).join(' ');
  }
  if (data?.message) return data.message;
  if (err?.response) return `Request failed (HTTP ${err.response.status}).`;
  if (err?.request) return 'Cannot reach the server. Please check that the backend is running.';
  return 'Something went wrong.';
}

export const errorCode = (err) => err?.response?.data?.error;
