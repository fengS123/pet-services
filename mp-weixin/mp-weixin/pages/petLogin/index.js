const api = require('../../common/pet-api.js');

Page({
  data: {
    phone: '',
    code: '',
    devCode: '',
    codeText: '获取验证码',
    countdown: 0,
    sending: false,
    submitting: false
  },
  onUnload: function () {
    if (this._countdownTimer) clearInterval(this._countdownTimer);
  },
  onPhoneInput: function (e) {
    this.setData({ phone: e.detail.value });
  },
  onCodeInput: function (e) {
    this.setData({ code: e.detail.value });
  },
  startCountdown: function () {
    const that = this;
    if (that._countdownTimer) clearInterval(that._countdownTimer);
    let seconds = 60;
    that.setData({ countdown: seconds, codeText: seconds + 's 后重发' });
    that._countdownTimer = setInterval(function () {
      seconds -= 1;
      if (seconds <= 0) {
        clearInterval(that._countdownTimer);
        that._countdownTimer = null;
        that.setData({ countdown: 0, codeText: '重新获取' });
      } else {
        that.setData({ countdown: seconds, codeText: seconds + 's 后重发' });
      }
    }, 1000);
  },
  sendCode: function () {
    const that = this;
    const phone = (that.data.phone || '').trim();
    if (!/^1[3-9]\d{9}$/.test(phone)) {
      wx.showToast({ title: '请输入正确的 11 位手机号', icon: 'none' });
      return;
    }
    if (that.data.sending || that.data.countdown > 0) return;
    that.setData({ sending: true });
    api.request('/pet/user/code?phone=' + phone, { method: 'POST', auth: false })
      .then(function (data) {
        that.setData({ sending: false });
        // 演示环境后端会将验证码放进 data，方便体验；生产接入真实短信后可忽略
        if (typeof data === 'string' && data.length === 6) {
          that.setData({ code: data, devCode: data });
        }
        wx.showToast({ title: '验证码已发送', icon: 'success' });
        that.startCountdown();
      })
      .catch(function (err) {
        that.setData({ sending: false });
        api.toastError(err);
      });
  },
  doLogin: function () {
    const that = this;
    const phone = (that.data.phone || '').trim();
    const code = (that.data.code || '').trim();
    if (!/^1[3-9]\d{9}$/.test(phone)) {
      wx.showToast({ title: '请输入正确的 11 位手机号', icon: 'none' });
      return;
    }
    if (!code) {
      wx.showToast({ title: '请填写短信验证码', icon: 'none' });
      return;
    }
    if (that.data.submitting) return;
    that.setData({ submitting: true });
    api.request('/pet/user/login', { method: 'POST', data: { phone: phone, code: code }, auth: false })
      .then(function (token) {
        api.setToken(token);
        that.setData({ submitting: false });
        wx.showToast({ title: '登录成功', icon: 'success' });
        setTimeout(function () {
          const pages = getCurrentPages();
          if (pages.length > 1) {
            wx.navigateBack();
          } else {
            wx.redirectTo({ url: '/pages/petCommunity/index' });
          }
        }, 500);
      })
      .catch(function (err) {
        that.setData({ submitting: false });
        api.toastError(err);
      });
  }
});
