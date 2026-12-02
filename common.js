const API_BASE = 'http://127.0.0.1:8081';

// 携带 token 的 fetch 封装, 业务 API 调用统一走这里; 401 自动清会话并回登录页
async function authFetch(url, options = {}) {
  const token = sessionStorage.getItem('pms_token');
  options.headers = Object.assign({}, options.headers, {
    'Authorization': 'Bearer ' + token
  });
  const resp = await fetch(API_BASE + url, options);
  if (resp.status === 401) {
    sessionStorage.removeItem('pms_token');
    sessionStorage.removeItem('pms_user');
    location.href = 'login.html';
    throw new Error('登录已过期');
  }
  return resp.json();
}

function getSessionUser() {
  const cached = sessionStorage.getItem('pms_user');
  if (!cached) return null;
  try {
    return JSON.parse(cached);
  } catch (e) {
    return null;
  }
}

function requireLogin() {
  if (!sessionStorage.getItem('pms_token') || !getSessionUser()) {
    location.href = 'login.html';
    return false;
  }
  return true;
}

function logout() {
  sessionStorage.removeItem('pms_token');
  sessionStorage.removeItem('pms_user');
  location.href = 'login.html';
}

// 带鉴权下载 CSV 导出文件
async function downloadCsv(path, filename) {
  const token = sessionStorage.getItem('pms_token');
  const resp = await fetch(API_BASE + path, {
    headers: { 'Authorization': 'Bearer ' + token }
  });
  if (resp.status === 401) {
    logout();
    return;
  }
  if (!resp.ok) {
    alert('导出失败，请稍后重试');
    return;
  }
  const blob = await resp.blob();
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename || 'export.csv';
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
}
