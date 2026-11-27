'use strict';

/* Tienda de demostración local para fines académicos: sin pagos, correos ni datos reales. */
const products = [
  { id: 'P-01', name: 'Laptop', category: 'Computadoras', price: 2500, stock: 5, emoji: '💻' },
  { id: 'P-02', name: 'Mouse', category: 'Accesorios', price: 60, stock: 10, emoji: '🖱️' },
  { id: 'P-03', name: 'Libro', category: 'Libros', price: 80, stock: 8, emoji: '📘' },
  { id: 'P-04', name: 'Camiseta', category: 'Ropa', price: 50, stock: 0, emoji: '👕' }
];

const users = new Map();  // Sólo en memoria: se restablece al recargar la página.
const cart = new Map();
let currentUser = null;
let lastOrderSequence = 0;
let processing = false;
const $ = id => document.getElementById(id);
const money = value => 'S/ ' + value.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function alertMessage(message, error = false) {
  const element = $('flash-message');
  element.textContent = message;
  element.hidden = false;
  element.classList.toggle('error', error);
}
function hideMessage() {
  $('flash-message').hidden = true;
}
function showView(view) {
  document.querySelectorAll('.view').forEach(element => element.hidden = element.id !== `view-${view}`);
  hideMessage();
  if (view === 'products') renderProducts();
  if (view === 'cart') renderCart();
  if (view === 'checkout') $('checkout-total').textContent = money(cartTotal());
  updateNav();
}
function updateNav() {
  $('nav-login').hidden = currentUser !== null;
  $('nav-register').hidden = currentUser !== null;
  $('nav-logout').hidden = currentUser === null;
  $('welcome').hidden = currentUser === null;
  $('welcome').textContent = currentUser ? `Sesión iniciada: ${currentUser.name}` : '';
  $('cart-count').textContent = `(${Array.from(cart.values()).reduce((sum, quantity) => sum + quantity, 0)})`;
}
function renderProducts() {
  $('product-list').innerHTML = products.map(product => `
    <article class="product" data-product="${product.id}">
      <div class="emoji" aria-hidden="true">${product.emoji}</div>
      <div class="tag">${product.category}</div><h3>${product.name}</h3>
      <div class="price">${money(product.price)}</div>
      <p class="stock">Stock: ${product.stock}</p>
      <button type="button" data-add="${product.id}" ${product.stock === 0 ? 'disabled' : ''}>
        ${product.stock === 0 ? 'Sin stock' : 'Agregar al carrito'}
      </button>
    </article>
  `).join('');
}
function cartTotal() {
  return products.reduce((sum, product) => sum + product.price * (cart.get(product.id) || 0), 0);
}
function addProduct(id) {
  const product = products.find(item => item.id === id);
  if (!product || product.stock === 0) return alertMessage('Este producto no está disponible.', true);
  const next = (cart.get(id) || 0) + 1;
  if (next > product.stock) return alertMessage('No hay stock suficiente.', true);
  cart.set(id, next);
  updateNav();
  alertMessage(`${product.name} agregado al carrito.`);
}
function renderCart() {
  const entries = products.filter(product => cart.has(product.id));
  $('cart-items').innerHTML = entries.length ? entries.map(product => `
    <div class="cart-row" data-cart-product="${product.id}">
      <div><span class="product-name">${product.name}</span><small>${money(product.price)} c/u · ${product.category}</small></div>
      <div class="cart-controls"><label>Cantidad <input type="number" min="1" max="${product.stock}" value="${cart.get(product.id)}" data-qty="${product.id}" style="width:75px"></label>
      <button type="button" data-remove="${product.id}">Eliminar</button></div>
      <strong>${money(product.price * cart.get(product.id))}</strong>
    </div>
  `).join('') : '<p id="cart-empty">El carrito está vacío.</p>';
  $('cart-subtotal').textContent = money(cartTotal());
  $('go-checkout').disabled = entries.length === 0;
  updateNav();
}
function changeQuantity(id, raw) {
  const product = products.find(item => item.id === id);
  const quantity = Number(raw);
  if (!product || !Number.isInteger(quantity) || quantity < 1 || quantity > product.stock) {
    alertMessage(`Cantidad inválida: ingresa un número entre 1 y ${product ? product.stock : 0}.`, true);
    renderCart();
    return;
  }
  cart.set(id, quantity);
  renderCart();
}

$('nav-products').addEventListener('click', () => showView('products'));
$('nav-cart').addEventListener('click', () => showView('cart'));
$('nav-register').addEventListener('click', () => showView('register'));
$('nav-login').addEventListener('click', () => showView('login'));
$('nav-logout').addEventListener('click', () => {
  currentUser = null;
  cart.clear();
  showView('login');
  alertMessage('Sesión finalizada.');
});
$('continue-shopping').addEventListener('click', () => showView('products'));
$('back-products').addEventListener('click', () => showView('products'));

$('register-form').addEventListener('submit', event => {
  event.preventDefault();
  const name = $('register-name').value.trim();
  const email = $('register-email').value.trim().toLowerCase();
  const password = $('register-password').value;
  if (name.length < 3 || !emailPattern.test(email) || password.length < 8) {
    return alertMessage('Registro inválido: nombre, correo válido y contraseña de al menos 8 caracteres son obligatorios.', true);
  }
  if (users.has(email)) return alertMessage('El correo ya está registrado.', true);
  users.set(email, { name, password });
  $('register-form').reset();
  showView('login');
  $('login-email').value = email;
  alertMessage('Cuenta creada correctamente. Ahora inicia sesión.');
});

$('login-form').addEventListener('submit', event => {
  event.preventDefault();
  const email = $('login-email').value.trim().toLowerCase();
  const password = $('login-password').value;
  const user = users.get(email);
  if (!user || user.password !== password) return alertMessage('Correo o contraseña incorrectos.', true);
  currentUser = { email, name: user.name };
  $('login-form').reset();
  showView('products');
  alertMessage('Inicio de sesión correcto.');
});

$('product-list').addEventListener('click', event => {
  const button = event.target.closest('button[data-add]');
  if (button) addProduct(button.dataset.add);
});
$('cart-items').addEventListener('change', event => {
  const element = event.target.closest('input[data-qty]');
  if (element) changeQuantity(element.dataset.qty, element.value);
});
$('cart-items').addEventListener('click', event => {
  const button = event.target.closest('button[data-remove]');
  if (button) {
    cart.delete(button.dataset.remove);
    renderCart();
  }
});
$('go-checkout').addEventListener('click', () => {
  if (!cart.size) return alertMessage('Agrega al menos un producto.', true);
  if (!currentUser) {
    showView('login');
    return alertMessage('Debes iniciar sesión para continuar al checkout.', true);
  }
  $('ship-name').value = currentUser.name;
  showView('checkout');
});

$('checkout-form').addEventListener('submit', event => {
  event.preventDefault();
  if (processing) return;
  const recipient = $('ship-name').value.trim();
  const address = $('ship-address').value.trim();
  const city = $('ship-city').value.trim();
  const phone = $('ship-phone').value.trim();
  const billType = $('bill-type').value;
  const documentNumber = $('bill-document').value.trim();
  const payment = $('payment-method').value;
  const validDoc = billType === 'boleta' ? /^\d{8}$/.test(documentNumber) : /^\d{11}$/.test(documentNumber);
  if (!recipient || address.length < 8 || !city || !/^\d{9}$/.test(phone) || !validDoc) {
    return alertMessage('Datos de checkout inválidos: revisa envío, teléfono (9 dígitos) y documento (DNI 8 / RUC 11).', true);
  }
  if (!currentUser || !cart.size) return alertMessage('No existe una sesión o carrito válidos.', true);
  if (payment === 'rechazado') return alertMessage('Pago rechazado por el simulador. No se creó ningún pedido.', true);
  if (payment === 'pendiente') return alertMessage('Pago pendiente. Aún no se confirmó ningún pedido.', true);
  processing = true;
  $('confirm-order').disabled = true;
  const subtotal = money(cartTotal());
  const summary = products.filter(product => cart.has(product.id))
    .map(product => `${product.name} x ${cart.get(product.id)}`).join(', ');
  const id = `QA-${String(++lastOrderSequence).padStart(4, '0')}`;
  $('order-id').textContent = `N.º de pedido: ${id}`;
  $('order-summary').textContent = `Productos: ${summary}. Total: ${subtotal}. Envío a: ${address}, ${city}.`;
  $('email-body').textContent = `Para: ${currentUser.email}. Pedido ${id}. Productos: ${summary}. Total: ${subtotal}. Correo simulado; no se envía un mensaje real.`;
  cart.clear();
  $('checkout-form').reset();
  processing = false;
  $('confirm-order').disabled = false;
  showView('confirmation');
});

// El DOM se inicia mostrando el catálogo, sin sesión de usuario.
showView('products');
