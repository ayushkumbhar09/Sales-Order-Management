// Address of the deployed backend (no slash at the end).
const PRODUCTION_API = 'https://autoparts-order-api.onrender.com';

const isLocal = ['localhost', '127.0.0.1'].includes(location.hostname);
export const API_URL = isLocal ? 'http://localhost:8080' : PRODUCTION_API;
