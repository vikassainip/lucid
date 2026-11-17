const LUCID_USER_KEY = 'lucidUser';
const LUCID_TOKEN_KEY = 'lucidToken';

function saveAuth(username, token) {
  localStorage.setItem(LUCID_USER_KEY, username);
  localStorage.setItem(LUCID_TOKEN_KEY, token);
}

function clearAuth() {
  localStorage.removeItem(LUCID_USER_KEY);
  localStorage.removeItem(LUCID_TOKEN_KEY);
}

function getToken() {
  return localStorage.getItem(LUCID_TOKEN_KEY);
}

function getAuthHeaders(extraHeaders = {}) {
  const token = getToken();
  return {
    ...extraHeaders,
    ...(token ? { Authorization: 'Bearer ' + token } : {}),
  };
}

function buildAuthUrl(url) {
  const jwtToken = getToken();
  if (!jwtToken) {
    return url;
  }

  const separator = '?';
  return `${url}${separator}token=${encodeURIComponent(jwtToken)}`;
}

function isLoggedIn() {
  return Boolean(localStorage.getItem(LUCID_USER_KEY) && localStorage.getItem(LUCID_TOKEN_KEY));
}

function requireAuth() {
  if (!isLoggedIn()) {
    clearAuth();
    window.location.replace('../pages/login.html');
    return false;
  }

  return true;
}

function redirectIfAlreadyLoggedIn() {
  if (isLoggedIn()) {
    window.location.replace('../pages/home.html');
  }
}

async function authFetch(url, options = {}) {
  const headers = getAuthHeaders(options.headers || {});
  return fetch(url, {
    ...options,
    headers,
  });
}
