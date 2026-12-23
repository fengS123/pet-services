const api = require('../../common/pet-api.js');

Page({
  data: {
    hasToken: false,
    title: '',
    content: '',
    images: [],
    uploading: false,
    submitting: false,
    shopNames: [],
    shopIds: [],
    shopIndex: 0,
    selectedShopName: '',
    presetImages: [
      { name: '洗护 SPA', url: api.BASE_URL + '/uploads/avatar/pet/pet-58.png' },
      { name: '上门洗澡', url: api.BASE_URL + '/uploads/avatar/pet/pet-62.png' },
      { name: '精剪造型', url: api.BASE_URL + '/uploads/avatar/pet/pet-65.png' },
      { name: '狗粮零食', url: api.BASE_URL + '/uploads/avatar/pet/pet-49.png' }
    ]
  },

  onLoad: function () {
    this.loadShops();
  },

  onShow: function () {
    this.setData({ hasToken: !!api.getToken() });
  },

  goLogin: function () {
    wx.navigateTo({ url: '/pages/petLogin/index' });
  },

  goBack: function () {
    wx.navigateBack();
  },

  loadShops: function () {
    var that = this;
    api.request('/pet/shop-type/list', { auth: false }).then(function (types) {
      return Promise.all((types || []).map(function (t) {
        return api.request('/pet/shop/of/type?typeId=' + t.id + '&current=1', { auth: false })
          .then(function (list) { return list || []; }).catch(function () { return []; });
      }));
    }).then(function (groups) {
      var seen = {};
      var names = [];
      var ids = [];
      groups.forEach(function (arr) {
        arr.forEach(function (s) {
          if (!seen[s.id]) {
            seen[s.id] = true;
            names.push(s.name);
            ids.push(s.id);
          }
        });
      });
      that.setData({
        shopNames: names,
        shopIds: ids,
        shopIndex: 0,
        selectedShopName: names[0] || ''
      });
    }).catch(function () {});
  },

  onShopChange: function (e) {
    var index = Number(e.detail.value);
    this.setData({ shopIndex: index, selectedShopName: this.data.shopNames[index] || '' });
  },

  onTitleInput: function (e) { this.setData({ title: e.detail.value }); },
  onContentInput: function (e) { this.setData({ content: e.detail.value }); },

  choosePreset: function (e) {
    var url = e.currentTarget.dataset.url;
    this.setData({ images: url ? [url] : [] });
  },

  chooseImage: function () {
    var that = this;
    if (!api.getToken()) { that.goLogin(); return; }
    if (that.data.uploading) return;
    if (that.data.images.length >= 3) {
      wx.showToast({ title: '最多选择 3 张配图', icon: 'none' });
      return;
    }
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: function (res) {
        var path = res.tempFiles && res.tempFiles[0] && res.tempFiles[0].tempFilePath;
        if (path) that.uploadImage(path);
      }
    });
  },

  uploadImage: function (filePath) {
    var that = this;
    that.setData({ uploading: true });
    wx.uploadFile({
      url: api.BASE_URL + '/pet/upload/blog',
      filePath: filePath,
      name: 'file',
      header: { authorization: api.getToken() },
      success: function (res) {
        try {
          var body = JSON.parse(res.data);
          if (body.success && body.data) {
            var url = body.data.indexOf('http') === 0 ? body.data : api.BASE_URL + body.data;
            var images = that.data.images.concat([url]);
            that.setData({ images: images, uploading: false });
            wx.showToast({ title: '图片上传成功', icon: 'success' });
          } else {
            that.setData({ uploading: false });
            wx.showToast({ title: body.errorMsg || '图片上传失败', icon: 'none' });
          }
        } catch (e) {
          that.setData({ uploading: false });
          wx.showToast({ title: '图片上传失败', icon: 'none' });
        }
      },
      fail: function () {
        that.setData({ uploading: false });
        wx.showToast({ title: '图片上传失败', icon: 'none' });
      }
    });
  },

  submit: function () {
    var that = this;
    if (!api.getToken()) { that.goLogin(); return; }
    var title = (that.data.title || '').trim();
    var content = (that.data.content || '').trim();
    if (title.length < 4) {
      wx.showToast({ title: '标题至少写 4 个字哦', icon: 'none' });
      return;
    }
    if (content.length < 10) {
      wx.showToast({ title: '内容至少写 10 个字哦', icon: 'none' });
      return;
    }
    if (!that.data.shopIds.length) {
      wx.showToast({ title: '门店加载中，请稍后再试', icon: 'none' });
      return;
    }
    if (that.data.submitting) return;
    that.setData({ submitting: true });
    var images = that.data.images.length ? that.data.images.join(',') : api.BASE_URL + '/uploads/avatar/pet/pet-65.png';
    api.request('/pet/blog', {
      method: 'POST',
      data: {
        shopId: that.data.shopIds[that.data.shopIndex],
        title: title,
        content: content,
        images: images
      }
    }).then(function (id) {
      that.setData({ submitting: false });
      wx.showToast({ title: '笔记发布成功', icon: 'success' });
      setTimeout(function () {
        wx.redirectTo({ url: '/pages/petBlogDetail/index?id=' + id });
      }, 600);
    }).catch(function (err) {
      that.setData({ submitting: false });
      api.toastError(err);
    });
  }
});
