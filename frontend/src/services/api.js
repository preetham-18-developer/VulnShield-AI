import axios from 'axios';

export const USE_MOCK_DATA = import.meta.env.VITE_USE_MOCK_DATA === 'true';

const statusMessages = {
  400: 'The request was invalid. Check the submitted values.',
  401: 'Authentication is required to access this resource.',
  403: 'You do not have permission to access this resource.',
  404: 'The requested resource was not found.',
  409: 'The request conflicts with the current resource state.',
  422: 'The request could not be processed with the supplied values.',
  500: 'The backend encountered an unexpected error.',
};

export class ApiFeatureUnavailableError extends Error {
  constructor(message) {
    super(message);
    this.name = 'ApiFeatureUnavailableError';
  }
}

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (!axios.isAxiosError(error)) return Promise.reject(error);

    const status = error.response?.status;
    const responseMessage = error.response?.data?.message;
    const message = typeof responseMessage === 'string' && responseMessage.trim()
      ? responseMessage
      : statusMessages[status]
        || (error.code === 'ECONNABORTED'
          ? 'The backend did not respond before the request timed out.'
          : error.response
            ? `The backend request failed${status ? ` (${status})` : ''}.`
            : 'Could not reach the backend. Check that it is running and accessible.');
    const normalized = new Error(message);
    normalized.name = 'ApiError';
    normalized.status = status;
    normalized.code = error.response?.data?.errorType || error.code;
    normalized.cause = error;
    return Promise.reject(normalized);
  },
);
