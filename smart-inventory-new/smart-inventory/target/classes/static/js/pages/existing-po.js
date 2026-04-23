async function renderExistingPO() {
  const el = document.getElementById('page-container');
  el.innerHTML = spinner();

  let pos;
  try { pos = await API.getExistingPO(); }
  catch (e) { el.innerHTML = `<div class="alert alert-danger">Error: ${e.message}</div>`; return; }

  el.innerHTML = `
    <div class="section-title"><i class="bi bi-file-earmark-check me-2"></i>Existing Purchase Orders</div>
    <div class="table-card">
      <div class="table-scroll">
        <table class="table table-hover mb-0">
          <thead>
            <tr>
              <th>PO ID</th><th>Material ID</th><th>Order Qty</th><th>Received Qty</th>
              <th>Order Date</th><th>Expected Delivery</th><th>Status</th><th>Progress</th>
            </tr>
          </thead>
          <tbody>${pos.map(existingPORow).join('')}</tbody>
        </table>
      </div>
    </div>
  `;
}

function existingPORow(p) {
  const pct = p.orderQty > 0 ? Math.round((p.receivedQty / p.orderQty) * 100) : 0;
  let rowClass = '';
  if (p.status === 'PARTIAL') rowClass = 'table-warning';
  else if (p.status === 'PENDING') rowClass = 'table-info';
  else if (p.status === 'RECEIVED') rowClass = 'table-success';

  return `<tr class="${rowClass}">
    <td><span class="badge bg-dark">${p.poId}</span></td>
    <td>${p.materialId}</td>
    <td>${p.orderQty}</td>
    <td>${p.receivedQty}</td>
    <td>${p.orderDate}</td>
    <td>${p.expectedDeliveryDate}</td>
    <td>${statusBadge(p.status)}</td>
    <td style="min-width:100px">
      <div class="d-flex align-items-center gap-2">
        <div class="progress flex-grow-1" style="height:8px">
          <div class="progress-bar ${pct === 100 ? 'bg-success' : pct > 0 ? 'bg-warning' : 'bg-secondary'}"
               style="width:${pct}%"></div>
        </div>
        <small>${pct}%</small>
      </div>
    </td>
  </tr>`;
}
