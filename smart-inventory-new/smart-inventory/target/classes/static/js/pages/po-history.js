async function renderPOHistory() {
  const el = document.getElementById('page-container');
  el.innerHTML = `
    <div class="section-title"><i class="bi bi-clock-history me-2"></i>PO History</div>
    <div class="row mb-3 align-items-end g-2">
      <div class="col-md-4">
        <label class="form-label small fw-semibold">Material ID</label>
        <div class="input-group input-group-sm">
          <input id="hist-material-id" type="number" class="form-control" placeholder="Enter material ID" />
          <button class="btn btn-primary" onclick="loadPOHistory()"><i class="bi bi-search"></i></button>
        </div>
      </div>
    </div>
    <div id="hist-table-wrap">
      <div class="alert alert-secondary">Enter a Material ID and click load to view approved PO history from purchase_orders_final.csv.</div>
    </div>
  `;
}

function buildHistoryTable(pos) {
  if (!pos.length) {
    return `<div class="alert alert-info p-3">No approved PO history found for this material.</div>`;
  }

  return `
    <div class="table-scroll">
      <table class="table table-hover mb-0">
        <thead>
          <tr><th>PO ID</th><th>Order Qty</th><th>Order Date</th><th>Delivery Date</th><th>Status</th><th>Arrival</th><th>Action</th></tr>
        </thead>
        <tbody>${pos.map(p => {
          const canReceive = p.type === 'APPROVED' && p.arrivalStatus !== 'RECEIVED';
          return `
          <tr>
            <td><span class="badge bg-dark">${p.poId}</span></td>
            <td><strong>${p.orderQty}</strong></td>
            <td>${p.orderDate}</td>
            <td>${p.deliveryDate}</td>
            <td>${statusBadge(p.status)}</td>
            <td>${statusBadge(p.arrivalStatus)}</td>
            <td>${canReceive ? `<button class="btn btn-sm btn-success" onclick="receiveGoods(${p.poId}, ${p.materialId})">Receive Goods</button>` : '<span class="text-muted">-</span>'}</td>
          </tr>`;
        }).join('')}
        </tbody>
      </table>
    </div>`;
}

async function loadPOHistory(materialId) {
  const area = document.getElementById('hist-table-wrap');
  const id = materialId || parseInt(document.getElementById('hist-material-id').value);

  if (!id) {
    area.innerHTML = `<div class="alert alert-warning p-3">Enter a valid material ID to load history.</div>`;
    return;
  }

  area.innerHTML = spinner();
  try {
    const pos = await API.getPOHistory(id);
    area.innerHTML = buildHistoryTable(pos);
  } catch (e) {
    area.innerHTML = `<div class="alert alert-danger p-3">Error loading PO history: ${e.message}</div>`;
  }
}

async function receiveGoods(poId, materialId) {
  try {
    const res = await API.receiveGoods(poId);
    showToast(res.message || `Goods received for PO ${poId}`);
    await loadPOHistory(materialId);
    if (window.refreshStockMovement) await window.refreshStockMovement(materialId);
    if (window.refreshMaterials) await window.refreshMaterials();
  } catch (e) {
    showToast('GRN failed: ' + e.message, 'error');
  }
}
