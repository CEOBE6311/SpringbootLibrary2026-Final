(function () {
  'use strict';

  const API_BASE = window.LIBRARY_API
    || (location.protocol + '//' + (location.hostname || 'localhost') + ':8080/api');

  function assetUrl(url) {
    if (!url) return '';
    if (url.indexOf('http') === 0) return url;
    return new URL(API_BASE).origin + url;
  }

  const http = axios.create({
    baseURL: API_BASE,
    timeout: 20000,
    withCredentials: true
  });

  http.interceptors.response.use(function (response) {
    const body = response.data;
    if (body && typeof body.code !== 'undefined' && body.code !== 0) {
      window.dispatchEvent(new CustomEvent('api-error', { detail: body.message || '操作失败' }));
      return Promise.reject(new Error(body.message || '操作失败'));
    }
    return body ? body.data : null;
  }, function (error) {
    const status = error.response && error.response.status;
    const url = (error.config && error.config.url) || '';
    const message = (error.response && error.response.data && error.response.data.message)
      || '网络异常，请稍后重试';
    if (status === 401) {
      if (url.indexOf('/auth/login') < 0 && url.indexOf('/auth/me') < 0) {
        window.dispatchEvent(new Event('auth-expired'));
      }
    } else {
      window.dispatchEvent(new CustomEvent('api-error', { detail: message }));
    }
    return Promise.reject(error);
  });

  const { createApp } = Vue;

  createApp({
    data() {
      return {
        user: null,
        role: '',
        authMode: 'login',
        busy: false,
        loginForm: { name: '', password: '' },
        registerForm: {
          name: '', password: '', phone: '', major: '', role: '学生',
          permissionLevel: 1, entryTime: '', area: '', duty: '', grade: '', college: '', title: ''
        },
        view: 'home',
        toast: '',
        toastTimer: null,
        showNotifications: false,
        notifications: [],
        unread: 0,
        homeStats: { books: 0, myLoans: 0, reservations: 0 },

        bookQuery: { keyword: '', type: '', status: '' },
        aiQuery: '',
        aiMode: false,
        aiExplanation: '',
        aiLoading: false,
        classifying: false,
        aiAvailable: false,
        showChat: false,
        chatLoaded: false,
        chatSessionId: '',
        chatMessages: [],
        chatInput: '',
        chatLoading: false,
        books: [],
        bookTotal: 0,
        bookPage: 1,
        bookSize: 10,
        bookTypes: [],
        bookDetail: null,
        showBookForm: false,
        bookForm: {},
        copyBook: null,
        copies: [],

        userQuery: { keyword: '', role: '', major: '' },
        users: [],
        userTotal: 0,
        userPage: 1,
        userSize: 10,
        userDetail: null,

        loanQuery: { keyword: '', overdue: false, start: '', end: '' },
        loans: [],
        loanTotal: 0,
        loanPage: 1,
        loanSize: 10,

        myQuery: { scope: 'all', start: '', end: '' },
        myLoans: [],
        myTotal: 0,
        myPage: 1,
        mySize: 10,

        reservations: [],
        statsByType: [],
        statsByMajor: [],
        maxType: 1,
        maxMajor: 1,

        logs: [],
        logTotal: 0,
        logPage: 1,
        logSize: 10
      };
    },
    computed: {
      isStaff() {
        return this.role === '管理员' || this.role === '操作员';
      },
      isAdmin() {
        return this.role === '管理员';
      },
      menuItems() {
        const items = [
          { view: 'home', title: '首页', icon: '🏠', roles: ['管理员', '操作员', '学生', '教师'] },
          { view: 'books', title: '图书管理', icon: '📚', roles: ['管理员', '操作员', '学生', '教师'] },
          { view: 'my-loans', title: '我的借阅', icon: '🎫', roles: ['管理员', '操作员', '学生', '教师'] },
          { view: 'reservations', title: '我的预约', icon: '⏰', roles: ['管理员', '操作员', '学生', '教师'] },
          { view: 'users', title: '用户查询', icon: '👤', roles: ['管理员'] },
          { view: 'loans', title: '借阅记录', icon: '📄', roles: ['管理员', '操作员'] },
          { view: 'stats', title: '数据统计', icon: '📊', roles: ['管理员'] },
          { view: 'logs', title: '操作日志', icon: '🧾', roles: ['管理员'] }
        ];
        return items.filter(i => i.roles.includes(this.role));
      },
      cards() {
        const items = [
          { view: 'books', title: '图书查询与借阅', desc: '搜索、查看图片、借书或预约', icon: '📚', roles: ['管理员', '操作员', '学生', '教师'] },
          { view: 'my-loans', title: '我的借阅', desc: '查看记录、归还图书', icon: '🎫', roles: ['管理员', '操作员', '学生', '教师'] },
          { view: 'reservations', title: '我的预约', desc: '缺货预约，到馆消息提醒', icon: '⏰', roles: ['管理员', '操作员', '学生', '教师'] },
          { view: 'users', title: '用户信息查询', desc: '多条件组合查询 + 服务端分页', icon: '👤', roles: ['管理员'] },
          { view: 'loans', title: '借阅记录查询', desc: '关键字 / 超期 / 日期范围', icon: '📄', roles: ['管理员', '操作员'] },
          { view: 'stats', title: '借阅数据统计', desc: '按类型、按专业归集', icon: '📊', roles: ['管理员'] },
          { view: 'logs', title: '操作日志', desc: 'AOP 记录每一次操作', icon: '🧾', roles: ['管理员'] }
        ];
        return items.filter(i => i.roles.includes(this.role));
      },
      pageTitle() {
        const map = {
          home: '首页', books: '图书管理', users: '用户查询', loans: '借阅记录',
          'my-loans': '我的借阅', reservations: '我的预约', stats: '数据统计', logs: '操作日志'
        };
        return map[this.view] || '图书馆管理系统';
      },
      pageSubtitle() {
        const map = {
          home: '今天也要好好读书',
          books: '查询、借阅、预约与维护图书',
          users: '服务端分页与多条件组合查询',
          loans: '管理员借阅查询',
          'my-loans': '查看借阅记录并归还',
          reservations: '缺货图书到馆后会通知你',
          stats: '按图书类型与用户专业归集',
          logs: 'AOP 记录每一次接口调用'
        };
        return map[this.view] || '';
      }
    },
    mounted() {
      window.addEventListener('api-error', e => this.showToast(e.detail));
      window.addEventListener('auth-expired', () => {
        this.user = null;
        this.authMode = 'login';
      });
      this.loadMe();
    },
    methods: {
      asset: assetUrl,
      showToast(message) {
        if (!message) return;
        this.toast = message;
        if (this.toastTimer) clearTimeout(this.toastTimer);
        this.toastTimer = setTimeout(() => { this.toast = ''; }, 2800);
      },
      formatDate(value) {
        if (!value) return '—';
        const text = String(value).replace('T', ' ');
        return text.length >= 16 ? text.substring(0, 16) : text;
      },
      shortId(id) {
        return id ? id.substring(0, 8) : '—';
      },
      reservationText(status) {
        const map = { WAITING: '排队中', NOTIFIED: '可借阅', CANCELLED: '已取消', FULFILLED: '已完成' };
        return map[status] || status;
      },
      barWidth(total, max) {
        return Math.max(0, Math.min(100, Math.round(total * 100 / max))) + '%';
      },

      async loadMe() {
        try {
          const data = await http.get('/auth/me');
          this.user = data.user;
          this.role = data.role;
          await this.afterLogin();
        } catch (e) {
          this.user = null;
        }
      },
      async login() {
        this.busy = true;
        try {
          const data = await http.post('/auth/login', this.loginForm);
          this.user = data.user;
          this.role = data.role;
          this.showToast('登录成功');
          await this.afterLogin();
        } catch (e) {
          // interceptor toast
        } finally {
          this.busy = false;
        }
      },
      async register() {
        const f = this.registerForm;
        if (!f.name || f.name.length < 2) return this.showToast('姓名至少 2 个字符');
        if (!f.password || f.password.length < 6) return this.showToast('密码至少 6 个字符');
        if (!/^1[3-9]\d{9}$/.test(f.phone)) return this.showToast('手机号格式不正确');
        if (!f.major) return this.showToast('请填写专业');
        if (f.role === '管理员' && (!f.permissionLevel || !f.entryTime)) return this.showToast('请填写权限等级和入职时间');
        if (f.role === '操作员' && (!f.area || !f.duty)) return this.showToast('请填写负责区域和职务');
        if (f.role === '学生' && (!f.grade || !f.college)) return this.showToast('请填写年级和学院');
        if (f.role === '教师' && (!f.college || !f.title)) return this.showToast('请填写学院和职称');
        this.busy = true;
        try {
          await http.post('/auth/register', f);
          this.showToast('注册成功，请登录');
          this.loginForm.name = f.name;
          this.loginForm.password = '';
          this.authMode = 'login';
        } catch (e) {
          // interceptor
        } finally {
          this.busy = false;
        }
      },
      async logout() {
        try { await http.post('/auth/logout'); } catch (e) { /* ignore */ }
        this.user = null;
        this.role = '';
        this.notifications = [];
        this.unread = 0;
        this.showNotifications = false;
        this.showChat = false;
        this.chatMessages = [];
        this.chatLoaded = false;
        this.aiMode = false;
        this.aiExplanation = '';
        this.aiQuery = '';
      },
      async afterLogin() {
        this.view = 'home';
        this.ensureChatSession();
        await this.loadHome();
        await this.loadNotifications();
        this.connectSSE();
        this.loadAiHealth();
        this.loadChatHistory();
      },
      ensureChatSession() {
        if (!this.chatSessionId) {
          let value = '';
          try { value = localStorage.getItem('libraryAiSession') || ''; } catch (e) { /* ignore */ }
          if (!value) {
            value = (window.crypto && window.crypto.randomUUID)
              ? window.crypto.randomUUID() : 'chat-' + Date.now() + '-' + Math.random().toString(16).slice(2);
            try { localStorage.setItem('libraryAiSession', value); } catch (e) { /* ignore */ }
          }
          this.chatSessionId = value;
        }
      },
      async loadAiHealth() {
        try {
          const data = await http.get('/ai/health');
          this.aiAvailable = !!data.available;
        } catch (e) {
          this.aiAvailable = false;
        }
      },
      async loadChatHistory() {
        this.ensureChatSession();
        try {
          const data = await http.get('/ai/assistant/history', { params: { sessionId: this.chatSessionId } });
          this.chatMessages = (data || []).map(item => ({
            role: item.role, content: item.content, sources: item.sources || []
          }));
          this.chatLoaded = true;
          this.scrollChat();
        } catch (e) {
          this.chatMessages = [];
        }
      },
      async sendChat() {
        const text = (this.chatInput || '').trim();
        if (!text || this.chatLoading) return;
        this.ensureChatSession();
        this.chatMessages.push({ role: 'user', content: text, sources: [] });
        this.chatInput = '';
        this.chatLoading = true;
        this.scrollChat();
        try {
          const data = await http.post('/ai/assistant/chat', {
            sessionId: this.chatSessionId, message: text
          });
          this.chatMessages.push({ role: 'assistant', content: data.answer, sources: data.sources || [] });
        } catch (e) {
          // 拦截器已提示；这里保留用户消息，避免看起来像没有发送。
        } finally {
          this.chatLoading = false;
          this.scrollChat();
        }
      },
      scrollChat() {
        this.$nextTick(() => {
          const box = this.$refs.chatMessages;
          if (box) box.scrollTop = box.scrollHeight;
        });
      },
      go(view) {
        if (!this.menuItems.some(i => i.view === view)) {
          this.showToast('没有访问该功能的权限');
          return;
        }
        this.view = view;
        this.showNotifications = false;
        if (view === 'home') this.loadHome();
        if (view === 'books') this.loadBooks(1);
        if (view === 'users') this.loadUsers(1);
        if (view === 'loans') this.loadLoans(1);
        if (view === 'my-loans') this.loadMyLoans(1);
        if (view === 'reservations') this.loadReservations();
        if (view === 'stats') this.loadStats();
        if (view === 'logs') this.loadLogs(1);
      },
      async loadHome() {
        const tasks = [
          http.get('/books', { params: { page: 1, size: 1 } }).then(d => { this.homeStats.books = d.total; }).catch(() => {}),
          http.get('/loans/mine', { params: { scope: 'unreturned', page: 1, size: 1 } }).then(d => { this.homeStats.myLoans = d.total; }).catch(() => {}),
          http.get('/reservations/mine').then(d => { this.homeStats.reservations = d.length; }).catch(() => {})
        ];
        await Promise.all(tasks);
      },

      async loadBooks(page) {
        this.bookPage = page || this.bookPage;
        this.aiMode = false;
        this.aiExplanation = '';
        const data = await http.get('/books', {
          params: {
            keyword: this.bookQuery.keyword || undefined,
            type: this.bookQuery.type || undefined,
            status: this.bookQuery.status || undefined,
            page: this.bookPage, size: this.bookSize
          }
        });
        this.books = data.records;
        this.bookTotal = data.total;
        const set = new Set(this.bookTypes);
        data.records.forEach(b => set.add(b.type));
        this.bookTypes = [...set].filter(Boolean);
      },
      resetBooks() {
        this.bookQuery = { keyword: '', type: '', status: '' };
        this.aiQuery = '';
        this.aiMode = false;
        this.aiExplanation = '';
        this.loadBooks(1);
      },
      async aiSearch() {
        const query = (this.aiQuery || '').trim();
        if (!query) return this.showToast('请输入自然语言检索内容');
        this.aiLoading = true;
        try {
          const data = await http.post('/ai/search', { query });
          this.books = data.records || [];
          this.bookTotal = data.total || 0;
          this.aiMode = true;
          this.aiExplanation = data.explanation || '';
          this.bookPage = 1;
          this.showToast(data.aiUsed ? 'AI 语义检索完成' : 'AI 暂不可用，已按关键词检索');
        } finally {
          this.aiLoading = false;
        }
      },
      async classifyBook() {
        const f = this.bookForm;
        if (!f.title) return this.showToast('请先填写书名');
        this.classifying = true;
        try {
          const data = await http.post('/ai/books/classify', {
            title: f.title, author: f.author || '', publisher: f.publisher || '',
            introduction: f.introduction || ''
          });
          if (data.type) f.type = data.type;
          if (data.tags) f.tags = data.tags;
          this.showToast(data.aiUsed ? 'AI 已生成分类与标签' : (data.reason || 'AI 暂不可用'));
        } finally {
          this.classifying = false;
        }
      },
      async openBookDetail(book) {
        this.bookDetail = await http.get('/books/' + book.id);
      },
      async openBookForm(book) {
        if (!book) {
          this.bookForm = {
            id: '', title: '', author: '', type: '', publisher: '',
            days: 7, price: 0, stock: 0, introduction: '', location: '', tags: '', images: []
          };
        } else {
          const data = await http.get('/books/' + book.id);
          this.bookForm = {
            id: data.id, title: data.title, author: data.author, type: data.type,
            publisher: data.publisher, days: data.days, price: data.price,
            stock: data.stock, introduction: data.introduction || '',
            location: data.location || '', tags: data.tags || '', images: data.images || []
          };
        }
        this.showBookForm = true;
      },
      async saveBook() {
        const f = this.bookForm;
        if (!f.title || !f.author || !f.type || !f.publisher) return this.showToast('请填写完整图书信息');
        const payload = {
          title: f.title, author: f.author, type: f.type, publisher: f.publisher,
          days: f.days, price: f.price, stock: f.stock, introduction: f.introduction,
          location: f.location || '', tags: f.tags || ''
        };
        if (f.id) {
          await http.put('/books/' + f.id, payload);
          this.showToast('保存成功');
        } else {
          const created = await http.post('/books', payload);
          this.showToast('添加成功，可在编辑中上传图片');
          this.bookForm.id = created.id;
        }
        this.showBookForm = false;
        await this.loadBooks(this.bookPage);
      },
      async uploadImages(event) {
        const files = event.target.files;
        if (!files || files.length === 0) return;
        const form = new FormData();
        for (const file of files) form.append('files', file);
        await http.post('/books/' + this.bookForm.id + '/images', form, {
          headers: { 'Content-Type': 'multipart/form-data' }
        });
        this.showToast('图片上传成功');
        const data = await http.get('/books/' + this.bookForm.id);
        this.bookForm.images = data.images || [];
        event.target.value = '';
        await this.loadBooks(this.bookPage);
      },
      async deleteImage(img) {
        if (!confirm('确定删除这张图片吗？')) return;
        await http.delete('/books/images/' + img.id);
        this.showToast('图片已删除');
        const data = await http.get('/books/' + this.bookForm.id);
        this.bookForm.images = data.images || [];
        await this.loadBooks(this.bookPage);
      },
      async openCopies(book) {
        this.copyBook = book;
        this.copies = await http.get('/books/' + book.id + '/copies');
      },
      async addCopy() {
        await http.post('/books/' + this.copyBook.id + '/copies');
        this.copies = await http.get('/books/' + this.copyBook.id + '/copies');
        this.showToast('新增副本成功，库存 +1');
        await this.loadBooks(this.bookPage);
      },
      async deleteCopy(copy) {
        if (!confirm('确定删除该副本吗？库存将 -1。')) return;
        await http.delete('/books/copies/' + copy.id);
        this.copies = await http.get('/books/' + this.copyBook.id + '/copies');
        this.showToast('删除成功');
        await this.loadBooks(this.bookPage);
      },
      async discardBook(book) {
        if (!confirm('确定废弃《' + book.title + '》吗？有外借副本时会被拒绝。')) return;
        await http.post('/books/' + book.id + '/discard');
        this.showToast('已废弃');
        await this.loadBooks(this.bookPage);
      },
      async borrow(book) {
        if (!confirm('确定借阅《' + book.title + '》吗？')) return;
        await http.post('/loans', { bookId: book.id });
        this.showToast('借阅成功');
        this.bookDetail = await http.get('/books/' + book.id);
        await this.loadBooks(this.bookPage);
      },
      async reserve(book) {
        if (!confirm('当前没有可借副本，预约《' + book.title + '》到馆后通知你？')) return;
        await http.post('/reservations', { bookId: book.id });
        this.showToast('预约成功，有副本时消息会推送到右上角');
      },

      async loadUsers(page) {
        this.userPage = page || this.userPage;
        const data = await http.get('/users', {
          params: {
            keyword: this.userQuery.keyword || undefined,
            role: this.userQuery.role || undefined,
            major: this.userQuery.major || undefined,
            page: this.userPage, size: this.userSize
          }
        });
        this.users = data.records;
        this.userTotal = data.total;
      },
      resetUsers() {
        this.userQuery = { keyword: '', role: '', major: '' };
        this.loadUsers(1);
      },
      async loadLoans(page) {
        this.loanPage = page || this.loanPage;
        const data = await http.get('/loans', {
          params: {
            keyword: this.loanQuery.keyword || undefined,
            overdue: this.loanQuery.overdue,
            start: this.loanQuery.start || undefined,
            end: this.loanQuery.end || undefined,
            page: this.loanPage, size: this.loanSize
          }
        });
        this.loans = data.records;
        this.loanTotal = data.total;
      },
      resetLoans() {
        this.loanQuery = { keyword: '', overdue: false, start: '', end: '' };
        this.loadLoans(1);
      },
      async loadMyLoans(page) {
        this.myPage = page || this.myPage;
        const data = await http.get('/loans/mine', {
          params: {
            scope: this.myQuery.scope,
            start: this.myQuery.start || undefined,
            end: this.myQuery.end || undefined,
            page: this.myPage, size: this.mySize
          }
        });
        this.myLoans = data.records;
        this.myTotal = data.total;
      },
      resetMyLoans() {
        this.myQuery = { scope: 'all', start: '', end: '' };
        this.loadMyLoans(1);
      },
      async returnBook(loan) {
        if (!confirm('确定归还《' + loan.bookTitle + '》吗？')) return;
        await http.post('/loans/return', { copyId: loan.copyId });
        this.showToast('归还成功');
        await this.loadMyLoans(this.myPage);
      },
      async loadReservations() {
        this.reservations = await http.get('/reservations/mine');
      },
      async cancelReservation(r) {
        if (!confirm('确定取消《' + r.bookTitle + '》的预约吗？')) return;
        await http.delete('/reservations/' + r.id);
        this.showToast('已取消预约');
        await this.loadReservations();
      },
      async loadStats() {
        const [a, b] = await Promise.all([http.get('/stats/by-type'), http.get('/stats/by-major')]);
        this.statsByType = a;
        this.statsByMajor = b;
        this.maxType = Math.max(1, ...a.map(i => i.total));
        this.maxMajor = Math.max(1, ...b.map(i => i.total));
      },
      async loadLogs(page) {
        this.logPage = page || this.logPage;
        const data = await http.get('/logs', { params: { page: this.logPage, size: this.logSize } });
        this.logs = data.records;
        this.logTotal = data.total;
      },

      async loadNotifications() {
        this.notifications = await http.get('/notifications');
        this.unread = this.notifications.filter(n => !n.isRead).length;
      },
      toggleNotifications() {
        this.showNotifications = !this.showNotifications;
        if (this.showNotifications) this.loadNotifications();
      },
      async markRead(n) {
        if (n.isRead) return;
        await http.post('/notifications/' + n.id + '/read');
        n.isRead = true;
        this.unread = Math.max(0, this.unread - 1);
      },
      connectSSE() {
        if (!this.user || typeof EventSource === 'undefined') return;
        try {
          if (this.eventSource) this.eventSource.close();
          this.eventSource = new EventSource(API_BASE + '/notifications/stream', { withCredentials: true });
          this.eventSource.addEventListener('notification', event => {
            try {
              const n = JSON.parse(event.data);
              this.notifications.unshift(n);
              this.unread += 1;
              this.showToast(n.title + '：' + n.content);
            } catch (e) {
              this.loadNotifications();
            }
          });
          this.eventSource.onerror = () => {
            if (this.eventSource) this.eventSource.close();
            this.eventSource = null;
            setTimeout(() => { if (this.user) this.connectSSE(); }, 10000);
          };
        } catch (e) {
          // polling fallback
        }
      }
    }
  }).mount('#app');
})();
