(() => {
  const API = 'http://localhost:8080/api';
  let state = { items: [], categories: [], bills: [], billDraftItems: [] };

  document.querySelectorAll('.nav-item').forEach(nav => nav.addEventListener('click', () => setPage(nav.dataset.page)));
  document.getElementById('modal-overlay').addEventListener('click', e => { if (e.target.id === 'modal-overlay') closeModal(); });
  setPage('dashboard');

  function setPage(page) {
    document.querySelectorAll('.nav-item').forEach(n => n.classList.toggle('active', n.dataset.page === page));
    document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
    document.getElementById(`page-${page}`).classList.add('active');
    if (page === 'dashboard') initDashboard();
    if (page === 'inventory') initInventory();
    if (page === 'categories') initCategories();
    if (page === 'billing') initBilling();
    if (page === 'bills') initBills();
  }

  async function api(path, options = {}) {
    const res = await fetch(`${API}${path}`, { headers: { 'Content-Type': 'application/json' }, ...options });
    if (!res.ok) throw new Error(await res.text());
    return res.json();
  }

  function pageHeader(title, subtitle, right = '') {
    return `<div class="page-header"><div><h2 class="page-title">${title}</h2><div class="page-subtitle">${subtitle}</div></div><div>${right}</div></div>`;
  }

  async function initDashboard() {
    const el = document.getElementById('page-dashboard');
    try {
      const [items, bills] = await Promise.all([api('/items'), api('/bills')]);
      state.items = items;
      state.bills = bills;
      const totalItems = items.length;
      const stockValue = items.reduce((s, i) => s + (i.price * i.stock), 0);
      const totalBills = bills.length;
      const revenue = bills.reduce((s, b) => s + b.total, 0);
      const lowStock = items.filter(i => i.stock < 10);
      const recent = bills.slice(0, 5);
      el.innerHTML = `${pageHeader('Dashboard', 'Inventory and billing overview')}
      <div class="stats-grid">
        ${stat('Items', totalItems, '📦', '#d6bcfa')}
        ${stat('Stock Value', formatCurrency(stockValue), '💰', '#fbd38d')}
        ${stat('Bills', totalBills, '🧾', '#9ae6b4')}
        ${stat('Revenue', formatCurrency(revenue), '📈', '#90cdf4')}
      </div>
      <div class="card" style="margin-bottom:12px;"><h3>Low Stock</h3>${tableLowStock(lowStock)}</div>
      <div class="card"><h3>Recent Bills</h3>${tableRecentBills(recent)}</div>`;
    } catch (e) { showToast('Failed to load dashboard', 'error'); }
  }

  function stat(label, value, icon, bg) {
    return `<div class="stat"><div class="stat-label">${label}</div><div class="stat-value">${value}</div><div class="stat-icon" style="background:${bg}">${icon}</div></div>`;
  }

  function tableLowStock(items) {
    return `<div class="table-wrap"><table><thead><tr><th>Name</th><th>Category</th><th>Stock</th><th>Status</th></tr></thead><tbody>${items.map(i => `<tr><td>${i.name}</td><td>${i.categoryName}</td><td>${i.stock}</td><td>${statusBadge(i.stock)}</td></tr>`).join('') || '<tr><td colspan="4">No low stock items</td></tr>'}</tbody></table></div>`;
  }
  function tableRecentBills(bills) {
    return `<div class="table-wrap"><table><thead><tr><th>Bill#</th><th>Customer</th><th>Date</th><th>Total</th></tr></thead><tbody>${bills.map(b => `<tr><td>#${b.id}</td><td>${b.customerName}</td><td>${formatDate(b.createdAt)}</td><td>${formatCurrency(b.total)}</td></tr>`).join('') || '<tr><td colspan="4">No bills yet</td></tr>'}</tbody></table></div>`;
  }

  async function initInventory() {
    const el = document.getElementById('page-inventory');
    const [items, categories] = await Promise.all([api('/items'), api('/categories')]);
    state.items = items;
    state.categories = categories;
    el.innerHTML = `${pageHeader('Inventory', 'Manage products and stock', '<button id="add-item-btn" class="btn-primary">Add Item</button>')}
      <div class="search-row"><input id="inv-search" placeholder="Search by item name"></div>
      <div id="inventory-table">${inventoryTable(items)}</div>`;
    document.getElementById('inv-search').addEventListener('input', e => {
      const q = e.target.value.toLowerCase();
      document.getElementById('inventory-table').innerHTML = inventoryTable(items.filter(i => i.name.toLowerCase().includes(q)));
      bindInventoryActions();
    });
    document.getElementById('add-item-btn').addEventListener('click', () => openItemModal());
    bindInventoryActions();
  }

  function inventoryTable(items) {
    return `<div class="table-wrap"><table><thead><tr><th>Name</th><th>Category</th><th>Price</th><th>Stock</th><th>Unit</th><th>Status</th><th>Actions</th></tr></thead><tbody>${items.map(i => `<tr><td>${i.name}</td><td>${i.categoryName}</td><td>${formatCurrency(i.price)}</td><td>${i.stock}</td><td>${i.unit}</td><td>${statusBadge(i.stock)}</td><td><button class="icon-btn" title="Edit" data-action="edit" data-id="${i.id}">✎</button><button class="icon-btn" title="Update Stock" data-action="stock" data-id="${i.id}">▤</button><button class="icon-btn" title="Delete" data-action="delete" data-id="${i.id}">🗑</button></td></tr>`).join('')}</tbody></table></div>`;
  }

  function bindInventoryActions() {
    document.querySelectorAll('#inventory-table button').forEach(b => b.addEventListener('click', async () => {
      const id = Number(b.dataset.id);
      const action = b.dataset.action;
      const item = state.items.find(i => i.id === id);
      if (action === 'edit') return openItemModal(item);
      if (action === 'stock') return openStockModal(item);
      if (action === 'delete') {
        if (!confirm('Delete item?')) return;
        try { await api(`/items?id=${id}`, { method: 'DELETE' }); showToast('Item deleted', 'success'); initInventory(); } catch { showToast('Delete failed', 'error'); }
      }
    }));
  }

  function openItemModal(item = null) {
    const opts = state.categories.map(c => `<option value="${c.id}" ${item && item.categoryId === c.id ? 'selected' : ''}>${c.name}</option>`).join('');
    const body = `<div class="form-row"><label>Name</label><input id="m-name" value="${item ? item.name : ''}"></div>
      <div class="form-row"><label>Category</label><select id="m-category">${opts}</select></div>
      <div class="form-row"><label>Price</label><input id="m-price" type="number" step="0.01" value="${item ? item.price : ''}"></div>
      <div class="form-row"><label>Stock</label><input id="m-stock" type="number" value="${item ? item.stock : 0}"></div>
      <div class="form-row"><label>Unit</label><select id="m-unit">${['pcs','kg','pack','set','bottle','bag','litre'].map(u => `<option ${item && item.unit===u?'selected':''}>${u}</option>`).join('')}</select></div>`;
    showModal(item ? 'Edit Item' : 'Add Item', body, async () => {
      const payload = { id: item ? item.id : undefined, name: val('m-name'), categoryId: Number(val('m-category')), price: Number(val('m-price')), stock: Number(val('m-stock')), unit: val('m-unit') };
      if (!payload.name) return showToast('Name is required', 'error');
      try {
        await api('/items', { method: item ? 'PUT' : 'POST', body: JSON.stringify(payload) });
        closeModal();
        showToast(item ? 'Item updated' : 'Item added', 'success');
        initInventory();
      } catch { showToast('Save failed', 'error'); }
    });
  }

  function openStockModal(item) {
    const body = `<div class="form-row"><label>Item</label><input value="${item.name}" disabled></div><div class="form-row"><label>Current Stock</label><input value="${item.stock}" disabled></div><div class="form-row"><label>New Stock</label><input id="m-stock-new" type="number" value="${item.stock}"></div>`;
    showModal('Update Stock', body, async () => {
      try {
        await api('/items', { method: 'PUT', body: JSON.stringify({ id: item.id, name: item.name, categoryId: item.categoryId, price: item.price, stock: Number(val('m-stock-new')), unit: item.unit }) });
        closeModal();
        showToast('Stock updated', 'success');
        initInventory();
      } catch { showToast('Stock update failed', 'error'); }
    });
  }

  async function initCategories() {
    const el = document.getElementById('page-categories');
    const [categories, items] = await Promise.all([api('/categories'), api('/items')]);
    state.categories = categories;
    el.innerHTML = `${pageHeader('Categories', 'Create and inspect categories', '<button id="add-cat-btn" class="btn-primary">Add Category</button>')}
      <div class="table-wrap"><table><thead><tr><th>Name</th><th>Item Count</th></tr></thead><tbody>${categories.map(c => `<tr><td>${c.name}</td><td>${items.filter(i => i.categoryId === c.id).length}</td></tr>`).join('')}</tbody></table></div>`;
    document.getElementById('add-cat-btn').addEventListener('click', () => {
      showModal('Add Category', '<div class="form-row"><label>Name</label><input id="cat-name"></div>', async () => {
        const name = val('cat-name');
        if (!name) return showToast('Name is required', 'error');
        try { await api('/categories', { method: 'POST', body: JSON.stringify({ name }) }); closeModal(); showToast('Category added', 'success'); initCategories(); } catch { showToast('Add failed', 'error'); }
      });
    });
  }

  async function initBilling() {
    const el = document.getElementById('page-billing');
    const items = await api('/items');
    state.items = items;
    state.billDraftItems = [];
    el.innerHTML = `${pageHeader('New Bill', 'Create customer bill and update stock')}
      <div class="billing-layout">
        <div class="card"><div class="search-row"><input id="bill-search" placeholder="Search item by name"></div><div id="bill-item-pool"></div><h3>Bill Items</h3><div id="bill-items-table"></div></div>
        <div class="card"><div class="form-row"><label>Customer Name</label><input id="customer-name"></div><div class="form-row"><label>Phone</label><input id="customer-phone"></div><div class="form-row"><label>Tax %</label><input id="tax-percent" type="number" value="18"></div><div class="form-row"><label>Discount ₹</label><input id="discount" type="number" value="0"></div><div class="form-row"><label>Payment Mode</label><select id="payment-mode"><option>Cash</option><option>Card</option><option>UPI</option></select></div><div id="bill-summary"></div><button id="generate-bill" class="btn-primary" style="width:100%;margin-top:10px;">Generate Bill</button></div>
      </div>`;
    renderBillPool(items);
    renderBillDraft();
    document.getElementById('bill-search').addEventListener('input', e => renderBillPool(items.filter(i => i.name.toLowerCase().includes(e.target.value.toLowerCase()))));
    document.getElementById('tax-percent').addEventListener('input', renderBillDraft);
    document.getElementById('discount').addEventListener('input', renderBillDraft);
    document.getElementById('generate-bill').addEventListener('click', generateBill);
  }

  function renderBillPool(items) {
    document.getElementById('bill-item-pool').innerHTML = `<div class="table-wrap"><table><thead><tr><th>Name</th><th>Price</th><th>Stock</th><th></th></tr></thead><tbody>${items.map(i => `<tr><td>${i.name}</td><td>${formatCurrency(i.price)}</td><td>${i.stock}</td><td><button class="btn-outline btn-sm" data-add-item="${i.id}">Add</button></td></tr>`).join('')}</tbody></table></div>`;
    document.querySelectorAll('[data-add-item]').forEach(btn => btn.addEventListener('click', () => {
      const item = state.items.find(i => i.id === Number(btn.dataset.addItem));
      const found = state.billDraftItems.find(x => x.itemId === item.id);
      if (found) found.quantity += 1; else state.billDraftItems.push({ itemId: item.id, itemName: item.name, price: item.price, quantity: 1, total: item.price });
      renderBillDraft();
    }));
  }

  function renderBillDraft() {
    state.billDraftItems.forEach(i => i.total = i.price * i.quantity);
    document.getElementById('bill-items-table').innerHTML = `<div class="table-wrap"><table><thead><tr><th>Item</th><th>Price</th><th>Qty</th><th>Total</th><th></th></tr></thead><tbody>${state.billDraftItems.map((i, idx) => `<tr><td>${i.itemName}</td><td>${formatCurrency(i.price)}</td><td><input type="number" min="1" value="${i.quantity}" data-qty="${idx}" style="width:72px;height:32px;"></td><td>${formatCurrency(i.total)}</td><td><button class="icon-btn" data-rm="${idx}">✕</button></td></tr>`).join('') || '<tr><td colspan="5">No items selected</td></tr>'}</tbody></table></div>`;
    document.querySelectorAll('[data-qty]').forEach(inp => inp.addEventListener('input', () => { state.billDraftItems[Number(inp.dataset.qty)].quantity = Math.max(1, Number(inp.value || 1)); renderBillDraft(); }));
    document.querySelectorAll('[data-rm]').forEach(btn => btn.addEventListener('click', () => { state.billDraftItems.splice(Number(btn.dataset.rm), 1); renderBillDraft(); }));
    const subtotal = state.billDraftItems.reduce((s, i) => s + i.total, 0);
    const taxPercent = Number(val('tax-percent') || 18);
    const discount = Number(val('discount') || 0);
    const taxAmount = subtotal * taxPercent / 100;
    const total = subtotal + taxAmount - discount;
    document.getElementById('bill-summary').innerHTML = `<div class="bill-summary-line"><span>Subtotal</span><span>${formatCurrency(subtotal)}</span></div><div class="bill-summary-line"><span>Tax</span><span>${formatCurrency(taxAmount)}</span></div><div class="bill-summary-line"><span>Discount</span><span>${formatCurrency(discount)}</span></div><div class="bill-summary-line bill-total"><span>Total</span><span>${formatCurrency(total)}</span></div>`;
  }

  async function generateBill() {
    const customerName = val('customer-name').trim();
    if (!customerName) return showToast('Customer name is required', 'error');
    if (!state.billDraftItems.length) return showToast('Add at least one item', 'error');
    const subtotal = state.billDraftItems.reduce((s, i) => s + i.total, 0);
    const taxPercent = Number(val('tax-percent') || 18);
    const discount = Number(val('discount') || 0);
    const taxAmount = subtotal * taxPercent / 100;
    const total = subtotal + taxAmount - discount;
    const payload = { customerName, customerPhone: val('customer-phone'), subtotal, taxPercent, taxAmount, discount, total, paymentMode: val('payment-mode'), items: state.billDraftItems };
    try {
      const result = await api('/bills', { method: 'POST', body: JSON.stringify(payload) });
      showToast('Bill created', 'success');
      showBillPreview({ ...payload, id: result.id, createdAt: new Date().toISOString() });
      initBilling();
    } catch (e) { showToast('Bill creation failed', 'error'); }
  }

  function showBillPreview(bill) {
    const html = `<div><div style="font-size:20px;font-weight:700;margin-bottom:8px;">Receipt #${bill.id}</div><div>${formatDate(bill.createdAt)}</div><div style="margin-top:6px;">${bill.customerName} ${bill.customerPhone || ''}</div><div class="table-wrap" style="margin-top:10px;"><table><thead><tr><th>Item</th><th>Qty</th><th>Total</th></tr></thead><tbody>${bill.items.map(i => `<tr><td>${i.itemName}</td><td>${i.quantity}</td><td>${formatCurrency(i.total)}</td></tr>`).join('')}</tbody></table></div><div style="margin-top:12px;">Total: <b>${formatCurrency(bill.total)}</b></div><button id="print-bill" class="btn-outline" style="margin-top:12px;">Print</button></div>`;
    showModal('Bill Preview', html, null, true);
    document.getElementById('print-bill').addEventListener('click', () => window.print());
  }

  async function initBills() {
    const el = document.getElementById('page-bills');
    const bills = await api('/bills');
    state.bills = bills;
    el.innerHTML = `${pageHeader('Bill History', 'View and manage bills')}
      <div class="search-row"><input id="bill-filter" placeholder="Filter by customer"><input id="bill-from" type="date"><input id="bill-to" type="date"></div>
      <div id="bills-table">${billsTable(bills)}</div>`;
    const apply = () => {
      const q = val('bill-filter').toLowerCase();
      const from = val('bill-from');
      const to = val('bill-to');
      const filtered = bills.filter(b => {
        const matchName = b.customerName.toLowerCase().includes(q);
        const date = new Date(b.createdAt);
        const okFrom = !from || date >= new Date(from + 'T00:00:00');
        const okTo = !to || date <= new Date(to + 'T23:59:59');
        return matchName && okFrom && okTo;
      });
      document.getElementById('bills-table').innerHTML = billsTable(filtered);
      bindBillActions();
    };
    ['bill-filter','bill-from','bill-to'].forEach(id => document.getElementById(id).addEventListener('input', apply));
    bindBillActions();
  }

  function billsTable(bills) {
    return `<div class="table-wrap"><table><thead><tr><th>Bill#</th><th>Customer</th><th>Date</th><th>Payment</th><th>Items</th><th>Total</th><th>Actions</th></tr></thead><tbody>${bills.map(b => `<tr><td>#${b.id}</td><td>${b.customerName}</td><td>${formatDate(b.createdAt)}</td><td>${b.paymentMode}</td><td></td><td>${formatCurrency(b.total)}</td><td><button class="icon-btn" data-bill-view="${b.id}">👁</button><button class="icon-btn" data-bill-del="${b.id}">🗑</button></td></tr>`).join('')}</tbody></table></div>`;
  }

  function bindBillActions() {
    document.querySelectorAll('[data-bill-view]').forEach(btn => btn.addEventListener('click', async () => {
      try { const bill = await api(`/bills?id=${btn.dataset.billView}`); showBillPreview(bill); } catch { showToast('Could not load bill', 'error'); }
    }));
    document.querySelectorAll('[data-bill-del]').forEach(btn => btn.addEventListener('click', async () => {
      if (!confirm('Delete bill and restore stock?')) return;
      try { await api(`/bills?id=${btn.dataset.billDel}`, { method: 'DELETE' }); showToast('Bill deleted', 'success'); initBills(); } catch { showToast('Delete failed', 'error'); }
    }));
  }

  function showModal(title, htmlContent, onSave, noSave = false) {
    const overlay = document.getElementById('modal-overlay');
    const box = document.getElementById('modal-box');
    box.innerHTML = `<div class="modal-header"><strong>${title}</strong><button id="modal-close" class="icon-btn">✕</button></div><div class="modal-body">${htmlContent}</div><div class="modal-footer">${noSave ? '' : '<button id="modal-save" class="btn-primary">Save</button>'}<button id="modal-cancel" class="btn-outline">Cancel</button></div>`;
    overlay.classList.remove('hidden');
    document.getElementById('modal-close').onclick = closeModal;
    document.getElementById('modal-cancel').onclick = closeModal;
    if (!noSave) document.getElementById('modal-save').onclick = onSave;
  }

  function closeModal() {
    document.getElementById('modal-overlay').classList.add('hidden');
    document.getElementById('modal-box').innerHTML = '';
  }

  function showToast(message, type = 'info') {
    const wrap = document.getElementById('toast-container');
    const t = document.createElement('div');
    t.className = `toast ${type}`;
    t.textContent = message;
    wrap.appendChild(t);
    setTimeout(() => t.remove(), 3000);
  }

  function statusBadge(stock) {
    if (stock === 0) return '<span class="badge-danger">Out of Stock</span>';
    if (stock < 10) return '<span class="badge-warning">Low Stock</span>';
    return '<span class="badge-success">In Stock</span>';
  }

  function formatCurrency(n) { return '₹' + Number(n).toFixed(2); }
  function formatDate(d) { return new Date(d).toLocaleString('en-IN', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' }); }
  function val(id) { const el = document.getElementById(id); return el ? el.value : ''; }
})();
