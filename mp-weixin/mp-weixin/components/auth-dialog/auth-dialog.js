// 自定义的“微信授权登录”弹窗。
// 现代微信不再提供 wx.getUserProfile 授权弹窗，因此：
// 用户同意授权 -> wx.login 获取 code -> POST /user/user/login -> 可选设置头像昵称 ->
// 上传头像（wx.uploadFile -> /user/user/avatar）并保存资料（POST /user/user/profile）->
// 写入 Vuex 并重载首页。头像昵称最终保存在后端 user.avatar / user.name。
var BASE_URL = 'http://localhost:8080';
var DEFAULT_AVATAR = '/static/btn_waiter_sel.png';
var DEFAULT_NICKNAME = '微信用户';

Component({
  data: {
    visible: false,
    step: 'consent',
    token: '',
    avatarUrl: '',
    nickName: '',
    errorMessage: '',
    saveError: '',
    saving: false
  },

  methods: {
    noop: function () {},

    // 由首页在没有 token 时调用，打开“微信授权登录”确认框。
    open: function () {
      this._avatarChanged = false;
      this._serverProfile = { nickName: '', avatarUrl: '' };
      this.setData({
        visible: true,
        step: 'consent',
        token: '',
        avatarUrl: '',
        nickName: '',
        errorMessage: '',
        saveError: '',
        saving: false
      });
    },

    onCancel: function () {
      if (this.data.step === 'loading' || this.data.saving) {
        return;
      }
      this.setData({ visible: false, token: '' });
    },

    onAgree: function () {
      if (this.data.step !== 'consent' && this.data.step !== 'error') {
        return;
      }
      this.startLogin();
    },

    onRetry: function () {
      this.startLogin();
    },

    // 只有点过“同意授权”才会调用 wx.login（静默获取登录凭证）。
    startLogin: function () {
      var that = this;
      this.setData({ step: 'loading', errorMessage: '', saveError: '' });
      wx.login({
        success: function (loginRes) {
          if (!loginRes || !loginRes.code) {
            that.loginFailed('未获取到微信登录凭证，请重试');
            return;
          }
          wx.request({
            url: BASE_URL + '/user/user/login',
            method: 'POST',
            timeout: 10000,
            header: {
              'content-type': 'application/json',
              'Accept': 'application/json'
            },
            data: { code: loginRes.code },
            success: function (resp) {
              var body = that.parseBody(resp.data);
              if (resp.statusCode === 200 && body.code === 1 && body.data && body.data.token) {
                var info = body.data;
                var nickName = info.nickName || '';
                var avatarUrl = info.avatarUrl || '';
                that._avatarChanged = false;
                that._serverProfile = { nickName: nickName, avatarUrl: avatarUrl };
                that.setData({
                  step: 'profile',
                  token: info.token,
                  nickName: nickName,
                  avatarUrl: avatarUrl,
                  saving: false,
                  saveError: ''
                });
                return;
              }
              that.loginFailed(body.msg || '登录失败，请重试');
            },
            fail: function () {
              that.loginFailed('网络异常，登录失败，请重试');
            }
          });
        },
        fail: function () {
          that.loginFailed('微信登录失败，请重试');
        }
      });
    },

    parseBody: function (data) {
      var body = data || {};
      if (typeof body === 'string') {
        try {
          body = JSON.parse(body);
        } catch (e) {
          body = {};
        }
      }
      return body;
    },

    loginFailed: function (message) {
      this.setData({
        step: 'error',
        errorMessage: message || '登录失败，请重试',
        token: '',
        saving: false
      });
    },

    // 新版头像能力：点击后由微信头像选择器返回临时文件路径。
    onChooseAvatar: function (e) {
      var avatarUrl = e.detail && e.detail.avatarUrl;
      if (!avatarUrl) {
        return;
      }
      this._avatarChanged = true;
      this.setData({ avatarUrl: avatarUrl, saveError: '' });
    },

    // 新版昵称能力：input type="nickname" 会展示微信昵称快捷输入。
    onNicknameInput: function (e) {
      this.setData({ nickName: (e.detail && e.detail.value) || '', saveError: '' });
    },

    // 跳过资料设置：不修改后端，使用登录接口返回的原资料（没有则用默认值）。
    onSkipProfile: function () {
      if (this.data.saving) {
        return;
      }
      var info = this._serverProfile || {};
      this.completeLogin({
        nickName: info.nickName || DEFAULT_NICKNAME,
        avatarUrl: info.avatarUrl || DEFAULT_AVATAR,
        gender: 0
      });
    },

    onSaveProfile: function () {
      var that = this;
      if (this.data.saving) {
        return;
      }
      var nickName = String(this.data.nickName || '').trim() || DEFAULT_NICKNAME;
      if (nickName.length > 20) {
        nickName = nickName.substring(0, 20);
      }
      var token = this.data.token;
      if (!token) {
        this.loginFailed('登录凭证已失效，请重试');
        return;
      }
      this.setData({ saving: true, saveError: '' });

      var saveProfile = function (avatarUrl) {
        var payload = { nickName: nickName };
        if (avatarUrl) {
          payload.avatarUrl = avatarUrl;
        }
        wx.request({
          url: BASE_URL + '/user/user/profile',
          method: 'POST',
          timeout: 10000,
          header: {
            'content-type': 'application/json',
            'Accept': 'application/json',
            'authentication': token
          },
          data: payload,
          success: function (resp) {
            var body = that.parseBody(resp.data);
            if (resp.statusCode === 401) {
              that.loginFailed('登录已过期，请重新授权');
              return;
            }
            if (resp.statusCode === 200 && body.code === 1 && body.data) {
              var profile = {
                nickName: body.data.nickName || nickName,
                avatarUrl: body.data.avatarUrl || avatarUrl || '',
                gender: 0
              };
              that.setData({ saving: false });
              that.completeLogin(profile);
            } else {
              that.saveFailed(body.msg || '保存失败，请重试');
            }
          },
          fail: function () {
            that.saveFailed('网络异常，保存失败，请重试');
          }
        });
      };

      if (this._avatarChanged && this.data.avatarUrl) {
        // 先上传头像文件，成功拿到后端可访问的 URL 后，再保存昵称和头像地址。
        this.uploadAvatar(this.data.avatarUrl, token).then(function (uploadedUrl) {
          that._avatarChanged = false;
          that.setData({ avatarUrl: uploadedUrl });
          saveProfile(uploadedUrl);
        }).catch(function (err) {
          if (err && err.unauthorized) {
            that.loginFailed('登录已过期，请重新授权');
          } else {
            that.saveFailed((err && err.message) || '头像上传失败，请重试');
          }
        });
      } else {
        saveProfile(this.data.avatarUrl || '');
      }
    },

    uploadAvatar: function (filePath, token) {
      return new Promise(function (resolve, reject) {
        wx.uploadFile({
          url: BASE_URL + '/user/user/avatar',
          filePath: filePath,
          name: 'file',
          timeout: 20000,
          header: { 'authentication': token },
          success: function (resp) {
            var body = {};
            try {
              body = typeof resp.data === 'string' ? JSON.parse(resp.data) : (resp.data || {});
            } catch (e) {
              body = {};
            }
            if (resp.statusCode === 401) {
              reject({ unauthorized: true });
              return;
            }
            if (resp.statusCode === 200 && body.code === 1 && body.data) {
              resolve(body.data);
            } else {
              reject(new Error(body.msg || '头像上传失败，请重试'));
            }
          },
          fail: function () {
            reject(new Error('网络异常，头像上传失败，请重试'));
          }
        });
      });
    },

    saveFailed: function (message) {
      var text = message || '保存失败，请重试';
      this.setData({ saving: false, saveError: text });
      wx.showToast({ title: text, icon: 'none' });
    },

    completeLogin: function (profile) {
      var token = this.data.token;
      if (!token) {
        this.loginFailed('登录凭证已失效，请重试');
        return;
      }
      var app = getApp();
      var store = app && app.$vm && app.$vm.$store;
      if (!store) {
        this.loginFailed('登录状态异常，请重新进入小程序');
        return;
      }
      try {
        var userInfo = {
          nickName: profile.nickName || DEFAULT_NICKNAME,
          avatarUrl: profile.avatarUrl || DEFAULT_AVATAR,
          gender: profile.gender || 0
        };
        store.commit('setToken', token);
        store.commit('setBaseUserInfo', userInfo);
      } catch (e) {
        this.loginFailed('保存登录状态失败，请重试');
        return;
      }
      this.setData({ visible: false, token: '' });
      // Vuex 的 token 已设置；重载首页后 onLoad 会跳过授权弹窗，onShow 会执行 init()。
      wx.reLaunch({
        url: '/pages/index/index',
        fail: function () {
          wx.showToast({ title: '登录成功', icon: 'success' });
        }
      });
    }
  }
});
