/* 萌宠之家管理端增强：全站大图查看器 + 侧边栏社区入口（不改动 Vue 业务代码） */
(function () {
  if (window.__petUiEnhanceLoaded) return;
  window.__petUiEnhanceLoaded = true;

  let box = null, imageEl = null, counterEl = null, thumbsEl = null;
  let urls = [], currentIndex = 0;

  function initLightbox() {
    if (box) return;
    box = document.createElement('div');
    box.className = 'pet-lightbox';
    box.setAttribute('role', 'dialog');
    box.setAttribute('aria-label', '照片查看器');
    box.innerHTML = '<div class="pet-lightbox-stage">' +
      '<button type="button" class="pet-lightbox-close" aria-label="关闭">×</button>' +
      '<img class="pet-lightbox-image" alt="查看照片">' +
      '<div class="pet-lightbox-bar">' +
      '<button type="button" class="pet-lightbox-btn pet-lightbox-prev" aria-label="上一张">‹</button>' +
      '<div class="pet-lightbox-counter"></div>' +
      '<button type="button" class="pet-lightbox-btn pet-lightbox-next" aria-label="下一张">›</button>' +
      '</div>' +
      '<div class="pet-lightbox-thumbs"></div>' +
      '<div class="pet-lightbox-hint">滚轮或方向键切换照片 · Esc 关闭</div>' +
      '</div>';
    document.body.appendChild(box);
    imageEl = box.querySelector('.pet-lightbox-image');
    counterEl = box.querySelector('.pet-lightbox-counter');
    thumbsEl = box.querySelector('.pet-lightbox-thumbs');
    box.querySelector('.pet-lightbox-close').addEventListener('click', closeGallery);
    box.querySelector('.pet-lightbox-prev').addEventListener('click', function () { move(-1); });
    box.querySelector('.pet-lightbox-next').addEventListener('click', function () { move(1); });
    thumbsEl.addEventListener('click', function (e) {
      const t = e.target.closest('.pet-lightbox-thumb');
      if (t) { currentIndex = Number(t.dataset.index); render(); }
    });
    box.addEventListener('click', function (e) { if (e.target === box) closeGallery(); });
    box.addEventListener('wheel', function (e) {
      if (!box.classList.contains('open')) return;
      e.preventDefault();
      if (Math.abs(e.deltaY) > Math.abs(e.deltaX)) move(e.deltaY > 0 ? 1 : -1);
      else move(e.deltaX > 0 ? 1 : -1);
    }, { passive: false });
    let touchStartX = null;
    box.addEventListener('touchstart', function (e) { touchStartX = e.touches[0].clientX; }, { passive: true });
    box.addEventListener('touchend', function (e) {
      if (touchStartX === null || !box.classList.contains('open')) return;
      const dx = e.changedTouches[0].clientX - touchStartX;
      touchStartX = null;
      if (Math.abs(dx) > 46) move(dx < 0 ? 1 : -1);
    }, { passive: true });
  }

  function normalizeGallery(gallery) {
    if (Array.isArray(gallery)) return gallery.filter(Boolean);
    return String(gallery || '').split(',').map(function (s) { return s.trim(); }).filter(Boolean);
  }

  function openGallery(gallery, current) {
    initLightbox();
    urls = normalizeGallery(gallery);
    if (!urls.length) return;
    const wanted = current || urls[0];
    currentIndex = Math.max(0, urls.indexOf(wanted));
    if (urls.indexOf(wanted) < 0) currentIndex = 0;
    box.classList.add('open');
    document.body.classList.add('pet-lightbox-open');
    render();
  }

  function closeGallery() {
    if (!box) return;
    box.classList.remove('open');
    document.body.classList.remove('pet-lightbox-open');
  }

  function move(step) {
    if (!urls.length) return;
    currentIndex = (currentIndex + step + urls.length) % urls.length;
    render();
  }

  function render() {
    if (!box || !urls.length) return;
    imageEl.src = urls[currentIndex];
    counterEl.textContent = (currentIndex + 1) + ' / ' + urls.length;
    thumbsEl.innerHTML = urls.map(function (url, i) {
      return '<img class="pet-lightbox-thumb ' + (i === currentIndex ? 'active' : '') + '" data-index="' + i + '" src="' + url.replace(/"/g, '&quot;') + '" alt="照片 ' + (i + 1) + '">';
    }).join('');
    const prev = box.querySelector('.pet-lightbox-prev');
    const next = box.querySelector('.pet-lightbox-next');
    prev.style.visibility = urls.length > 1 ? 'visible' : 'hidden';
    next.style.visibility = urls.length > 1 ? 'visible' : 'hidden';
    thumbsEl.style.display = urls.length > 1 ? 'flex' : 'none';
  }

  function openImageFromElement(img) {
    if (img.closest('.pet-lightbox')) return;
    if (img.dataset.petNoPreview === '1') return;
    const galleryAttr = img.dataset.petGallery;
    const src = img.dataset.petCurrent || img.currentSrc || img.src;
    if (galleryAttr) { openGallery(galleryAttr, src); return; }
    const inAdminMain = img.closest('#app .app-main');
    const isPetConsole = location.pathname.indexOf('pet-admin.html') >= 0;
    if (!inAdminMain && !isPetConsole) return;
    if (img.clientWidth < 30 || img.clientHeight < 30) return;
    if (!src || src.indexOf('data:image') === 0) return;
    openGallery([src], src);
  }

  function ensureSidebarEntry() {
    if (location.pathname.indexOf('pet-admin.html') >= 0) return;
    const menu = document.querySelector('.sidebar-container .el-menu');
    if (!menu || menu.querySelector('.pet-sidebar-community')) return;
    const li = document.createElement('li');
    li.className = 'el-menu-item pet-sidebar-community';
    li.innerHTML = '<a href="/pet-admin.html" target="_blank" rel="noopener"><span class="pet-sidebar-emoji">🐾</span>萌宠社区</a>';
    menu.appendChild(li);
  }

  function showPetNotice(message) {
    let el = document.getElementById('pet-ui-toast');
    if (!el) {
      el = document.createElement('div');
      el.id = 'pet-ui-toast';
      el.className = 'pet-ui-toast';
      document.body.appendChild(el);
    }
    el.textContent = message;
    el.classList.add('show');
    clearTimeout(el._timer);
    el._timer = setTimeout(function () { el.classList.remove('show'); }, 2800);
  }

  function clearOldPwaCacheOnce() {
    try {
      if (localStorage.getItem('petUiCacheVersion') === 'pet13') return;
      localStorage.setItem('petUiCacheVersion', 'pet13');
    } catch (e) { return; }
    if ('serviceWorker' in navigator && navigator.serviceWorker.getRegistrations) {
      navigator.serviceWorker.getRegistrations().then(function (regs) {
        regs.forEach(function (reg) { reg.unregister(); });
      }).catch(function () {});
    }
    if (window.caches && caches.keys) {
      caches.keys().then(function (keys) { keys.forEach(function (key) { caches.delete(key); }); }).catch(function () {});
    }
  }

  // 工作台无感刷新：进入页面、返回窗口、切换回工作台以及停留时自动重新拉取数据，无需手动 F5
  let lastDashboardRefresh = 0;
  function refreshDashboard(force) {
    if (location.hash.indexOf('#/dashboard') !== 0) return;
    if (!force && Date.now() - lastDashboardRefresh < 5000) return;
    const host = document.querySelector('.dashboard-container');
    const vm = host && host.__vue__;
    if (!vm || typeof vm.init !== 'function') return;
    lastDashboardRefresh = Date.now();
    try {
      vm.init();
    } catch (e) {
      // 页面切换过程中实例可能已被销毁，忽略即可
    }
  }

  function isDashboardDataReady() {
    const host = document.querySelector('.dashboard-container');
    const vm = host && host.__vue__;
    if (!vm) return false;
    const overview = vm.overviewData;
    const orders = vm.orderviewData;
    const items = vm.dishesData;
    const packages = vm.setMealData;
    return !!(overview && typeof overview.turnover !== 'undefined' &&
      orders && typeof orders.allOrders !== 'undefined' &&
      items && typeof items.sold !== 'undefined' &&
      packages && typeof packages.sold !== 'undefined');
  }

  let workspaceLoading = null;
  let workspaceLoadingTimer = null;
  function showWorkspaceLoading() {
    if (workspaceLoading) return;
    workspaceLoading = document.createElement('div');
    workspaceLoading.id = 'pet-workspace-loading';
    workspaceLoading.className = 'pet-workspace-loading';
    workspaceLoading.innerHTML = '<div class="pet-workspace-loading-card"><div class="pet-workspace-loading-paw">🐾</div><div class="pet-workspace-loading-title">正在载入工作台数据</div><div class="pet-workspace-loading-sub">马上就好，请稍候…</div></div>';
    document.body.appendChild(workspaceLoading);
    clearTimeout(workspaceLoadingTimer);
    workspaceLoadingTimer = setTimeout(hideWorkspaceLoading, 8000);
  }

  function hideWorkspaceLoading() {
    clearTimeout(workspaceLoadingTimer);
    if (workspaceLoading && workspaceLoading.parentNode) workspaceLoading.parentNode.removeChild(workspaceLoading);
    workspaceLoading = null;
  }

  function waitForDashboardReady(startedAt) {
    if (location.hash.indexOf('#/dashboard') !== 0) {
      hideWorkspaceLoading();
      return;
    }
    if (isDashboardDataReady()) {
      hideWorkspaceLoading();
      return;
    }
    if (Date.now() - startedAt > 8000) {
      hideWorkspaceLoading();
      return;
    }
    setTimeout(function () { waitForDashboardReady(startedAt); }, 120);
  }

  function enterDashboardView() {
    showWorkspaceLoading();
    setTimeout(function () { refreshDashboard(true); }, 30);
    setTimeout(function () { refreshDashboard(true); }, 750);
    // beforeEach 执行时地址栏 hash 仍可能是上一页（#/login），等路由提交后再开始判断数据是否就绪
    setTimeout(function () { waitForDashboardReady(Date.now()); }, 60);
  }

  function syncBusinessStatus(statusValue) {
    const numericStatus = Number(statusValue);
    if (numericStatus !== 0 && numericStatus !== 1) return;
    const nav = document.querySelector('.navbar');
    const vm = nav && nav.__vue__;
    if (vm) {
      vm.status = numericStatus;
      vm.setStatus = numericStatus;
    }
    const label = document.querySelector('.navbar .businessBtn');
    if (label) {
      const text = numericStatus === 1 ? '营业中' : '打烊中';
      if (label.textContent.trim() !== text) label.textContent = text;
      label.classList.toggle('closing', numericStatus !== 1);
    }
  }

  function refreshActiveAdminList() {
    if (location.hash.indexOf('#/dashboard') === 0) {
      refreshDashboard(true);
      return;
    }
    const host = document.querySelector('.app-main .dashboard-container');
    const vm = host && host.__vue__;
    if (vm && typeof vm.init === 'function') {
      try {
        vm.init();
      } catch (e) {
        // 当前页面可能已切换，忽略即可
      }
    }
  }

  function installAdminListAutoRefresh() {
    // 管理端反复修改分类/服务项目后，强制每次列表 GET 绕过浏览器缓存。
    if (!window.__petAdminXhrPatched && window.XMLHttpRequest) {
      const originalOpen = XMLHttpRequest.prototype.open;
      const cacheableListUrl = /\/api\/(?:category|dish|setmeal|employee|order)\/(?:page|list|conditionSearch)(?:[/?]|$)/;
      XMLHttpRequest.prototype.open = function (method, url) {
        let nextUrl = url;
        if (String(method).toUpperCase() === 'GET' && typeof url === 'string' && cacheableListUrl.test(url)) {
          nextUrl = url + (url.indexOf('?') >= 0 ? '&' : '?') + '_ts=' + Date.now();
        }
        const args = [method, nextUrl];
        for (let i = 2; i < arguments.length; i++) args.push(arguments[i]);
        return originalOpen.apply(this, args);
      };
      window.__petAdminXhrPatched = true;
    }
    // 某些旧页面的成功回调不一定重新查询列表：出现“xxx成功”消息时再主动刷新一次当前列表。
    if (!window.__petAdminSuccessObserver) {
      const observer = new MutationObserver(function (mutations) {
        for (let i = 0; i < mutations.length; i++) {
          const added = mutations[i].addedNodes;
          for (let j = 0; j < added.length; j++) {
            const node = added[j];
            if (node.nodeType !== 1) continue;
            const message = node.matches && node.matches('.el-message--success')
              ? node
              : (node.querySelector && node.querySelector('.el-message--success'));
            if (message) setTimeout(refreshActiveAdminList, 550);
          }
        }
      });
      observer.observe(document.body, { childList: true, subtree: true });
      window.__petAdminSuccessObserver = observer;
    }
  }

  function boot() {
    initLightbox();
    clearOldPwaCacheOnce();
    installAdminListAutoRefresh();
    document.addEventListener('click', function (e) {
      const img = e.target.closest ? e.target.closest('img') : null;
      if (!img) return;
      if (!img.dataset.petGallery && !img.closest('#app .app-main') && location.pathname.indexOf('pet-admin.html') < 0) return;
      if (img.closest('.pet-lightbox')) return;
      e.preventDefault();
      e.stopPropagation();
      openImageFromElement(img);
    }, true);
    document.addEventListener('keydown', function (e) {
      if (!box || !box.classList.contains('open')) return;
      if (e.key === 'Escape') closeGallery();
      else if (e.key === 'ArrowLeft') move(-1);
      else if (e.key === 'ArrowRight') move(1);
    });
    ensureSidebarEntry();
    const timer = setInterval(ensureSidebarEntry, 1200);
    setTimeout(function () { clearInterval(timer); }, 30000);
    setInterval(function () {
      if (!document.hidden) refreshDashboard(false);
    }, 8000);
    window.addEventListener('focus', function () { refreshDashboard(true); });
    window.addEventListener('hashchange', function () {
      setTimeout(function () { refreshDashboard(true); }, 100);
      setTimeout(function () { refreshDashboard(true); }, 1000);
    });
    // 用 Vue Router 的 beforeEach 在进入工作台前就显示加载遮罩并补拉数据，
    // 同时保留 hash 轮询兜底，避免个别路由模式和浏览器版本没有挂上路由钩子。
    let routerHookInstalled = false;
    function installDashboardRouteHook() {
      if (routerHookInstalled) return;
      const appEl = document.querySelector('#app');
      const rootVm = appEl && appEl.__vue__;
      const router = rootVm && rootVm.$router;
      if (!router || typeof router.beforeEach !== 'function') return;
      router.beforeEach(function (to, from, next) {
        if (to && to.path === '/dashboard') enterDashboardView();
        else hideWorkspaceLoading();
        next();
      });
      routerHookInstalled = true;
    }
    installDashboardRouteHook();
    const hookTimer = setInterval(installDashboardRouteHook, 300);
    setTimeout(function () { clearInterval(hookTimer); }, 15000);
    if (routerHookInstalled && location.hash.indexOf('#/dashboard') === 0) enterDashboardView();
    let lastRouteHash = location.hash || '#/';
    setInterval(function () {
      if (!routerHookInstalled) installDashboardRouteHook();
      const hash = location.hash || '#/';
      if (hash === lastRouteHash) return;
      lastRouteHash = hash;
      if (!routerHookInstalled) {
        if (hash.indexOf('#/dashboard') === 0) enterDashboardView();
        else hideWorkspaceLoading();
      }
    }, 250);
    document.addEventListener('click', function (e) {
      const btn = e.target.closest && e.target.closest('.el-dialog__footer .el-button--primary');
      if (!btn) return;
      const wrapper = btn.closest('.el-dialog__wrapper');
      const dialog = wrapper || btn.closest('.el-dialog');
      if (!dialog || dialog.innerText.indexOf('营业状态设置') < 0) return;
      const chosen = dialog.querySelector('.el-radio.is-checked');
      const chosenStatus = chosen ? (chosen.innerText.indexOf('打烊中') >= 0 ? 0 : 1) : null;
      if (chosenStatus !== null) {
        // 保存成功后立刻同步顶部文字/样式，不依赖 GET 回读或用户手动刷新。
        setTimeout(function () {
          if (!wrapper || getComputedStyle(wrapper).display === 'none') syncBusinessStatus(chosenStatus);
        }, 500);
        setTimeout(function () { syncBusinessStatus(chosenStatus); }, 1000);
      }
      setTimeout(function () {
        const statusEl = document.querySelector('.navbar .businessBtn');
        const nextStatus = statusEl ? statusEl.innerText.trim() : '';
        if (nextStatus) showPetNotice('营业状态已更新为：' + nextStatus);
        refreshDashboard(true);
      }, 700);
    });
    // 分类/员工状态切换：确认后先同步当前行的 status，状态列和操作按钮文字一起立即变化。
    let pendingStatusRow = null;
    document.addEventListener('click', function (e) {
      const trigger = e.target.closest && e.target.closest('.el-table__body button');
      if (!trigger) return;
      const label = (trigger.innerText || '').trim();
      if (label !== '禁用' && label !== '启用') return;
      const row = trigger.closest('tr');
      const tbody = row && row.parentNode;
      if (!tbody) return;
      const rows = Array.prototype.filter.call(tbody.children, function (n) { return n.tagName === 'TR'; });
      const index = rows.indexOf(row);
      const host = document.querySelector('.app-main .dashboard-container');
      const vm = host && host.__vue__;
      if (!vm || !Array.isArray(vm.tableData) || index < 0 || index >= vm.tableData.length) return;
      pendingStatusRow = {
        vm: vm,
        index: index,
        rowId: vm.tableData[index].id,
        nextStatus: label === '禁用' ? 0 : 1,
        at: Date.now()
      };
    }, true);
    document.addEventListener('click', function (e) {
      const btn = e.target.closest && e.target.closest('.el-message-box__btns button');
      if (!btn || !pendingStatusRow) return;
      const box = btn.closest('.el-message-box');
      if (!box || box.innerText.indexOf('状态') < 0) return;
      const pending = pendingStatusRow;
      pendingStatusRow = null;
      if (Date.now() - pending.at > 30000) return;
      const targetRow = pending.vm.tableData && pending.vm.tableData[pending.index];
      if (!targetRow || targetRow.id !== pending.rowId) return;
      // 乐观更新行数据，Vue 会同时重绘“状态”列和“禁用/启用”按钮文字；接口失败时 1.2 秒后重新读取服务端数据恢复。
      targetRow.status = pending.nextStatus;
      setTimeout(function () { refreshActiveAdminList(); }, 1200);
    }, true);
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', boot);
  else boot();

  window.PetLightbox = { open: openGallery, close: closeGallery };
})();
