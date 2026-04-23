async function renderMaterials() {
  const el = document.getElementById('page-container');
  el.innerHTML = spinner();

  let materials, criticalAlert;
  try {
    [materials, criticalAlert] = await Promise.all([
      API.getMaterials(),
      API.getLowestCriticalMaterial()
    ]);
  }
  catch (e) { el.innerHTML = `<div class="alert alert-danger">Error: ${e.message}</div>`; return; }

  el.innerHTML = `
    <div class="section-title"><i class="bi bi-box-seam me-2"></i>Materials</div>
    <div class="row g-3">
      <!-- Table -->
      <div class="col-lg-9">
        <div class="table-card">
          <div class="table-scroll">
            <table class="table table-hover mb-0" id="mat-table">
              <thead>
                <tr>
                  <th>ID</th><th>Name</th><th>Stock</th><th>Reorder Lvl</th>
                  <th>Max Stock</th><th>Lead Time</th><th>Safety Stock</th><th>MOQ</th><th>Status</th>
                </tr>
              </thead>
              <tbody>${materials.map(matRow).join('')}</tbody>
            </table>
          </div>
        </div>
      </div>

      <!-- Add Stock Form -->
      <div class="col-lg-3">
        <div class="form-panel">
          <h6 class="fw-bold mb-3"><i class="bi bi-plus-circle me-1 text-success"></i>Add Stock</h6>
          <div class="mb-3">
            <label class="form-label small fw-semibold">Material ID</label>
            <input id="stockMatId" type="number" class="form-control form-control-sm" placeholder="e.g. 101"/>
          </div>
          <div class="mb-3">
            <label class="form-label small fw-semibold">Quantity</label>
            <input id="stockQty" type="number" class="form-control form-control-sm" placeholder="e.g. 100"/>
          </div>
          <button class="btn btn-success btn-sm w-100" onclick="submitAddStock()">
            <i class="bi bi-plus-lg me-1"></i>Add Stock
          </button>
        </div>
      </div>
    </div>
    <div class="row mt-1">
      <div class="col-12">
        ${renderCriticalAlert(criticalAlert)}
      </div>
    </div>
  `;
}

function matRow(m) {
  const pct = Math.min(100, Math.round((m.currentStock / m.maxStock) * 100));
  let barColor = 'bg-success';
  if (m.currentStock <= 0) barColor = 'bg-danger';
  else if (m.currentStock < m.reorderLevel) barColor = 'bg-warning';

  let statusBadgeHtml = `<span class="badge bg-success">OK</span>`;
  if (m.currentStock <= 0) statusBadgeHtml = `<span class="badge bg-danger">Critical</span>`;
  else if (m.currentStock < m.reorderLevel) statusBadgeHtml = `<span class="badge bg-warning text-dark">Low Stock</span>`;

  return `<tr>
    <td><span class="badge bg-secondary">${m.materialId}</span></td>
    <td class="fw-semibold">${m.materialName}</td>
    <td>
      <div>${m.currentStock}</div>
      <div class="progress mt-1" style="height:4px;min-width:60px">
        <div class="progress-bar ${barColor}" style="width:${pct}%"></div>
      </div>
    </td>
    <td>${m.reorderLevel}</td>
    <td>${m.maxStock}</td>
    <td>${m.leadTime}d</td>
    <td>${m.safetyStock}</td>
    <td>${m.moq}</td>
    <td>${statusBadgeHtml}</td>
  </tr>`;
}

function renderCriticalAlert(alert) {
  if (!alert || !alert.materialId) {
    return `
      <div class="materials-alert-card materials-alert-card-safe">
        <div class="materials-alert-title">Stock Status Stable</div>
        <div class="materials-alert-message">All materials are currently at or above their safety stock level.</div>
      </div>
    `;
  }

  const severityClass = alert.severity === 'CRITICAL'
    ? 'materials-alert-severity-critical'
    : 'materials-alert-severity-low';

  return `
    <div class="materials-alert-card">
      <div class="d-flex flex-wrap justify-content-between align-items-start gap-3">
        <div>
          <div class="materials-alert-title">&#9888; Urgent Attention Required</div>
          <div class="materials-alert-subtitle">Lowest stock item currently below safety threshold.</div>
        </div>
        <span class="materials-alert-severity ${severityClass}">${alert.severity}</span>
      </div>
      <div class="materials-alert-grid">
        <div class="materials-alert-metric">
          <span class="materials-alert-label">Material ID</span>
          <strong>${alert.materialId}</strong>
        </div>
        <div class="materials-alert-metric">
          <span class="materials-alert-label">Current Stock</span>
          <strong>${alert.currentStock}</strong>
        </div>
        <div class="materials-alert-metric">
          <span class="materials-alert-label">Safety Stock</span>
          <strong>${alert.safetyStock}</strong>
        </div>
        <div class="materials-alert-metric">
          <span class="materials-alert-label">Shortage</span>
          <strong>${alert.shortage}</strong>
        </div>
      </div>
    </div>
  `;
}

async function submitAddStock() {
  const id = parseInt(document.getElementById('stockMatId').value);
  const qty = parseInt(document.getElementById('stockQty').value);
  if (!id || !qty || qty <= 0) { showToast('Enter valid material ID and quantity', 'error'); return; }
  try {
    const res = await API.addStock(id, qty);
    if (res.success) { showToast(`Stock updated for material ${id}`); await renderMaterials(); }
    else showToast(res.message, 'error');
  } catch (e) { showToast('Error: ' + e.message, 'error'); }
}

window.refreshMaterials = async function() {
  const page = document.querySelector('.nav-link.nav-page.active')?.dataset.page;
  if (page !== 'materials') return;
  await renderMaterials();
};
