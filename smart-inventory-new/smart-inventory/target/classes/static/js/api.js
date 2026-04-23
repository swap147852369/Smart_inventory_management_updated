const API = {
  BASE: '/api',

  async get(path) {
    const res = await fetch(this.BASE + path);
    if (!res.ok) throw new Error(await res.text());
    return res.json();
  },

  async post(path, body) {
    const options = { method: 'POST' };
    if (body !== undefined && body !== null) {
      options.headers = { 'Content-Type': 'application/json' };
      options.body = JSON.stringify(body);
    }
    const res = await fetch(this.BASE + path, options);
    if (!res.ok) throw new Error(await res.text());
    return res.json();
  },

  getMaterials: () => API.get('/materials'),
  getLowestCriticalMaterial: () => API.get('/materials/critical-lowest'),
  addStock: (material_id, quantity) => API.post('/add-stock', { material_id, quantity }),
  getOrders: () => API.get('/orders'),
  addOrder: (order) => API.post('/add-order', order),
  getExistingPO: () => API.get('/existing-po'),
  generatePO: (id) => API.get(`/generate-po/${id}`),
  approvePO: (po) => API.post('/approve-po', po),
  receiveGoods: (poId) => API.post(`/receive-goods/${poId}`),
  getStockMovement: (id) => API.get(`/stock-log/${id}?t=${Date.now()}`),
  getPOHistory: (id) => id ? API.get(`/po-history/${id}`) : API.get('/po-history'),
  simulate: (id) => API.get(`/simulate/${id}`),
  getAlerts: (id) => id ? API.get(`/alerts/${id}`) : API.get('/alerts'),
  getDashboard: () => API.get('/dashboard'),
};

function showToast(msg, type = 'success') {
  const box = document.getElementById('toastBox');
  const msgEl = document.getElementById('toastMsg');
  box.className = `toast align-items-center text-white border-0 bg-${type === 'success' ? 'success' : type === 'error' ? 'danger' : 'warning'}`;
  msgEl.textContent = msg;
  bootstrap.Toast.getOrCreateInstance(box, { delay: 3000 }).show();
}

function statusBadge(status) {
  const map = {
    'ORDERED': 'badge-ordered', 'PARTIAL': 'badge-partial',
    'PENDING': 'badge-pending', 'RECEIVED': 'badge-received',
    'IN_TRANSIT': 'badge-intransit', 'IN TRANSIT': 'badge-intransit'
  };
  const cls = map[status?.toUpperCase()] || 'bg-secondary';
  return `<span class="badge ${cls}">${status || '-'}</span>`;
}

function spinner() {
  return `<div class="spinner-overlay"><div class="spinner-border text-primary"></div></div>`;
}
