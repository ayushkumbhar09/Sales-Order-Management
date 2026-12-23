// After deploying the backend, put its address here (no slash at the end).
const PRODUCTION_API = 'https://YOUR-BACKEND.onrender.com';

const isLocal = ['localhost', '127.0.0.1'].includes(location.hostname);
export const API_URL = isLocal ? 'http://localhost:8080' : PRODUCTION_API;
