let stockChart = null, pieChart = null;

async function renderDashboard() {
  const el = document.getElementById('page-container');
  el.innerHTML = spinner();

  let data;
  try { data = await API.getDashboard(); }
  catch (e) { el.innerHTML = `<div class="alert alert-danger">Failed to load dashboard: ${e.message}</div>`; return; }

  const alertsHtml = renderAlertsList(data.alerts || []);
  const criticalCount = (data.alerts || []).filter(a => a.severity === 'CRITICAL').length;

  el.innerHTML = `
    <div class="section-title"><i class="bi bi-speedometer2 me-2"></i>Dashboard</div>

    <!-- Summary Cards -->
    <div class="row g-3 mb-4">
      ${summaryCard('Total Materials', data.totalMaterials, 'bi-box-seam', '#3b82f6', '#eff6ff')}
      ${summaryCard('Customer Orders', data.totalOrders, 'bi-cart3', '#8b5cf6', '#f5f3ff')}
      ${summaryCard('Purchase Orders', data.totalPO, 'bi-file-earmark-text', '#10b981', '#ecfdf5')}
      ${summaryCard('Critical Items', criticalCount, 'bi-exclamation-triangle', '#ef4444', '#fef2f2')}
    </div>

    <!-- Charts -->
    <div class="row g-3 mb-4">
      <div class="col-lg-8">
        <div class="chart-card h-100">
          <h6 class="fw-bold text-muted mb-3"><i class="bi bi-bar-chart me-1"></i>Stock vs Demand</h6>
          <canvas id="stockChart" height="90"></canvas>
        </div>
      </div>
      <div class="col-lg-4">
        <div class="chart-card h-100">
          <h6 class="fw-bold text-muted mb-3"><i class="bi bi-pie-chart me-1"></i>Stock Distribution</h6>
          <canvas id="pieChart"></canvas>
        </div>
      </div>
    </div>

    <!-- Alerts -->
    <div class="row g-3">
      <div class="col-12">
        <div class="table-card p-3">
          <h6 class="fw-bold mb-3"><i class="bi bi-bell me-1"></i>Active Alerts</h6>
          ${alertsHtml}
        </div>
      </div>
    </div>
  `;

  buildStockChart(data.chartData || []);
  buildPieChart(data.materials || []);
}

function summaryCard(title, value, icon, color, bg) {
  return `
    <div class="col-sm-6 col-xl-3">
      <div class="card stat-card p-3">
        <div class="d-flex align-items-center gap-3">
          <div class="icon-wrap" style="background:${bg};color:${color}">
            <i class="bi ${icon}"></i>
          </div>
          <div>
            <div class="fs-4 fw-bold" style="color:${color}">${value}</div>
            <div class="text-muted small">${title}</div>
          </div>
        </div>
      </div>
    </div>`;
}

function renderAlertsList(alerts) {
  if (!alerts.length) return `<p class="text-muted">✅ No active alerts</p>`;
  const iconMap = { CRITICAL: '🔴', WARNING: '⚠️', HIGH: '📦' };
  const colorMap = { CRITICAL: 'danger', WARNING: 'warning', HIGH: 'info' };
  return `<div class="d-flex flex-column gap-2">` +
    alerts.map(a => `
      <div class="alert alert-${colorMap[a.severity] || 'secondary'} mb-0 py-2 px-3 d-flex align-items-center gap-2">
        <span>${iconMap[a.severity] || '⏳'}</span>
        <div>
          <strong>${a.type.replace('_', ' ')}</strong> — Material #${a.materialId} (${a.materialName})<br/>
          <small>${a.message}</small>
        </div>
      </div>`).join('') + `</div>`;
}

function buildStockChart(chartData) {
  if (stockChart) stockChart.destroy();
  const ctx = document.getElementById('stockChart');
  if (!ctx) return;
  stockChart = new Chart(ctx, {
    type: 'bar',
    data: {
      labels: chartData.map(d => d.name),
      datasets: [
        { label: 'Current Stock', data: chartData.map(d => d.stock), backgroundColor: '#3b82f6cc' },
        { label: 'Demand', data: chartData.map(d => d.demand), backgroundColor: '#ef4444cc' },
        { label: 'Reorder Level', data: chartData.map(d => d.reorderLevel), backgroundColor: '#f59e0bcc', type: 'line', fill: false, borderColor: '#f59e0b', pointRadius: 4 }
      ]
    },
    options: {
      responsive: true,
      plugins: { legend: { position: 'top' } },
      scales: { y: { beginAtZero: true } }
    }
  });
}

function buildPieChart(materials) {
  if (pieChart) pieChart.destroy();
  const ctx = document.getElementById('pieChart');
  if (!ctx) return;
  const colors = ['#3b82f6','#8b5cf6','#10b981','#f59e0b','#ef4444','#0ea5e9','#ec4899'];
  pieChart = new Chart(ctx, {
    type: 'doughnut',
    data: {
      labels: materials.map(m => m.materialName),
      datasets: [{
        data: materials.map(m => m.currentStock),
        backgroundColor: materials.map((_, i) => colors[i % colors.length])
      }]
    },
    options: {
      responsive: true,
      plugins: { legend: { position: 'bottom', labels: { font: { size: 11 } } } }
    }
  });
}
