const api = require('../../common/pet-api.js');

Page({
  data: {
    id: 0,
    hasToken: false,
    loading: true,
    errorText: '',
    blog: null,
    images: [],
    galleryImages: [],
    likes: [],
    followed: false,
    liking: false,
    following: false
  },

  onLoad: function (options) {
    this.setData({ id: Number(options.id || 0) });
  },

  onShow: function () {
    this.setData({ hasToken: !!api.getToken() });
    if (this.data.id) this.loadBlog();
  },

  loadBlog: function () {
    var that = this;
    that.setData({ loading: !that.data.blog, errorText: '' });
    api.request('/pet/blog/' + that.data.id).then(function (blog) {
      if (!blog) { that.setData({ loading: false, errorText: '这篇笔记不存在或已被删除' }); return; }
      var images = (blog.images || '').split(',').filter(Boolean);
      blog.timeText = api.toDateTimeText(blog.createTime);
      blog.liked = blog.liked || 0;
      blog.name = blog.name || '萌宠达人';
      that.setData({ blog: blog, images: images, galleryImages: images.slice(1), loading: false });
      if (api.getToken()) {
        that.loadLikes();
        that.loadFollowState(blog.userId);
      } else {
        that.setData({ likes: [], followed: false });
      }
    }).catch(function (err) {
      that.setData({ loading: false, errorText: err.message || '笔记加载失败' });
    });
  },

  loadLikes: function () {
    var that = this;
    api.request('/pet/blog/likes/' + that.data.id).then(function (list) {
      that.setData({ likes: list || [] });
    }).catch(function () {});
  },

  loadFollowState: function (userId) {
    var that = this;
    api.request('/pet/follow/or/not/' + userId).then(function (yes) {
      that.setData({ followed: !!yes });
    }).catch(function () {});
  },

  previewImage: function (e) {
    const current = e.currentTarget.dataset.src || (this.data.images && this.data.images[0]) || '';
    const urls = this.data.images || [];
    if (!urls.length) return;
    wx.previewImage({ current: current, urls: urls });
  },

  goLogin: function () {
    wx.navigateTo({ url: '/pages/petLogin/index' });
  },

  goCommunity: function () {
    const pages = getCurrentPages();
    if (pages.length > 1) wx.navigateBack(); else wx.redirectTo({ url: '/pages/petCommunity/index' });
  },

  toggleLike: function () {
    var that = this;
    if (!api.getToken()) { that.goLogin(); return; }
    if (that.data.liking || !that.data.blog) return;
    var wasLiked = that.data.blog.isLike;
    that.setData({ liking: true });
    api.request('/pet/blog/like/' + that.data.id, { method: 'PUT' }).then(function () {
      that.setData({ liking: false });
      wx.showToast({ title: wasLiked ? '已取消点赞' : '点赞成功', icon: 'success' });
      that.loadBlog();
    }).catch(function (err) {
      that.setData({ liking: false });
      api.toastError(err);
    });
  },

  toggleFollow: function () {
    var that = this;
    if (!api.getToken()) { that.goLogin(); return; }
    if (!that.data.blog || that.data.following) return;
    var next = !that.data.followed;
    that.setData({ following: true });
    api.request('/pet/follow/' + that.data.blog.userId + '/' + next, { method: 'PUT' }).then(function () {
      that.setData({ following: false, followed: next });
      wx.showToast({ title: next ? '关注成功' : '已取消关注', icon: 'none' });
    }).catch(function (err) {
      that.setData({ following: false });
      api.toastError(err);
    });
  }
});
