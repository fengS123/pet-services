// 萌宠之家社区功能公共请求封装（使用 /pet/** 后端接口）
const BASE_URL = 'http://localhost:8080';
const TOKEN_KEY = 'petToken';

function getToken() {
  try { return wx.getStorageSync(TOKEN_KEY) || ''; } catch (e) { return ''; }
}

function setToken(token) {
  wx.setStorageSync(TOKEN_KEY, token || '');
}

function clearToken() {
  try { wx.removeStorageSync(TOKEN_KEY); } catch (e) {}
}

function request(path, options) {
  options = options || {};
  const method = options.method || 'GET';
  const auth = options.auth !== false;
  const header = { 'Content-Type': 'application/json' };
  const token = getToken();
  if (auth && token) header.authorization = token;
  return new Promise(function (resolve, reject) {
    wx.request({
      url: BASE_URL + path,
      method: method,
      data: options.data,
      header: header,
      timeout: 15000,
      success: function (res) {
        const body = res.data || {};
        if (res.statusCode === 401) {
          if (auth) clearToken();
          reject({ code: 401, message: '登录已过期，请重新登录' });
          return;
        }
        if (res.statusCode >= 200 && res.statusCode < 300 && body.success === true) {
          resolve(body.data);
        } else {
          reject({ code: body.code || res.statusCode, message: body.errorMsg || body.msg || '请求失败，请稍后再试' });
        }
      },
      fail: function () {
        reject({ message: '网络连接失败，请确认后端服务已启动' });
      }
    });
  });
}

function toastError(err) {
  wx.showToast({ title: (err && err.message) ? err.message : '操作失败', icon: 'none', duration: 2500 });
}

function toDateTimeText(value) {
  if (!value) return '';
  return String(value).replace('T', ' ').slice(0, 16);
}

function truncate(text, len) {
  text = text || '';
  return text.length > len ? text.slice(0, len) + '...' : text;
}

module.exports = {
  BASE_URL: BASE_URL,
  TOKEN_KEY: TOKEN_KEY,
  getToken: getToken,
  setToken: setToken,
  clearToken: clearToken,
  request: request,
  toastError: toastError,
  toDateTimeText: toDateTimeText,
  truncate: truncate
};
