async function renderStockMovement() {
  const el = document.getElementById('page-container');
  try {
    const template = await fetch('/pages/stock-movement.html');
    el.innerHTML = await template.text();
  } catch (e) {
    el.innerHTML = `<div class="alert alert-danger">Unable to load stock movement page.</div>`;
  }
}

async function loadStockMovement(materialId) {
  const container = document.getElementById('stock-movement-result');
  const id = materialId || parseInt(document.getElementById('stock-material-id').value);
  if (!id) {
    container.innerHTML = `<div class="alert alert-warning">Please enter a valid material ID.</div>`;
    return;
  }

  container.innerHTML = spinner();
  try {
    const movements = await API.getStockMovement(id);
    container.innerHTML = buildStockMovementTable(movements, id);
  } catch (error) {
    container.innerHTML = `<div class="alert alert-danger">Error loading stock movement: ${error.message}</div>`;
  }
}

function buildStockMovementTable(movements, materialId) {
  if (!movements || !movements.length) {
    return `<div class="alert alert-info">No stock movement history found for material ${materialId}.</div>`;
  }

  const rows = movements.map(log => {
    const cls = log.closingStock < 0 ? 'table-danger' : log.closingStock <= 0 ? 'table-warning' : 'table-success';
    return `<tr class="${cls}">
      <td>${log.date}</td>
      <td>${log.openingStock}</td>
      <td>${log.inward}</td>
      <td>${log.outward}</td>
      <td>${log.closingStock}</td>
      <td>${log.referenceType}</td>
      <td>${log.referenceId}</td>
    </tr>`;
  }).join('');

  return `
    <div class="table-card">
      <div class="d-flex align-items-center justify-content-between mb-3">
        <div><strong>Stock movement history</strong> — Material ${materialId}</div>
        <span class="badge bg-primary">${movements.length} entries</span>
      </div>
      <div class="table-scroll">
        <table class="table table-sm table-hover mb-0">
          <thead>
            <tr>
              <th>Date</th>
              <th>Opening</th>
              <th>Inward</th>
              <th>Outward</th>
              <th>Closing</th>
              <th>Type</th>
              <th>Reference</th>
            </tr>
          </thead>
          <tbody>${rows}</tbody>
        </table>
      </div>
      <div class="mt-3 small text-muted">Red rows indicate negative stock. Yellow indicates zero or low stock. Green indicates normal flow.</div>
    </div>`;
}

window.refreshStockMovement = async function(materialId) {
  const page = document.querySelector('.nav-link.nav-page.active')?.dataset.page;
  if (page !== 'stock-movement') {
    return;
  }
  const input = document.getElementById('stock-material-id');
  const id = materialId || (input ? parseInt(input.value) : null);
  if (id) {
    await loadStockMovement(id);
  }
};
