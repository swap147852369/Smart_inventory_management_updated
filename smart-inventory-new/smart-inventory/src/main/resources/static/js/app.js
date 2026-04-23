const pages = {
  dashboard:    renderDashboard,
  materials:    renderMaterials,
  orders:       renderOrders,
  'existing-po': renderExistingPO,
  'po-generator': renderPOGenerator,
  'po-history': renderPOHistory,
  'stock-movement': renderStockMovement
};

let currentPage = 'dashboard';

function navigate(page) {
  currentPage = page;
  document.querySelectorAll('.nav-link.nav-page').forEach(link => {
    link.classList.toggle('active', link.dataset.page === page);
  });
  if (pages[page]) pages[page]();
}

document.querySelectorAll('.nav-link.nav-page').forEach(link => {
  link.addEventListener('click', e => {
    e.preventDefault();
    navigate(link.dataset.page);
  });
});

// Boot
navigate('dashboard');
