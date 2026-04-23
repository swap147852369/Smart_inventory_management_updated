let currentPreview = null;

async function renderPOGenerator() {
  const el = document.getElementById('page-container');

  el.innerHTML = `
    <div class="section-title"><i class="bi bi-lightning-charge me-2"></i>PO Generator (MRP Engine)</div>
    <div class="row g-3">
      <!-- Input Panel -->
      <div class="col-lg-4">
        <div class="form-panel">
          <h6 class="fw-bold mb-3"><i class="bi bi-search me-1 text-warning"></i>Generate PO</h6>
          <div class="mb-3">
            <label class="form-label small fw-semibold">Material ID</label>
            <input id="gen-matId" type="number" class="form-control" placeholder="e.g. 101"/>
          </div>
          <button class="btn btn-warning w-100 fw-bold" onclick="generatePO()">
            <i class="bi bi-gear me-1"></i>Run MRP & Generate PO
          </button>

          <hr class="my-3"/>
          <h6 class="fw-bold mb-2"><i class="bi bi-cpu me-1 text-info"></i>5-Day Simulation</h6>
          <div class="mb-2">
            <label class="form-label small fw-semibold">Material ID</label>
            <input id="sim-matId" type="number" class="form-control form-control-sm" placeholder="e.g. 101"/>
          </div>
          <button class="btn btn-info btn-sm w-100 text-white" onclick="runSimulation()">
            <i class="bi bi-play-circle me-1"></i>Run Simulation
          </button>
        </div>

        <!-- Alerts Panel -->
        <div class="form-panel mt-3">
          <h6 class="fw-bold mb-2"><i class="bi bi-bell me-1 text-danger"></i>Alerts</h6>
          <div class="mb-2">
            <input id="alert-matId" type="number" class="form-control form-control-sm" placeholder="Material ID (blank = all)"/>
          </div>
          <button class="btn btn-danger btn-sm w-100" onclick="loadAlerts()">
            <i class="bi bi-exclamation-triangle me-1"></i>Check Alerts
          </button>
          <div id="alerts-result" class="mt-3"></div>
        </div>
      </div>

      <!-- Preview & Results -->
      <div class="col-lg-8">
        <div id="po-preview-area">
          <div class="text-center text-muted py-5">
            <i class="bi bi-lightning-charge" style="font-size:3rem;opacity:.3"></i>
            <p class="mt-2">Enter a Material ID and click Generate PO to begin</p>
          </div>
        </div>
        <div id="sim-result-area" class="mt-3"></div>
        <div id="po-history-area" class="mt-3"></div>
      </div>
    </div>
  `;
}

async function generatePO() {
  const id = parseInt(document.getElementById('gen-matId').value);
  if (!id) { showToast('Enter a material ID', 'error'); return; }

  document.getElementById('po-preview-area').innerHTML = spinner();
  try {
    const preview = await API.generatePO(id);
    currentPreview = preview;
    renderPreview(preview);
    loadPOHistory(id);
  } catch (e) {
    document.getElementById('po-preview-area').innerHTML =
      `<div class="alert alert-danger">Error: ${e.message}</div>`;
  }
}

function renderPreview(p) {
  document.getElementById('po-preview-area').innerHTML = `
    <div id="po-preview-card" class="p-4">
      <h5 class="fw-bold mb-3">
        <i class="bi bi-file-earmark-plus text-indigo me-2"></i>
        PO Preview — ${p.materialName} (ID: ${p.materialId})
      </h5>

      <!-- MRP Calculation Breakdown -->
      <div class="row g-2 mb-3">
        <div class="col-6 col-md-3">
          <div class="bg-white rounded-3 p-2 text-center border">
            <div class="fs-5 fw-bold text-primary">${p.currentStock}</div>
            <div class="small text-muted">Current Stock</div>
          </div>
        </div>
        <div class="col-6 col-md-3">
          <div class="bg-white rounded-3 p-2 text-center border">
            <div class="fs-5 fw-bold text-danger">${p.demand}</div>
            <div class="small text-muted">Demand</div>
          </div>
        </div>
        <div class="col-6 col-md-3">
          <div class="bg-white rounded-3 p-2 text-center border">
            <div class="fs-5 fw-bold text-success">${p.incomingStock}</div>
            <div class="small text-muted">Incoming Stock</div>
          </div>
        </div>
        <div class="col-6 col-md-3">
          <div class="bg-white rounded-3 p-2 text-center border">
            <div class="fs-5 fw-bold text-warning">${p.safetyStock}</div>
            <div class="small text-muted">Safety Stock</div>
          </div>
        </div>
      </div>

      <div class="alert alert-info py-2 mb-3">
        <small><strong>MRP Formula:</strong> (Demand + Safety Stock) − (Current Stock + Incoming) = (${p.demand} + ${p.safetyStock}) − (${p.currentStock} + ${p.incomingStock}) = <strong>${p.calculatedQty}</strong></small>
      </div>

      <!-- Editable Fields -->
      <div class="row g-3 mb-3">
        <div class="col-md-6">
          <label class="form-label fw-semibold small">Order Quantity</label>
          <input id="approve-qty" type="number" class="form-control" value="${p.calculatedQty}" min="0"/>
        </div>
        <div class="col-md-6">
          <label class="form-label fw-semibold small">Delivery Date</label>
          <input id="approve-date" type="date" class="form-control" value="${p.suggestedDeliveryDate}"/>
        </div>
      </div>

      ${p.calculatedQty === 0 ? `<div class="alert alert-success py-2 mb-3">✅ No PO needed — stock levels are sufficient.</div>` : ''}

      <div class="d-flex gap-2">
        <button class="btn btn-success px-4 fw-bold" onclick="approvePO()">
          <i class="bi bi-check-circle me-1"></i>Approve PO
        </button>
        <button class="btn btn-outline-secondary" onclick="cancelPO()">
          <i class="bi bi-x-circle me-1"></i>Cancel
        </button>
      </div>
    </div>
  `;
}

async function approvePO() {
  if (!currentPreview) return;
  const qty  = parseInt(document.getElementById('approve-qty').value);
  const date = document.getElementById('approve-date').value;
  if (!qty || qty <= 0) { showToast('Quantity must be > 0', 'error'); return; }
  if (!date) { showToast('Select a delivery date', 'error'); return; }

  const po = {
    materialId: currentPreview.materialId,
    orderQty: qty,
    orderDate: new Date().toISOString().split('T')[0],
    deliveryDate: date,
    status: 'ORDERED',
    arrivalStatus: 'IN_TRANSIT'
  };

  try {
    const saved = await API.approvePO(po);
    showToast(`PO #${saved.poId} approved successfully!`);
    currentPreview = null;
    document.getElementById('po-preview-area').innerHTML = `
      <div class="alert alert-success">
        <i class="bi bi-check-circle me-2"></i>
        <strong>PO #${saved.poId} created</strong> for Material ${saved.materialId} — Qty: ${saved.orderQty}, Delivery: ${saved.deliveryDate}
      </div>`;
    loadPOHistory(po.materialId);
    if (window.refreshStockMovement) {
      window.refreshStockMovement(po.materialId);
    }
  } catch (e) { showToast('Error: ' + e.message, 'error'); }
}

function cancelPO() {
  currentPreview = null;
  document.getElementById('po-preview-area').innerHTML = `
    <div class="text-center text-muted py-5">
      <i class="bi bi-x-circle" style="font-size:3rem;opacity:.3"></i>
      <p class="mt-2">PO generation cancelled</p>
    </div>`;
}

async function loadPOHistory(materialId) {
  const area = document.getElementById('po-history-area');
  try {
    const pos = await API.getPOHistory(materialId);
    if (!pos.length) { area.innerHTML = ''; return; }
    area.innerHTML = `
      <div class="table-card p-3">
        <h6 class="fw-bold mb-2"><i class="bi bi-clock-history me-1"></i>PO History — Material ${materialId}</h6>
        <table class="table table-sm mb-0">
          <thead><tr><th>PO ID</th><th>Qty</th><th>Order Date</th><th>Delivery Date</th><th>Status</th><th>Arrival</th></tr></thead>
          <tbody>${pos.map(poRow).join('')}</tbody>
        </table>
      </div>`;
  } catch (e) { area.innerHTML = ''; }
}

async function runSimulation() {
  const id = parseInt(document.getElementById('sim-matId').value);
  if (!id) { showToast('Enter a material ID for simulation', 'error'); return; }

  document.getElementById('sim-result-area').innerHTML = spinner();
  try {
    const sim = await API.simulate(id);
    renderSimulation(sim);
  } catch (e) {
    document.getElementById('sim-result-area').innerHTML = `<div class="alert alert-danger">Error: ${e.message}</div>`;
  }
}

function renderSimulation(sim) {
  const rows = sim.forecast.map(d => {
    let cls = 'sim-row-ok';
    if (d.stock <= 0) cls = 'sim-row-critical';
    else if (d.note && d.note.includes('⚠')) cls = 'sim-row-warn';
    return `<tr class="${cls}">
      <td>${d.date}</td>
      <td><strong>${d.stock}</strong></td>
      <td>${d.note || '—'}</td>
    </tr>`;
  }).join('');

  document.getElementById('sim-result-area').innerHTML = `
    <div class="table-card p-3">
      <h6 class="fw-bold mb-2"><i class="bi bi-cpu me-1 text-info"></i>5-Day Simulation — ${sim.materialName}</h6>
      <table class="table table-sm mb-0">
        <thead><tr><th>Date</th><th>Projected Stock</th><th>Note</th></tr></thead>
        <tbody>${rows}</tbody>
      </table>
      <small class="text-muted">🟢 OK &nbsp; 🟡 Low stock &nbsp; 🔴 Critical</small>
    </div>`;
}

async function loadAlerts() {
  const idInput = document.getElementById('alert-matId').value;
  const id = idInput ? parseInt(idInput) : null;

  document.getElementById('alerts-result').innerHTML = spinner();
  try {
    const alerts = await API.getAlerts(id);
    if (!alerts.length) {
      document.getElementById('alerts-result').innerHTML = `<p class="text-success small mt-2">✅ No alerts</p>`;
      return;
    }
    const iconMap = { CRITICAL: '🔴', WARNING: '⚠️', HIGH: '📦', DELIVERY_DELAY: '⏳' };
    const colorMap = { CRITICAL: 'danger', WARNING: 'warning', HIGH: 'info' };
    document.getElementById('alerts-result').innerHTML = alerts.map(a => `
      <div class="alert alert-${colorMap[a.severity] || 'secondary'} py-1 px-2 mb-1 small">
        ${iconMap[a.type] || '⏳'} <strong>${a.type.replace('_', ' ')}</strong><br/>
        ${a.materialName} — ${a.message}
      </div>`).join('');
  } catch (e) {
    document.getElementById('alerts-result').innerHTML = `<p class="text-danger small">Error: ${e.message}</p>`;
  }
}

function poRow(p) {
  return `<tr>
    <td><span class="badge bg-dark">${p.poId}</span></td>
    <td>${p.orderQty}</td>
    <td>${p.orderDate}</td>
    <td>${p.deliveryDate}</td>
    <td>${statusBadge(p.status)}</td>
    <td>${statusBadge(p.arrivalStatus)}</td>
  </tr>`;
}
