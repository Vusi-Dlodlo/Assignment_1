/* ============================================================
   Android API Manager — Application Logic
   ============================================================ */

// ——— State ———
let currentPage = 'dashboard';
let navigationStack = ['dashboard'];
let currentOnboardStep = 1;

// ——— Mock Data ———
const mockAPIs = [
  { id: 1, name: 'User Service API', version: 'v2.3.1', endpoint: '/api/v1/users', status: 'active', requests: '2.4K/min', latency: '45ms', consumers: 18 },
  { id: 2, name: 'Payment Gateway', version: 'v1.8.0', endpoint: '/api/v1/payments', status: 'active', requests: '1.1K/min', latency: '120ms', consumers: 12 },
  { id: 3, name: 'Product Catalog', version: 'v3.0.2', endpoint: '/api/v1/products', status: 'active', requests: '890/min', latency: '38ms', consumers: 24 },
  { id: 4, name: 'Analytics Engine', version: 'v1.2.0', endpoint: '/api/v1/analytics', status: 'inactive', requests: '0/min', latency: '-', consumers: 6 },
  { id: 5, name: 'Notification Hub', version: 'v2.1.0', endpoint: '/api/v1/notifications', status: 'active', requests: '3.2K/min', latency: '22ms', consumers: 31 },
  { id: 6, name: 'Legacy Auth API', version: 'v0.9.5', endpoint: '/api/v0/auth', status: 'deprecated', requests: '45/min', latency: '340ms', consumers: 3 },
  { id: 7, name: 'Order Management', version: 'v2.0.0', endpoint: '/api/v1/orders', status: 'active', requests: '1.8K/min', latency: '67ms', consumers: 15 },
  { id: 8, name: 'Inventory Sync', version: 'v1.0.3', endpoint: '/api/v1/inventory', status: 'inactive', requests: '0/min', latency: '-', consumers: 4 },
  { id: 9, name: 'Webhook Dispatcher', version: 'v1.5.1', endpoint: '/api/v1/webhooks', status: 'active', requests: '560/min', latency: '89ms', consumers: 9 },
  { id: 10, name: 'File Storage API', version: 'v0.8.0', endpoint: '/api/v0/files', status: 'deprecated', requests: '12/min', latency: '450ms', consumers: 2 },
];

const mockUsers = [
  { id: 1, name: 'Sarah Chen', email: 'sarah.chen@company.com', role: 'admin', department: 'Engineering', avatar: 'SC', avatarClass: 'avatar-purple', lastActive: '2 min ago' },
  { id: 2, name: 'Marcus Johnson', email: 'marcus.j@company.com', role: 'developer', department: 'Engineering', avatar: 'MJ', avatarClass: 'avatar-teal', lastActive: '15 min ago' },
  { id: 3, name: 'Emily Rodriguez', email: 'emily.r@company.com', role: 'developer', department: 'Product', avatar: 'ER', avatarClass: 'avatar-orange', lastActive: '1 hr ago' },
  { id: 4, name: 'David Kim', email: 'david.kim@company.com', role: 'viewer', department: 'Marketing', avatar: 'DK', avatarClass: 'avatar-blue', lastActive: '3 hrs ago' },
  { id: 5, name: 'Aisha Patel', email: 'aisha.p@company.com', role: 'admin', department: 'Operations', avatar: 'AP', avatarClass: 'avatar-pink', lastActive: '30 min ago' },
  { id: 6, name: 'James Wilson', email: 'james.w@company.com', role: 'developer', department: 'Engineering', avatar: 'JW', avatarClass: 'avatar-purple', lastActive: '5 min ago' },
  { id: 7, name: 'Lisa Thompson', email: 'lisa.t@company.com', role: 'viewer', department: 'Design', avatar: 'LT', avatarClass: 'avatar-teal', lastActive: '2 hrs ago' },
  { id: 8, name: 'Robert Garcia', email: 'robert.g@company.com', role: 'developer', department: 'Engineering', avatar: 'RG', avatarClass: 'avatar-orange', lastActive: '45 min ago' },
];

const mockActivities = [
  { text: 'New API key generated for Payment Gateway', time: '2m ago', color: 'green' },
  { text: 'User Marcus Johnson updated API permissions', time: '15m ago', color: 'blue' },
  { text: 'Rate limit exceeded on User Service API', time: '32m ago', color: 'orange' },
  { text: 'Legacy Auth API marked as deprecated', time: '1h ago', color: 'red' },
  { text: 'New consumer "Acme Corp" onboarded', time: '2h ago', color: 'purple' },
  { text: 'System health check completed — all green', time: '3h ago', color: 'green' },
  { text: 'Analytics Engine API temporarily disabled', time: '4h ago', color: 'orange' },
];

const mockLogs = [
  { level: 'info', message: 'API Gateway health check passed', time: '12:00:01' },
  { level: 'warn', message: 'Rate limiter approaching threshold (85%)', time: '11:58:42' },
  { level: 'info', message: 'New consumer registered: mobile-app-v3', time: '11:55:18' },
  { level: 'error', message: 'Connection timeout to analytics-db replica', time: '11:52:03' },
  { level: 'debug', message: 'Cache invalidation triggered for /api/v1/products', time: '11:50:44' },
  { level: 'info', message: 'SSL certificate renewed for api.company.com', time: '11:48:21' },
  { level: 'warn', message: 'Memory usage above 80% on worker-3', time: '11:45:09' },
  { level: 'info', message: 'Deployment v2.3.1 rolled out to production', time: '11:40:00' },
  { level: 'error', message: 'Failed to process webhook for order #48291', time: '11:38:15' },
  { level: 'debug', message: 'JWT token refresh cycle completed', time: '11:35:22' },
];

// ——— Initialization ———
document.addEventListener('DOMContentLoaded', function () {
  updateStatusTime();
  setInterval(updateStatusTime, 60000);
  renderActivityList();
  renderAPIList();
  renderUserList();
  renderLogList();
  drawTrafficChart();
  drawGauges();
  drawResponseChart();
});

// ——— Status Bar Time ———
function updateStatusTime() {
  var now = new Date();
  var h = now.getHours();
  var m = now.getMinutes();
  var timeStr = (h < 10 ? '0' : '') + h + ':' + (m < 10 ? '0' : '') + m;
  document.getElementById('statusTime').textContent = timeStr;
}

// ——— Navigation ———
function navigateTo(pageId) {
  var pages = document.querySelectorAll('.page');
  var currentEl = document.getElementById('page-' + currentPage);

  if (currentPage === pageId) return;

  // Track navigation stack
  if (['dashboard', 'manage-apis', 'manage-users', 'system-view'].indexOf(pageId) !== -1) {
    navigationStack = [pageId];
  } else {
    navigationStack.push(pageId);
  }

  // Hide current page
  if (currentEl) {
    currentEl.classList.remove('active');
  }

  // Show new page
  var newEl = document.getElementById('page-' + pageId);
  if (newEl) {
    setTimeout(function () {
      newEl.classList.add('active');
    }, 50);
  }

  currentPage = pageId;

  // Update app bar
  updateAppBar(pageId);

  // Update bottom nav
  updateBottomNav(pageId);

  // Redraw charts if needed
  if (pageId === 'dashboard') {
    setTimeout(function () {
      drawTrafficChart();
    }, 100);
  }
  if (pageId === 'system-view') {
    setTimeout(function () {
      drawGauges();
      drawResponseChart();
    }, 100);
  }
}

function goBack() {
  if (navigationStack.length > 1) {
    navigationStack.pop();
    var prevPage = navigationStack[navigationStack.length - 1];
    navigateTo(prevPage);
  } else {
    navigateTo('dashboard');
  }
}

function updateAppBar(pageId) {
  var titles = {
    'dashboard': 'Dashboard',
    'manage-apis': 'Manage APIs',
    'manage-users': 'Manage Users',
    'system-view': 'System View',
    'onboard-users': 'Onboard User',
    'add-consumer': 'Add Consumer'
  };

  document.getElementById('appBarTitle').textContent = titles[pageId] || 'API Manager';

  var backBtn = document.getElementById('appBarBack');
  var isSubPage = ['onboard-users', 'add-consumer'].indexOf(pageId) !== -1;
  backBtn.style.display = isSubPage ? 'flex' : 'none';
}

function updateBottomNav(pageId) {
  var navItems = document.querySelectorAll('.nav-item');
  navItems.forEach(function (item) {
    item.classList.remove('active');
    if (item.getAttribute('data-page') === pageId) {
      item.classList.add('active');
    }
  });
}

// ——— Search ———
function toggleSearch() {
  var searchBar = document.getElementById('searchBar');
  var isVisible = searchBar.style.display !== 'none';
  searchBar.style.display = isVisible ? 'none' : 'flex';
  if (!isVisible) {
    document.getElementById('searchInput').focus();
  } else {
    document.getElementById('searchInput').value = '';
    handleSearch('');
  }
}

function handleSearch(query) {
  query = query.toLowerCase();
  if (currentPage === 'manage-apis') {
    renderAPIList('all', query);
  } else if (currentPage === 'manage-users') {
    renderUserList('all', query);
  }
}

// ——— Notifications ———
function showNotifications() {
  showSnackbar('No new notifications');
}

// ——— Render Activity List ———
function renderActivityList() {
  var container = document.getElementById('activityList');
  var html = '';
  mockActivities.forEach(function (item) {
    html += '<div class="activity-item">' +
      '<div class="activity-dot ' + item.color + '"></div>' +
      '<div class="activity-text">' + item.text + '</div>' +
      '<div class="activity-time">' + item.time + '</div>' +
      '</div>';
  });
  container.innerHTML = html;
}

// ——— Render API List ———
function renderAPIList(filter, search) {
  filter = filter || 'all';
  search = search || '';
  var container = document.getElementById('apiList');
  var filtered = mockAPIs.filter(function (api) {
    var matchFilter = filter === 'all' || api.status === filter;
    var matchSearch = !search || api.name.toLowerCase().indexOf(search) !== -1 || api.endpoint.toLowerCase().indexOf(search) !== -1;
    return matchFilter && matchSearch;
  });

  var html = '';
  if (filtered.length === 0) {
    html = '<div style="text-align:center;padding:40px 0;color:#79747E;font-size:14px;">No APIs found</div>';
  } else {
    filtered.forEach(function (api) {
      html += '<div class="api-card" onclick="toggleApiDetails(this)">' +
        '<div class="api-card-header">' +
        '<span class="api-name">' + api.name + '</span>' +
        '<span class="status-badge status-' + api.status + '"><span class="status-dot"></span> ' + api.status + '</span>' +
        '</div>' +
        '<div class="api-card-body">' +
        '<span class="api-endpoint">' + api.endpoint + '</span>' +
        '<span class="api-version">' + api.version + '</span>' +
        '</div>' +
        '<div class="api-card-meta" style="display:none;">' +
        '<span class="api-meta-item">Requests: <strong>' + api.requests + '</strong></span>' +
        '<span class="api-meta-item">Latency: <strong>' + api.latency + '</strong></span>' +
        '<span class="api-meta-item">Consumers: <strong>' + api.consumers + '</strong></span>' +
        '</div>' +
        '</div>';
    });
  }
  container.innerHTML = html;
}

function filterAPIs(filter, btn) {
  var chips = btn.parentElement.querySelectorAll('.chip-filter');
  chips.forEach(function (c) { c.classList.remove('active'); });
  btn.classList.add('active');
  var search = document.getElementById('searchInput').value.toLowerCase();
  renderAPIList(filter, search);
}

function toggleApiDetails(card) {
  var meta = card.querySelector('.api-card-meta');
  if (meta) {
    var isVisible = meta.style.display !== 'none';
    meta.style.display = isVisible ? 'none' : 'flex';
  }
}

// ——— Render User List ———
function renderUserList(filter, search) {
  filter = filter || 'all';
  search = search || '';
  var container = document.getElementById('userList');
  var filtered = mockUsers.filter(function (user) {
    var matchFilter = filter === 'all' || user.role === filter;
    var matchSearch = !search || user.name.toLowerCase().indexOf(search) !== -1 || user.email.toLowerCase().indexOf(search) !== -1;
    return matchFilter && matchSearch;
  });

  var html = '';
  if (filtered.length === 0) {
    html = '<div style="text-align:center;padding:40px 0;color:#79747E;font-size:14px;">No users found</div>';
  } else {
    filtered.forEach(function (user) {
      html += '<div class="user-card">' +
        '<div class="user-card-body">' +
        '<div class="user-avatar ' + user.avatarClass + '">' + user.avatar + '</div>' +
        '<div class="user-info">' +
        '<div class="user-name">' + user.name + '</div>' +
        '<div class="user-email">' + user.email + '</div>' +
        '</div>' +
        '<span class="role-badge role-' + user.role + '">' + user.role + '</span>' +
        '</div>' +
        '<div class="user-card-actions">' +
        '<span style="font-size:11px;color:#79747E;flex:1;">' + user.lastActive + '</span>' +
        '<button class="icon-btn" onclick="editUser(' + user.id + ')" title="Edit">' +
        '<svg viewBox="0 0 24 24" width="18" height="18"><path d="M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04a.996.996 0 000-1.41l-2.34-2.34a.996.996 0 00-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z" fill="currentColor"/></svg>' +
        '</button>' +
        '<button class="icon-btn danger" onclick="deleteUser(' + user.id + ')" title="Delete">' +
        '<svg viewBox="0 0 24 24" width="18" height="18"><path d="M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z" fill="currentColor"/></svg>' +
        '</button>' +
        '</div>' +
        '</div>';
    });
  }
  container.innerHTML = html;
}

function filterUsers(filter, btn) {
  var chips = btn.parentElement.querySelectorAll('.chip-filter');
  chips.forEach(function (c) { c.classList.remove('active'); });
  btn.classList.add('active');
  var search = document.getElementById('searchInput').value.toLowerCase();
  renderUserList(filter, search);
}

function editUser(id) {
  var user = mockUsers.find(function (u) { return u.id === id; });
  if (user) {
    showSnackbar('Editing ' + user.name);
  }
}

function deleteUser(id) {
  var user = mockUsers.find(function (u) { return u.id === id; });
  if (user) {
    var idx = mockUsers.indexOf(user);
    mockUsers.splice(idx, 1);
    renderUserList();
    showSnackbar(user.name + ' removed');
  }
}

// ——— Render Log List ———
function renderLogList() {
  var container = document.getElementById('logList');
  var html = '';
  mockLogs.forEach(function (log) {
    html += '<div class="log-item">' +
      '<span class="log-level log-' + log.level + '">' + log.level + '</span>' +
      '<span class="log-message">' + log.message + '</span>' +
      '<span class="log-timestamp">' + log.time + '</span>' +
      '</div>';
  });
  container.innerHTML = html;
}

function refreshLogs() {
  var levels = ['info', 'warn', 'error', 'debug'];
  var messages = [
    'Health check completed successfully',
    'Request queue depth: 142',
    'Cache hit ratio: 94.2%',
    'Worker thread pool resized to 8',
    'Incoming webhook processed in 23ms',
    'Database connection pool: 18/25 active',
    'API rate limit reset for consumer xyz-app',
    'TLS handshake completed in 12ms'
  ];
  var now = new Date();
  var timeStr = (now.getHours() < 10 ? '0' : '') + now.getHours() + ':' +
    (now.getMinutes() < 10 ? '0' : '') + now.getMinutes() + ':' +
    (now.getSeconds() < 10 ? '0' : '') + now.getSeconds();

  var newLog = {
    level: levels[Math.floor(Math.random() * levels.length)],
    message: messages[Math.floor(Math.random() * messages.length)],
    time: timeStr
  };
  mockLogs.unshift(newLog);
  if (mockLogs.length > 15) mockLogs.pop();
  renderLogList();
  showSnackbar('Logs refreshed');
}

// ——— Charts ———

// Traffic Chart (Line chart)
function drawTrafficChart() {
  var canvas = document.getElementById('trafficChart');
  if (!canvas) return;
  var ctx = canvas.getContext('2d');
  var w = canvas.width;
  var h = canvas.height;

  ctx.clearRect(0, 0, w, h);

  var data = [3200, 4100, 3800, 5200, 4800, 6100, 8400];
  var labels = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
  var maxVal = Math.max.apply(null, data) * 1.15;
  var padding = { top: 20, right: 20, bottom: 30, left: 45 };
  var chartW = w - padding.left - padding.right;
  var chartH = h - padding.top - padding.bottom;

  // Grid lines
  ctx.strokeStyle = '#E7E0EC';
  ctx.lineWidth = 0.5;
  for (var i = 0; i <= 4; i++) {
    var y = padding.top + (chartH / 4) * i;
    ctx.beginPath();
    ctx.moveTo(padding.left, y);
    ctx.lineTo(w - padding.right, y);
    ctx.stroke();

    // Y-axis labels
    var val = Math.round(maxVal - (maxVal / 4) * i);
    ctx.fillStyle = '#79747E';
    ctx.font = '10px Roboto';
    ctx.textAlign = 'right';
    ctx.fillText(val >= 1000 ? (val / 1000).toFixed(1) + 'K' : val, padding.left - 6, y + 3);
  }

  // X-axis labels
  ctx.textAlign = 'center';
  data.forEach(function (val, idx) {
    var x = padding.left + (chartW / (data.length - 1)) * idx;
    ctx.fillStyle = '#79747E';
    ctx.font = '10px Roboto';
    ctx.fillText(labels[idx], x, h - 8);
  });

  // Gradient fill
  var gradient = ctx.createLinearGradient(0, padding.top, 0, h - padding.bottom);
  gradient.addColorStop(0, 'rgba(103, 80, 164, 0.25)');
  gradient.addColorStop(1, 'rgba(103, 80, 164, 0.02)');

  ctx.beginPath();
  data.forEach(function (val, idx) {
    var x = padding.left + (chartW / (data.length - 1)) * idx;
    var y = padding.top + chartH - (val / maxVal) * chartH;
    if (idx === 0) ctx.moveTo(x, y);
    else ctx.lineTo(x, y);
  });
  ctx.lineTo(padding.left + chartW, h - padding.bottom);
  ctx.lineTo(padding.left, h - padding.bottom);
  ctx.closePath();
  ctx.fillStyle = gradient;
  ctx.fill();

  // Line
  ctx.beginPath();
  data.forEach(function (val, idx) {
    var x = padding.left + (chartW / (data.length - 1)) * idx;
    var y = padding.top + chartH - (val / maxVal) * chartH;
    if (idx === 0) ctx.moveTo(x, y);
    else ctx.lineTo(x, y);
  });
  ctx.strokeStyle = '#6750A4';
  ctx.lineWidth = 2.5;
  ctx.lineJoin = 'round';
  ctx.stroke();

  // Dots
  data.forEach(function (val, idx) {
    var x = padding.left + (chartW / (data.length - 1)) * idx;
    var y = padding.top + chartH - (val / maxVal) * chartH;
    ctx.beginPath();
    ctx.arc(x, y, 4, 0, Math.PI * 2);
    ctx.fillStyle = '#6750A4';
    ctx.fill();
    ctx.beginPath();
    ctx.arc(x, y, 2, 0, Math.PI * 2);
    ctx.fillStyle = '#fff';
    ctx.fill();
  });
}

// Gauge drawing
function drawGauge(canvasId, value, color) {
  var canvas = document.getElementById(canvasId);
  if (!canvas) return;
  var ctx = canvas.getContext('2d');
  var size = canvas.width;
  var center = size / 2;
  var radius = center - 12;
  var startAngle = 0.75 * Math.PI;
  var endAngle = 2.25 * Math.PI;
  var range = endAngle - startAngle;

  ctx.clearRect(0, 0, size, size);

  // Background arc
  ctx.beginPath();
  ctx.arc(center, center, radius, startAngle, endAngle);
  ctx.strokeStyle = '#E7E0EC';
  ctx.lineWidth = 10;
  ctx.lineCap = 'round';
  ctx.stroke();

  // Value arc
  var valueAngle = startAngle + (value / 100) * range;
  ctx.beginPath();
  ctx.arc(center, center, radius, startAngle, valueAngle);
  ctx.strokeStyle = color;
  ctx.lineWidth = 10;
  ctx.lineCap = 'round';
  ctx.stroke();
}

function drawGauges() {
  drawGauge('cpuGauge', 42, '#6750A4');
  drawGauge('memGauge', 67, '#009688');
  drawGauge('diskGauge', 31, '#E65100');
}

// Response Time Chart (Bar chart)
function drawResponseChart() {
  var canvas = document.getElementById('responseChart');
  if (!canvas) return;
  var ctx = canvas.getContext('2d');
  var w = canvas.width;
  var h = canvas.height;

  ctx.clearRect(0, 0, w, h);

  var data = [120, 145, 98, 167, 134, 189, 142, 156, 112, 178, 125, 148];
  var labels = ['00', '02', '04', '06', '08', '10', '12', '14', '16', '18', '20', '22'];
  var maxVal = Math.max.apply(null, data) * 1.2;
  var padding = { top: 15, right: 15, bottom: 25, left: 40 };
  var chartW = w - padding.left - padding.right;
  var chartH = h - padding.top - padding.bottom;
  var barWidth = (chartW / data.length) * 0.6;
  var gap = (chartW / data.length) * 0.4;

  // Grid
  ctx.strokeStyle = '#E7E0EC';
  ctx.lineWidth = 0.5;
  for (var i = 0; i <= 3; i++) {
    var y = padding.top + (chartH / 3) * i;
    ctx.beginPath();
    ctx.moveTo(padding.left, y);
    ctx.lineTo(w - padding.right, y);
    ctx.stroke();

    var val = Math.round(maxVal - (maxVal / 3) * i);
    ctx.fillStyle = '#79747E';
    ctx.font = '9px Roboto';
    ctx.textAlign = 'right';
    ctx.fillText(val + 'ms', padding.left - 4, y + 3);
  }

  // Bars
  data.forEach(function (val, idx) {
    var x = padding.left + (chartW / data.length) * idx + gap / 2;
    var barH = (val / maxVal) * chartH;
    var y = padding.top + chartH - barH;

    // Bar gradient
    var grad = ctx.createLinearGradient(x, y, x, padding.top + chartH);
    if (val > 160) {
      grad.addColorStop(0, '#E65100');
      grad.addColorStop(1, '#FF8A65');
    } else if (val > 130) {
      grad.addColorStop(0, '#FF9800');
      grad.addColorStop(1, '#FFB74D');
    } else {
      grad.addColorStop(0, '#009688');
      grad.addColorStop(1, '#4DB6AC');
    }

    // Rounded top bar
    var r = 3;
    ctx.beginPath();
    ctx.moveTo(x + r, y);
    ctx.lineTo(x + barWidth - r, y);
    ctx.quadraticCurveTo(x + barWidth, y, x + barWidth, y + r);
    ctx.lineTo(x + barWidth, padding.top + chartH);
    ctx.lineTo(x, padding.top + chartH);
    ctx.lineTo(x, y + r);
    ctx.quadraticCurveTo(x, y, x + r, y);
    ctx.closePath();
    ctx.fillStyle = grad;
    ctx.fill();

    // X label
    ctx.fillStyle = '#79747E';
    ctx.font = '9px Roboto';
    ctx.textAlign = 'center';
    ctx.fillText(labels[idx], x + barWidth / 2, h - 6);
  });
}

// ——— Onboarding Stepper ———
function nextStep(current) {
  if (current === 1) {
    // Validate step 1
    var name = document.getElementById('obFullName').value.trim();
    var email = document.getElementById('obEmail').value.trim();
    var dept = document.getElementById('obDepartment').value;

    var valid = true;
    document.getElementById('errFullName').textContent = '';
    document.getElementById('errEmail').textContent = '';
    document.getElementById('errDepartment').textContent = '';

    if (!name) {
      document.getElementById('errFullName').textContent = 'Full name is required';
      valid = false;
    }
    if (!email || email.indexOf('@') === -1) {
      document.getElementById('errEmail').textContent = 'Valid email is required';
      valid = false;
    }
    if (!dept) {
      document.getElementById('errDepartment').textContent = 'Please select a department';
      valid = false;
    }
    if (!valid) return;
  }

  if (current === 3) {
    // Build review
    buildReview();
  }

  // Move to next step
  document.getElementById('step' + current).classList.remove('active');
  document.getElementById('step' + (current + 1)).classList.add('active');

  // Update stepper
  var steps = document.querySelectorAll('.step');
  var lines = document.querySelectorAll('.step-line');

  steps.forEach(function (s, idx) {
    s.classList.remove('active', 'completed');
    if (idx < current) s.classList.add('completed');
    if (idx === current) s.classList.add('active');
  });

  lines.forEach(function (l, idx) {
    l.classList.remove('active', 'completed');
    if (idx < current) l.classList.add('completed');
    if (idx === current - 1) l.classList.add('active');
  });

  currentOnboardStep = current + 1;
}

function prevStep(current) {
  document.getElementById('step' + current).classList.remove('active');
  document.getElementById('step' + (current - 1)).classList.add('active');

  var steps = document.querySelectorAll('.step');
  var lines = document.querySelectorAll('.step-line');

  steps.forEach(function (s, idx) {
    s.classList.remove('active', 'completed');
    if (idx < current - 2) s.classList.add('completed');
    if (idx === current - 2) s.classList.add('active');
  });

  lines.forEach(function (l, idx) {
    l.classList.remove('active', 'completed');
    if (idx < current - 2) l.classList.add('completed');
    if (idx === current - 2) l.classList.add('active');
  });

  currentOnboardStep = current - 1;
}

function buildReview() {
  var name = document.getElementById('obFullName').value.trim();
  var email = document.getElementById('obEmail').value.trim();
  var dept = document.getElementById('obDepartment').value;
  var phone = document.getElementById('obPhone').value.trim();
  var role = document.querySelector('input[name="obRole"]:checked').value;
  var perms = [];
  document.querySelectorAll('.perm-check:checked').forEach(function (cb) {
    perms.push(cb.value.replace(/_/g, ' '));
  });

  var html = '<div class="review-group">' +
    '<div class="review-label">Full Name</div>' +
    '<div class="review-value">' + name + '</div>' +
    '</div>' +
    '<div class="review-group">' +
    '<div class="review-label">Email</div>' +
    '<div class="review-value">' + email + '</div>' +
    '</div>' +
    '<div class="review-group">' +
    '<div class="review-label">Department</div>' +
    '<div class="review-value">' + (dept.charAt(0).toUpperCase() + dept.slice(1)) + '</div>' +
    '</div>';

  if (phone) {
    html += '<div class="review-group">' +
      '<div class="review-label">Phone</div>' +
      '<div class="review-value">' + phone + '</div>' +
      '</div>';
  }

  html += '<div class="review-group">' +
    '<div class="review-label">Role</div>' +
    '<div class="review-value">' + (role.charAt(0).toUpperCase() + role.slice(1)) + '</div>' +
    '</div>' +
    '<div class="review-group">' +
    '<div class="review-label">Permissions</div>' +
    '<div class="review-tags">';

  perms.forEach(function (p) {
    html += '<span class="review-tag">' + p + '</span>';
  });

  html += '</div></div>';

  document.getElementById('reviewContent').innerHTML = html;
}

function submitOnboarding() {
  var name = document.getElementById('obFullName').value.trim();
  var email = document.getElementById('obEmail').value.trim();
  var role = document.querySelector('input[name="obRole"]:checked').value;

  // Add to mock users
  var initials = name.split(' ').map(function (n) { return n[0]; }).join('').toUpperCase();
  var avatarClasses = ['avatar-purple', 'avatar-teal', 'avatar-orange', 'avatar-blue', 'avatar-pink'];
  var newUser = {
    id: mockUsers.length + 1,
    name: name,
    email: email,
    role: role,
    department: document.getElementById('obDepartment').value,
    avatar: initials.substring(0, 2),
    avatarClass: avatarClasses[Math.floor(Math.random() * avatarClasses.length)],
    lastActive: 'Just now'
  };
  mockUsers.unshift(newUser);

  // Show success
  showSuccessOverlay('User Created!', name + ' has been onboarded successfully');

  // Reset form after delay
  setTimeout(function () {
    resetOnboardingForm();
    navigateTo('manage-users');
    renderUserList();
  }, 2000);
}

function resetOnboardingForm() {
  document.getElementById('obFullName').value = '';
  document.getElementById('obEmail').value = '';
  document.getElementById('obDepartment').value = '';
  document.getElementById('obPhone').value = '';
  document.querySelectorAll('input[name="obRole"]').forEach(function (r) { r.checked = r.value === 'developer'; });
  document.querySelectorAll('.perm-check').forEach(function (c) { c.checked = false; });

  // Reset stepper
  currentOnboardStep = 1;
  document.querySelectorAll('.form-step').forEach(function (s, idx) {
    s.classList.toggle('active', idx === 0);
  });
  document.querySelectorAll('.step').forEach(function (s, idx) {
    s.classList.remove('completed', 'active');
    if (idx === 0) s.classList.add('active');
  });
  document.querySelectorAll('.step-line').forEach(function (l, idx) {
    l.classList.remove('completed', 'active');
    if (idx === 0) l.classList.add('active');
  });

  // Clear errors
  document.querySelectorAll('.form-error').forEach(function (e) { e.textContent = ''; });
}

// ——— Add Consumer ———
function generateApiKey() {
  var chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
  var key = 'ak_';
  for (var i = 0; i < 32; i++) {
    key += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  document.getElementById('generatedKey').textContent = key;
  showSnackbar('API key generated');
}

function updateRateLabel(value) {
  document.getElementById('rateLimitValue').textContent = value + ' req/min';
}

function submitConsumer() {
  var appName = document.getElementById('consAppName').value.trim();
  var email = document.getElementById('consEmail').value.trim();

  var valid = true;
  document.getElementById('errConsApp').textContent = '';
  document.getElementById('errConsEmail').textContent = '';

  if (!appName) {
    document.getElementById('errConsApp').textContent = 'Application name is required';
    valid = false;
  }
  if (!email || email.indexOf('@') === -1) {
    document.getElementById('errConsEmail').textContent = 'Valid email is required';
    valid = false;
  }
  if (!valid) return;

  var key = document.getElementById('generatedKey').textContent;
  if (key === 'Click generate to create key') {
    showSnackbar('Please generate an API key first');
    return;
  }

  showSuccessOverlay('Consumer Registered!', appName + ' has been added successfully');

  setTimeout(function () {
    // Reset form
    document.getElementById('consAppName').value = '';
    document.getElementById('consOrg').value = '';
    document.getElementById('consEmail').value = '';
    document.getElementById('consDesc').value = '';
    document.getElementById('generatedKey').textContent = 'Click generate to create key';
    document.getElementById('consRateLimit').value = 100;
    document.getElementById('rateLimitValue').textContent = '100 req/min';
    navigateTo('manage-apis');
  }, 2000);
}

// ——— Add API Dialog ———
function showAddApiDialog() {
  var overlay = document.getElementById('dialogOverlay');
  var body = document.getElementById('dialogBody');
  var confirm = document.getElementById('dialogConfirm');

  document.getElementById('dialogTitle').textContent = 'Add New API';

  body.innerHTML = '<div class="form-group">' +
    '<label class="form-label">API Name</label>' +
    '<input type="text" class="form-input" id="dlgApiName" placeholder="My New API">' +
    '</div>' +
    '<div class="form-group">' +
    '<label class="form-label">Base Endpoint</label>' +
    '<input type="text" class="form-input" id="dlgApiEndpoint" placeholder="/api/v1/resource">' +
    '</div>' +
    '<div class="form-group">' +
    '<label class="form-label">Version</label>' +
    '<input type="text" class="form-input" id="dlgApiVersion" placeholder="v1.0.0">' +
    '</div>';

  confirm.textContent = 'Add API';
  confirm.onclick = function () {
    var name = document.getElementById('dlgApiName').value.trim();
    var endpoint = document.getElementById('dlgApiEndpoint').value.trim();
    var version = document.getElementById('dlgApiVersion').value.trim() || 'v1.0.0';

    if (!name || !endpoint) {
      showSnackbar('Name and endpoint are required');
      return;
    }

    mockAPIs.unshift({
      id: mockAPIs.length + 1,
      name: name,
      version: version,
      endpoint: endpoint,
      status: 'active',
      requests: '0/min',
      latency: '-',
      consumers: 0
    });

    renderAPIList();
    closeDialog();
    showSnackbar(name + ' added successfully');
  };

  overlay.classList.add('show');
}

function closeDialog() {
  document.getElementById('dialogOverlay').classList.remove('show');
}

// ——— Success Overlay ———
function showSuccessOverlay(title, subtitle) {
  var pageContent = document.getElementById('pageContent');
  var overlay = document.createElement('div');
  overlay.className = 'success-overlay';
  overlay.innerHTML = '<div class="success-check">' +
    '<svg viewBox="0 0 24 24"><path d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z"/></svg>' +
    '</div>' +
    '<div class="success-text">' + title + '</div>' +
    '<div class="success-subtext">' + subtitle + '</div>';
  pageContent.appendChild(overlay);

  setTimeout(function () {
    if (overlay.parentNode) {
      overlay.parentNode.removeChild(overlay);
    }
  }, 2000);
}

// ——— Snackbar ———
function showSnackbar(message) {
  var snackbar = document.getElementById('snackbar');
  snackbar.textContent = message;
  snackbar.classList.add('show');
  setTimeout(function () {
    snackbar.classList.remove('show');
  }, 2500);
}
