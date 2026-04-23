async function renderOrders() {
  const el = document.getElementById('page-container');
  el.innerHTML = spinner();

  let orders;
  try { orders = await API.getOrders(); }
  catch (e) { el.innerHTML = `<div class="alert alert-danger">Error: ${e.message}</div>`; return; }

  el.innerHTML = `
    <div class="section-title"><i class="bi bi-cart me-2"></i>Customer Orders</div>
    <div class="row g-3">
      <div class="col-lg-9">
        <div class="table-card">
          <div class="table-scroll">
            <table class="table table-hover mb-0">
              <thead>
                <tr><th>Order ID</th><th>Material ID</th><th>Quantity</th><th>Order Date</th><th>Deadline</th><th>Status</th></tr>
              </thead>
              <tbody id="orders-tbody">
                ${orders.map(orderRow).join('')}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <div class="col-lg-3">
        <div class="form-panel">
          <h6 class="fw-bold mb-3"><i class="bi bi-plus-circle me-1 text-primary"></i>Add Order</h6>
          <div class="mb-2">
            <label class="form-label small fw-semibold">Material ID</label>
            <input id="ord-matId" type="number" class="form-control form-control-sm" placeholder="e.g. 101"/>
          </div>
          <div class="mb-2">
            <label class="form-label small fw-semibold">Quantity</label>
            <input id="ord-qty" type="number" class="form-control form-control-sm" placeholder="e.g. 50"/>
          </div>
          <div class="mb-2">
            <label class="form-label small fw-semibold">Order Date</label>
            <input id="ord-date" type="date" class="form-control form-control-sm"/>
          </div>
          <div class="mb-3">
            <label class="form-label small fw-semibold">Deadline</label>
            <input id="ord-deadline" type="date" class="form-control form-control-sm"/>
          </div>
          <button class="btn btn-primary btn-sm w-100" onclick="submitAddOrder()">
            <i class="bi bi-plus-lg me-1"></i>Add Order
          </button>
        </div>
      </div>
    </div>
  `;

  // Set today's date default
  document.getElementById('ord-date').valueAsDate = new Date();
}

function orderRow(o) {
  return `<tr>
    <td><span class="badge bg-secondary">${o.orderId}</span></td>
    <td>${o.materialId}</td>
    <td><strong>${o.quantity}</strong></td>
    <td>${o.orderDate}</td>
    <td>${o.orderDeadline}</td>
    <td>${statusBadge(o.status)}</td>
  </tr>`;
}

async function submitAddOrder() {
  const matId    = parseInt(document.getElementById('ord-matId').value);
  const qty      = parseInt(document.getElementById('ord-qty').value);
  const date     = document.getElementById('ord-date').value;
  const deadline = document.getElementById('ord-deadline').value;

  if (!matId || !qty || !deadline) { showToast('Fill all required fields', 'error'); return; }
  try {
    await API.addOrder({ materialId: matId, quantity: qty, orderDate: date, orderDeadline: deadline, status: 'PENDING' });
    showToast('Order added successfully');
    renderOrders();
  } catch (e) { showToast('Error: ' + e.message, 'error'); }
}
