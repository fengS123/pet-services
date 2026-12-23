const api = require('../../common/pet-api.js');

const DEFAULT_X = 116.397;
const DEFAULT_Y = 39.908;

function mapBlog(blog) {
  const images = (blog.images || '').split(',').filter(Boolean);
  return Object.assign({}, blog, {
    cover: images[0] || '',
    imageCount: images.length,
    excerpt: api.truncate(blog.content || '', 52),
    timeText: api.toDateTimeText(blog.createTime),
    authorName: blog.name || '萌宠达人'
  });
}

Page({
  data: {
    user: null,
    tab: 'hot',
    loadingHot: false,
    hotList: [],
    loadingShops: false,
    shopList: [],
    loadingVouchers: false,
    voucherList: [],
    buyingId: 0,
    loadingFeed: false,
    feedList: [],
    feedFinished: false,
    loadingSign: false,
    signCount: 0,
    uv: 0
  },

  onLoad: function () {
    this.loadUser();
    this.loadHot();
    this.loadUv();
  },

  onShow: function () {
    this.loadUser();
    if (this.data.tab === 'me' && api.getToken()) this.loadSignCount();
    if (this.data.tab === 'feed' && api.getToken() && !this.data.feedList.length) this.loadFeed(true);
  },

  onPullDownRefresh: function () {
    var that = this;
    if (that.data.tab === 'hot') that.loadHot();
    if (that.data.tab === 'shops') that.loadShops();
    if (that.data.tab === 'vouchers') that.loadVouchers();
    if (that.data.tab === 'feed') that.loadFeed(true);
    if (that.data.tab === 'me') { that.loadSignCount(); that.loadUv(); }
    that.loadUser();
    setTimeout(function () { wx.stopPullDownRefresh(); }, 600);
  },

  onReachBottom: function () {
    if (this.data.tab === 'feed' && this.data.user && !this.data.loadingFeed && !this.data.feedFinished) {
      this.loadFeed(false);
    }
  },

  onShareAppMessage: function () {
    return { title: '萌宠之家 · 发现附近好店，分享养宠日常', path: '/pages/petCommunity/index' };
  },

  loadUser: function () {
    var that = this;
    if (!api.getToken()) {
      that.setData({ user: null });
      return;
    }
    api.request('/pet/user/me').then(function (user) {
      that.setData({ user: user });
    }).catch(function (err) {
      if (err && err.code === 401) that.setData({ user: null });
    });
  },

  goLogin: function () {
    wx.navigateTo({ url: '/pages/petLogin/index' });
  },

  logout: function () {
    var that = this;
    api.request('/pet/user/logout', { method: 'POST' }).catch(function () {}).then(function () {
      api.clearToken();
      that.setData({ user: null, feedList: [], feedFinished: false, signCount: 0 });
      wx.showToast({ title: '已退出登录', icon: 'success' });
    });
  },

  switchTab: function (e) {
    var tab = e.currentTarget.dataset.tab;
    this.setData({ tab: tab });
    if (tab === 'hot') this.loadHot();
    if (tab === 'shops') this.loadShops();
    if (tab === 'vouchers') this.loadVouchers();
    if (tab === 'feed') this.loadFeed(true);
    if (tab === 'me') { this.loadUv(); if (api.getToken()) this.loadSignCount(); }
  },

  loadHot: function () {
    var that = this;
    that.setData({ loadingHot: true });
    api.request('/pet/blog/hot?current=1', { auth: false }).then(function (list) {
      var mapped = (list || []).map(mapBlog);
      that.setData({ hotList: mapped, loadingHot: false });
      if (!api.getToken() || !mapped.length) return;
      var ids = [];
      mapped.forEach(function (b) { if (ids.indexOf(b.userId) < 0) ids.push(b.userId); });
      return Promise.all(ids.map(function (id) {
        return api.request('/pet/follow/or/not/' + id).then(function (yes) { return { id: id, followed: !!yes }; }).catch(function () { return { id: id, followed: false }; });
      })).then(function (states) {
        var map = {};
        states.forEach(function (s) { map[s.id] = s.followed; });
        var list2 = that.data.hotList.map(function (b) { b.followed = !!map[b.userId]; return b; });
        that.setData({ hotList: list2 });
      });
    }).catch(function (err) {
      that.setData({ loadingHot: false });
      api.toastError(err);
    });
  },

  followAuthor: function (e) {
    var that = this;
    if (!api.getToken()) { that.goLogin(); return; }
    var id = e.currentTarget.dataset.id;
    that.setData({});
    api.request('/pet/follow/or/not/' + id).then(function (yes) {
      return api.request('/pet/follow/' + id + '/' + (yes ? 'false' : 'true'), { method: 'PUT' }).then(function () {
        var list = that.data.hotList.map(function (b) {
          if (String(b.userId) === String(id)) b.followed = !yes;
          return b;
        });
        that.setData({ hotList: list });
        wx.showToast({ title: yes ? '已取消关注' : '关注成功，去关注流看看吧', icon: 'none' });
      });
    }).catch(function (err) { api.toastError(err); });
  },

  loadShops: function () {
    var that = this;
    that.setData({ loadingShops: true });
    return api.request('/pet/shop-type/list', { auth: false }).then(function (types) {
      var typeMap = {};
      (types || []).forEach(function (t) { typeMap[t.id] = t.name; });
      return Promise.all((types || []).map(function (t) {
        return api.request('/pet/shop/of/type?typeId=' + t.id + '&current=1&x=' + DEFAULT_X + '&y=' + DEFAULT_Y, { auth: false })
          .then(function (list) { return list || []; }).catch(function () { return []; });
      })).then(function (groups) {
        var shops = [];
        groups.forEach(function (arr) {
          arr.forEach(function (s) {
            s.typeName = typeMap[s.typeId] || '萌宠门店';
            s.scoreText = s.score ? (s.score / 10).toFixed(1) : '5.0';
            if (s.distance !== undefined && s.distance !== null) {
              var d = Number(s.distance);
              s.distanceText = d >= 1000 ? (d / 1000).toFixed(1) + 'km' : Math.round(d) + 'm';
            } else {
              s.distanceText = '';
            }
            shops.push(s);
          });
        });
        shops.sort(function (a, b) { return (a.distance || 0) - (b.distance || 0); });
        that.setData({ shopList: shops, loadingShops: false });
        return shops;
      });
    }).catch(function (err) {
      that.setData({ loadingShops: false });
      api.toastError(err);
    });
  },

  loadVouchers: function () {
    var that = this;
    that.setData({ loadingVouchers: true });
    var ensure = that.data.shopList.length ? Promise.resolve(that.data.shopList) : that.loadShops().then(function () { return that.data.shopList; });
    ensure.then(function (shops) {
      var nameMap = {};
      shops.forEach(function (s) { nameMap[s.id] = s.name; });
      var ids = shops.map(function (s) { return s.id; });
      return Promise.all(ids.map(function (id) {
        return api.request('/pet/voucher/list/' + id, { auth: false }).then(function (list) { return list || []; }).catch(function () { return []; });
      })).then(function (groups) {
        var vouchers = [];
        groups.forEach(function (arr) {
          arr.forEach(function (v) {
            v.payText = (v.payValue / 100).toFixed(2);
            v.actualText = (v.actualValue / 100).toFixed(2);
            v.shopName = nameMap[v.shopId] || ('萌宠之家门店 #' + v.shopId);
            v.endText = api.toDateTimeText(v.endTime);
            vouchers.push(v);
          });
        });
        vouchers.sort(function (a, b) { return (a.type === 1 ? 0 : 1) - (b.type === 1 ? 0 : 1); });
        that.setData({ voucherList: vouchers, loadingVouchers: false });
      });
    }).catch(function (err) {
      that.setData({ loadingVouchers: false });
      api.toastError(err);
    });
  },

  buyVoucher: function (e) {
    var that = this;
    if (!api.getToken()) { that.goLogin(); return; }
    if (that.data.buyingId) return;
    var id = e.currentTarget.dataset.id;
    that.setData({ buyingId: id });
    api.request('/pet/voucher-order/seckill/' + id, { method: 'POST' }).then(function () {
      that.setData({ buyingId: 0 });
      wx.showModal({
        title: '抢券成功 🎉',
        content: '秒杀订单已创建，优惠券稍后可在订单中查看。',
        showCancel: false
      });
      setTimeout(function () { that.loadVouchers(); }, 900);
    }).catch(function (err) {
      that.setData({ buyingId: 0 });
      api.toastError(err);
    });
  },

  loadFeed: function (reset) {
    var that = this;
    if (!api.getToken()) {
      that.setData({ feedList: [], feedFinished: true });
      return;
    }
    if (that.data.loadingFeed) return;
    var lastId = reset ? Date.now() + 60000 : that.data.feedLastId;
    var offset = reset ? 0 : (that.data.feedOffset || 0);
    that.setData({ loadingFeed: true });
    api.request('/pet/blog/of/follow?lastId=' + lastId + '&offset=' + offset).then(function (page) {
      var list = [];
      var minTime = 0;
      var nextOffset = 0;
      if (page && page.list) {
        list = page.list.map(mapBlog);
        minTime = page.minTime;
        nextOffset = page.offset;
      }
      var newList = reset ? list : that.data.feedList.concat(list);
      var finished = !list.length || list.length < 2;
      that.setData({
        feedList: newList,
        feedLastId: minTime,
        feedOffset: nextOffset,
        feedFinished: finished || newList.length >= 50,
        loadingFeed: false
      });
      if (reset) that.loadUser();
    }).catch(function (err) {
      that.setData({ loadingFeed: false });
      if (err && err.code === 401) that.setData({ user: null, feedList: [] });
      else api.toastError(err);
    });
  },

  goBlogEdit: function () {
    if (!api.getToken()) { this.goLogin(); return; }
    wx.navigateTo({ url: '/pages/petBlogEdit/index' });
  },

  loadUv: function () {
    var that = this;
    api.request('/pet/stats/uv', { auth: false }).then(function (data) {
      that.setData({ uv: (data && data.uv) || 0 });
    }).catch(function () {});
  },

  loadSignCount: function () {
    var that = this;
    if (!api.getToken()) return;
    api.request('/pet/user/sign/count').then(function (count) {
      that.setData({ signCount: count || 0 });
    }).catch(function (err) {
      if (err && err.code === 401) that.setData({ user: null });
    });
  },

  sign: function () {
    var that = this;
    if (!api.getToken()) { that.goLogin(); return; }
    if (that.data.loadingSign) return;
    that.setData({ loadingSign: true });
    api.request('/pet/user/sign', { method: 'POST' }).then(function () {
      that.setData({ loadingSign: false });
      wx.showToast({ title: '签到成功 🐾', icon: 'success' });
      that.loadSignCount();
    }).catch(function (err) {
      that.setData({ loadingSign: false });
      api.toastError(err);
    });
  }
});
