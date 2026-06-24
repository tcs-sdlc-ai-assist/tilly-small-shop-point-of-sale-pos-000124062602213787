(function () {
    'use strict';

    // ── State ──────────────────────────────────────────────────────────
    var cartItems = [];       // { productId, productName, unitPriceMinor, qty, discountMinor }
    var currentCategoryId = null;
    var categories = [];
    var currentSaleId = null;

    // ── DOM refs ───────────────────────────────────────────────────────
    var categoryTabs = document.getElementById('categoryTabs');
    var productGrid = document.getElementById('productGrid');
    var cartItemsEl = document.getElementById('cartItems');
    var subtotalEl = document.getElementById('subtotal');
    var discountEl = document.getElementById('discount');
    var taxEl = document.getElementById('tax');
    var totalEl = document.getElementById('total');
    var payBtn = document.getElementById('payBtn');
    var clearCartBtn = document.getElementById('clearCartBtn');
    var checkoutOverlay = document.getElementById('checkoutOverlay');
    var checkoutPanel = document.getElementById('checkoutPanel');

    // ── Helpers ────────────────────────────────────────────────────────
    function formatPrice(minor) {
        return '$' + (minor / 100).toFixed(2);
    }

    function apiHeaders() {
        return {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
        };
    }

    function handleAuthError(res) {
        if (res.status === 401) {
            window.location.href = '/login';
            return true;
        }
        return false;
    }

    // ── Categories ─────────────────────────────────────────────────────
    function loadCategories() {
        fetch('/api/categories', { headers: { 'Accept': 'application/json' } })
            .then(function (res) {
                if (handleAuthError(res)) return;
                if (!res.ok) throw new Error('Failed to load categories');
                return res.json();
            })
            .then(function (data) {
                if (!data) return;
                categories = data;
                renderCategoryTabs();
                if (categories.length > 0) {
                    selectCategory(categories[0].id);
                }
            })
            .catch(function (err) {
                categoryTabs.innerHTML = '<div class="text-sm text-error py-2">Failed to load categories</div>';
            });
    }

    function renderCategoryTabs() {
        var html = '';
        for (var i = 0; i < categories.length; i++) {
            var cat = categories[i];
            var active = cat.id === currentCategoryId;
            html += '<button type="button" data-cat-id="' + cat.id + '" role="tab" aria-selected="' + active + '" '
                + 'class="whitespace-nowrap px-4 py-2 rounded-xl text-sm font-semibold min-h-[48px] transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-primary focus:ring-offset-2 focus:ring-offset-background '
                + (active
                    ? 'bg-gradient-to-r from-primary to-secondary text-white shadow-lg shadow-primary/30'
                    : 'bg-surface-raised text-muted hover:text-foreground hover:bg-surface-raised/80 border border-border')
                + '" aria-label="Category: ' + cat.name + '">'
                + escapeHtml(cat.name)
                + '</button>';
        }
        categoryTabs.innerHTML = html;

        var btns = categoryTabs.querySelectorAll('[data-cat-id]');
        for (var j = 0; j < btns.length; j++) {
            btns[j].addEventListener('click', function () {
                selectCategory(parseInt(this.getAttribute('data-cat-id'), 10));
            });
        }
    }

    function selectCategory(categoryId) {
        currentCategoryId = categoryId;
        renderCategoryTabs();
        loadProducts(categoryId);
    }

    // ── Products ───────────────────────────────────────────────────────
    function loadProducts(categoryId) {
        var url = '/api/products';
        if (categoryId) {
            url += '?categoryId=' + categoryId;
        }
        productGrid.innerHTML = '<div class="col-span-full flex items-center justify-center py-12 text-muted text-sm">Loading products...</div>';

        fetch(url, { headers: { 'Accept': 'application/json' } })
            .then(function (res) {
                if (handleAuthError(res)) return;
                if (!res.ok) throw new Error('Failed to load products');
                return res.json();
            })
            .then(function (data) {
                if (!data) return;
                renderProducts(data);
            })
            .catch(function () {
                productGrid.innerHTML = '<div class="col-span-full flex items-center justify-center py-12 text-error text-sm">Failed to load products</div>';
            });
    }

    function renderProducts(products) {
        if (products.length === 0) {
            productGrid.innerHTML = '<div class="col-span-full flex flex-col items-center justify-center py-12 text-muted text-sm">'
                + '<svg class="w-12 h-12 mb-2 opacity-30" aria-hidden="true" fill="none" viewBox="0 0 24 24" stroke-width="1" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M20.25 7.5l-.625 10.632a2.25 2.25 0 01-2.247 2.118H6.622a2.25 2.25 0 01-2.247-2.118L3.75 7.5m8.25 3v6.75m0 0l-3-3m3 3l3-3M3.375 7.5h17.25c.621 0 1.125-.504 1.125-1.125v-1.5c0-.621-.504-1.125-1.125-1.125H3.375c-.621 0-1.125.504-1.125 1.125v1.5c0 .621.504 1.125 1.125 1.125z" /></svg>'
                + '<p>No products in this category</p></div>';
            return;
        }

        var html = '';
        for (var i = 0; i < products.length; i++) {
            var p = products[i];
            var stockLabel = p.stockQty !== null ? (' · ' + p.stockQty + ' left') : '';
            var outOfStock = p.stockQty !== null && p.stockQty <= 0;
            html += '<button type="button" data-product-id="' + p.id + '" '
                + (outOfStock ? 'disabled ' : '')
                + 'class="product-tile bg-surface-raised border border-border rounded-2xl p-4 flex flex-col items-center justify-center text-center min-h-[100px] transition-all duration-200 '
                + (outOfStock
                    ? 'opacity-40 cursor-not-allowed'
                    : 'hover:border-primary/50 hover:shadow-lg hover:shadow-primary/10 hover:-translate-y-0.5 active:translate-y-0')
                + ' focus:outline-none focus:ring-2 focus:ring-primary focus:ring-offset-2 focus:ring-offset-background" '
                + 'aria-label="Add ' + escapeHtml(p.name) + ' to cart, price ' + formatPrice(p.priceMinor) + '">'
                + '<span class="text-sm font-semibold text-foreground leading-tight mb-1">' + escapeHtml(p.name) + '</span>'
                + '<span class="text-lg font-bold text-secondary">' + formatPrice(p.priceMinor) + '</span>'
                + '<span class="text-xs text-muted mt-1">' + escapeHtml(p.categoryName || '') + stockLabel + '</span>'
                + '</button>';
        }
        productGrid.innerHTML = html;

        var tiles = productGrid.querySelectorAll('[data-product-id]');
        for (var j = 0; j < tiles.length; j++) {
            tiles[j].addEventListener('click', function () {
                var id = parseInt(this.getAttribute('data-product-id'), 10);
                addToCart(id);
            });
        }
    }

    // ── Cart ───────────────────────────────────────────────────────────
    function addToCart(productId) {
        for (var i = 0; i < cartItems.length; i++) {
            if (cartItems[i].productId === productId) {
                cartItems[i].qty += 1;
                calculateCart();
                return;
            }
        }

        // Fetch product info to get name/price
        fetch('/api/products/' + productId, { headers: { 'Accept': 'application/json' } })
            .then(function (res) {
                if (handleAuthError(res)) return;
                if (!res.ok) throw new Error('Product not found');
                return res.json();
            })
            .then(function (product) {
                if (!product) return;
                cartItems.push({
                    productId: product.id,
                    productName: product.name,
                    unitPriceMinor: product.priceMinor,
                    qty: 1,
                    discountMinor: 0
                });
                calculateCart();
            })
            .catch(function () {
                // silently fail
            });
    }

    function removeFromCart(index) {
        cartItems.splice(index, 1);
        calculateCart();
    }

    function updateQty(index, qty) {
        if (qty <= 0) {
            removeFromCart(index);
            return;
        }
        cartItems[index].qty = qty;
        calculateCart();
    }

    function clearCart() {
        cartItems = [];
        currentSaleId = null;
        renderCart({ items: [], subtotalMinor: 0, discountMinor: 0, taxMinor: 0, totalMinor: 0 });
    }

    function calculateCart() {
        if (cartItems.length === 0) {
            clearCart();
            return;
        }

        var items = cartItems.map(function (item) {
            return {
                productId: item.productId,
                qty: item.qty,
                discountMinor: item.discountMinor || 0
            };
        });

        fetch('/api/sales/cart/calculate', {
            method: 'POST',
            headers: apiHeaders(),
            body: JSON.stringify({ items: items, discountMinor: 0 })
        })
        .then(function (res) {
            if (handleAuthError(res)) return;
            if (!res.ok) throw new Error('Cart calculation failed');
            return res.json();
        })
        .then(function (data) {
            if (!data) return;
            // Sync names/prices from server response
            for (var i = 0; i < data.items.length; i++) {
                if (cartItems[i]) {
                    cartItems[i].productName = data.items[i].productName;
                    cartItems[i].unitPriceMinor = data.items[i].unitPriceMinor;
                }
            }
            renderCart(data);
        })
        .catch(function () {
            // Render with local data on error
            renderCartLocal();
        });
    }

    function renderCart(data) {
        // Update totals
        subtotalEl.textContent = formatPrice(data.subtotalMinor);
        discountEl.textContent = '-' + formatPrice(data.discountMinor);
        taxEl.textContent = formatPrice(data.taxMinor);
        totalEl.textContent = formatPrice(data.totalMinor);

        payBtn.disabled = cartItems.length === 0;

        if (cartItems.length === 0) {
            cartItemsEl.innerHTML = '<div class="flex flex-col items-center justify-center h-full text-muted text-sm">'
                + '<svg class="w-12 h-12 mb-2 opacity-30" aria-hidden="true" fill="none" viewBox="0 0 24 24" stroke-width="1" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M2.25 3h1.386c.51 0 .955.343 1.087.835l.383 1.437M7.5 14.25a3 3 0 00-3 3h15.75m-12.75-3h11.218c1.121-2.3 2.1-4.684 2.924-7.138a60.114 60.114 0 00-16.536-1.84M7.5 14.25L5.106 5.272M6 20.25a.75.75 0 11-1.5 0 .75.75 0 011.5 0zm12.75 0a.75.75 0 11-1.5 0 .75.75 0 011.5 0z" /></svg>'
                + '<p>Tap a product to add it</p></div>';
            return;
        }

        var html = '';
        for (var i = 0; i < cartItems.length; i++) {
            var item = cartItems[i];
            var lineTotal = item.unitPriceMinor * item.qty;
            html += '<div class="flex items-center gap-2 py-2 border-b border-border/50 last:border-0" role="listitem">'
                + '<div class="flex-1 min-w-0">'
                + '<p class="text-sm font-medium text-foreground truncate">' + escapeHtml(item.productName) + '</p>'
                + '<p class="text-xs text-muted">' + formatPrice(item.unitPriceMinor) + ' each</p>'
                + '</div>'
                + '<div class="flex items-center gap-1">'
                + '<button type="button" data-action="dec" data-index="' + i + '" class="w-8 h-8 rounded-lg bg-surface-raised border border-border text-muted hover:text-foreground hover:bg-primary/20 flex items-center justify-center text-lg font-bold transition-colors focus:outline-none focus:ring-2 focus:ring-primary" aria-label="Decrease quantity of ' + escapeHtml(item.productName) + '">−</button>'
                + '<span class="w-8 text-center text-sm font-semibold text-foreground">' + item.qty + '</span>'
                + '<button type="button" data-action="inc" data-index="' + i + '" class="w-8 h-8 rounded-lg bg-surface-raised border border-border text-muted hover:text-foreground hover:bg-primary/20 flex items-center justify-center text-lg font-bold transition-colors focus:outline-none focus:ring-2 focus:ring-primary" aria-label="Increase quantity of ' + escapeHtml(item.productName) + '">+</button>'
                + '</div>'
                + '<div class="w-20 text-right">'
                + '<span class="text-sm font-semibold text-foreground">' + formatPrice(lineTotal) + '</span>'
                + '</div>'
                + '<button type="button" data-action="remove" data-index="' + i + '" class="w-8 h-8 rounded-lg text-muted hover:text-error hover:bg-error/10 flex items-center justify-center transition-colors focus:outline-none focus:ring-2 focus:ring-error" aria-label="Remove ' + escapeHtml(item.productName) + ' from cart">'
                + '<svg class="w-4 h-4" aria-hidden="true" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" /></svg>'
                + '</button>'
                + '</div>';
        }
        cartItemsEl.innerHTML = html;

        // Attach cart item action listeners
        var actionBtns = cartItemsEl.querySelectorAll('[data-action]');
        for (var j = 0; j < actionBtns.length; j++) {
            actionBtns[j].addEventListener('click', function () {
                var action = this.getAttribute('data-action');
                var idx = parseInt(this.getAttribute('data-index'), 10);
                if (action === 'inc') {
                    updateQty(idx, cartItems[idx].qty + 1);
                } else if (action === 'dec') {
                    updateQty(idx, cartItems[idx].qty - 1);
                } else if (action === 'remove') {
                    removeFromCart(idx);
                }
            });
        }
    }

    function renderCartLocal() {
        var subtotal = 0;
        for (var i = 0; i < cartItems.length; i++) {
            subtotal += cartItems[i].unitPriceMinor * cartItems[i].qty;
        }
        renderCart({ items: cartItems, subtotalMinor: subtotal, discountMinor: 0, taxMinor: 0, totalMinor: subtotal });
    }

    // ── Checkout ───────────────────────────────────────────────────────
    function openCheckout() {
        if (cartItems.length === 0) return;

        // Create the sale first
        var items = cartItems.map(function (item) {
            return {
                productId: item.productId,
                qty: item.qty,
                discountMinor: item.discountMinor || 0
            };
        });

        fetch('/api/sales', {
            method: 'POST',
            headers: apiHeaders(),
            body: JSON.stringify({ items: items, discountMinor: 0 })
        })
        .then(function (res) {
            if (handleAuthError(res)) return;
            if (!res.ok) return res.json().then(function (e) { throw new Error(e.message || 'Failed to create sale'); });
            return res.json();
        })
        .then(function (sale) {
            if (!sale) return;
            currentSaleId = sale.id;
            showPaymentScreen(sale);
        })
        .catch(function (err) {
            alert(err.message || 'Failed to create sale. Please try again.');
        });
    }

    function showPaymentScreen(sale) {
        var totalMinor = sale.totalMinor;
        checkoutPanel.innerHTML =
            '<div class="p-6">'
            + '<div class="flex items-center justify-between mb-6">'
            + '<h2 id="checkoutTitle" class="text-xl font-bold text-foreground">Payment</h2>'
            + '<button type="button" id="closeCheckout" class="w-10 h-10 rounded-xl bg-surface-raised border border-border text-muted hover:text-foreground flex items-center justify-center transition-colors focus:outline-none focus:ring-2 focus:ring-primary" aria-label="Close payment">'
            + '<svg class="w-5 h-5" aria-hidden="true" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" /></svg>'
            + '</button>'
            + '</div>'

            + '<div class="text-center mb-6">'
            + '<p class="text-sm text-muted mb-1">Total Due</p>'
            + '<p class="text-4xl font-extrabold text-secondary glow-text">' + formatPrice(totalMinor) + '</p>'
            + '</div>'

            // Payment method buttons
            + '<div class="grid grid-cols-2 gap-3 mb-6">'
            + '<button type="button" data-method="CASH" class="payment-method-btn min-h-[56px] rounded-xl border-2 border-border bg-surface-raised text-foreground font-semibold text-lg flex items-center justify-center gap-2 transition-all duration-200 hover:border-primary hover:bg-primary/10 focus:outline-none focus:ring-2 focus:ring-primary focus:ring-offset-2 focus:ring-offset-surface" aria-label="Pay with cash">'
            + '<svg class="w-6 h-6" aria-hidden="true" fill="none" viewBox="0 0 24 24" stroke-width="1.75" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M2.25 18.75a60.07 60.07 0 0115.797 2.101c.727.198 1.453-.342 1.453-1.096V18.75M3.75 4.5v.75A.75.75 0 013 6h-.75m0 0v-.375c0-.621.504-1.125 1.125-1.125H20.25M2.25 6v9m18-10.5v.75c0 .414.336.75.75.75h.75m-1.5-1.5h.375c.621 0 1.125.504 1.125 1.125v9.75c0 .621-.504 1.125-1.125 1.125h-.375m1.5-1.5H21a.75.75 0 00-.75.75v.75m0 0H3.75m0 0h-.375a1.125 1.125 0 01-1.125-1.125V15m1.5 1.5v-.75A.75.75 0 003 15h-.75M15 10.5a3 3 0 11-6 0 3 3 0 016 0zm3 0h.008v.008H18V10.5zm-12 0h.008v.008H6V10.5z" /></svg>'
            + 'Cash</button>'
            + '<button type="button" data-method="CARD" class="payment-method-btn min-h-[56px] rounded-xl border-2 border-border bg-surface-raised text-foreground font-semibold text-lg flex items-center justify-center gap-2 transition-all duration-200 hover:border-primary hover:bg-primary/10 focus:outline-none focus:ring-2 focus:ring-primary focus:ring-offset-2 focus:ring-offset-surface" aria-label="Pay with card">'
            + '<svg class="w-6 h-6" aria-hidden="true" fill="none" viewBox="0 0 24 24" stroke-width="1.75" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M2.25 8.25h19.5M2.25 9h19.5m-16.5 5.25h6m-6 2.25h3m-3.75 3h15a2.25 2.25 0 002.25-2.25V6.75A2.25 2.25 0 0019.5 4.5h-15a2.25 2.25 0 00-2.25 2.25v10.5A2.25 2.25 0 004.5 19.5z" /></svg>'
            + 'Card</button>'
            + '</div>'

            // Cash input section (hidden by default)
            + '<div id="cashSection" class="hidden mb-6">'
            + '<label for="amountTendered" class="block text-sm font-medium text-muted mb-2">Amount Tendered</label>'
            + '<div class="relative">'
            + '<span class="absolute left-4 top-1/2 -translate-y-1/2 text-muted text-lg font-semibold">$</span>'
            + '<input type="number" id="amountTendered" step="0.01" min="0" '
            + 'class="w-full pl-8 pr-4 py-3 bg-surface-raised border border-border rounded-xl text-foreground text-lg font-semibold focus:outline-none focus:ring-2 focus:ring-primary focus:border-primary placeholder-muted/50" '
            + 'placeholder="0.00" aria-label="Amount tendered" />'
            + '</div>'
            + '<div id="changeDisplay" class="mt-3 p-3 bg-surface-raised rounded-xl border border-border text-center hidden">'
            + '<p class="text-sm text-muted">Change Due</p>'
            + '<p id="changeDue" class="text-2xl font-bold text-success">$0.00</p>'
            + '</div>'
            + '</div>'

            // Confirm button
            + '<button type="button" id="confirmPayBtn" disabled '
            + 'class="w-full min-h-[56px] rounded-xl bg-gradient-to-r from-primary to-secondary text-white text-lg font-bold shadow-lg shadow-primary/30 hover:shadow-xl transition-all duration-200 disabled:opacity-40 disabled:cursor-not-allowed focus:outline-none focus:ring-2 focus:ring-secondary focus:ring-offset-2 focus:ring-offset-surface"'
            + ' aria-label="Confirm payment">'
            + 'Confirm Payment</button>'
            + '</div>';

        checkoutOverlay.classList.remove('hidden');
        document.body.style.overflow = 'hidden';

        var selectedMethod = null;

        // Close button
        document.getElementById('closeCheckout').addEventListener('click', function () {
            closeCheckout();
        });

        // Overlay click to close
        checkoutOverlay.addEventListener('click', function (e) {
            if (e.target === checkoutOverlay) {
                closeCheckout();
            }
        });

        // ESC to close
        var escHandler = function (e) {
            if (e.key === 'Escape') {
                closeCheckout();
                document.removeEventListener('keydown', escHandler);
            }
        };
        document.addEventListener('keydown', escHandler);

        // Payment method selection
        var methodBtns = checkoutPanel.querySelectorAll('.payment-method-btn');
        for (var i = 0; i < methodBtns.length; i++) {
            methodBtns[i].addEventListener('click', function () {
                selectedMethod = this.getAttribute('data-method');
                // Update button styles
                for (var k = 0; k < methodBtns.length; k++) {
                    methodBtns[k].classList.remove('border-primary', 'bg-primary/20');
                    methodBtns[k].classList.add('border-border');
                }
                this.classList.remove('border-border');
                this.classList.add('border-primary', 'bg-primary/20');

                var cashSection = document.getElementById('cashSection');
                var confirmBtn = document.getElementById('confirmPayBtn');

                if (selectedMethod === 'CASH') {
                    cashSection.classList.remove('hidden');
                    confirmBtn.disabled = true;
                    var amountInput = document.getElementById('amountTendered');
                    amountInput.value = '';
                    amountInput.focus();
                } else {
                    cashSection.classList.add('hidden');
                    confirmBtn.disabled = false;
                }
            });
        }

        // Cash amount input
        var amountInput = document.getElementById('amountTendered');
        amountInput.addEventListener('input', function () {
            var amountDollars = parseFloat(this.value) || 0;
            var amountMinor = Math.round(amountDollars * 100);
            var changeSection = document.getElementById('changeDisplay');
            var changeDue = document.getElementById('changeDue');
            var confirmBtn = document.getElementById('confirmPayBtn');

            if (amountMinor >= totalMinor) {
                var change = amountMinor - totalMinor;
                changeDue.textContent = formatPrice(change);
                changeSection.classList.remove('hidden');
                confirmBtn.disabled = false;
            } else {
                changeSection.classList.add('hidden');
                confirmBtn.disabled = true;
            }
        });

        // Confirm payment
        document.getElementById('confirmPayBtn').addEventListener('click', function () {
            if (!selectedMethod) return;
            var btn = this;
            btn.disabled = true;
            btn.textContent = 'Processing...';

            var amountMinor = totalMinor;
            if (selectedMethod === 'CASH') {
                var tendered = parseFloat(document.getElementById('amountTendered').value) || 0;
                amountMinor = Math.round(tendered * 100);
            }

            completeSale(currentSaleId, selectedMethod, amountMinor);
        });
    }

    function completeSale(saleId, method, amountMinor) {
        fetch('/api/sales/' + saleId + '/pay', {
            method: 'POST',
            headers: apiHeaders(),
            body: JSON.stringify({ method: method, amountMinor: amountMinor })
        })
        .then(function (res) {
            if (handleAuthError(res)) return;
            if (!res.ok) return res.json().then(function (e) { throw new Error(e.message || 'Payment failed'); });
            return res.json();
        })
        .then(function (sale) {
            if (!sale) return;
            showReceipt(sale);
        })
        .catch(function (err) {
            alert(err.message || 'Payment failed. Please try again.');
            var btn = document.getElementById('confirmPayBtn');
            if (btn) {
                btn.disabled = false;
                btn.textContent = 'Confirm Payment';
            }
        });
    }

    function showReceipt(sale) {
        var paymentInfo = sale.payment || {};
        var changeMinor = paymentInfo.changeMinor || 0;

        var itemsHtml = '';
        for (var i = 0; i < sale.items.length; i++) {
            var item = sale.items[i];
            itemsHtml += '<div class="flex justify-between text-sm py-1">'
                + '<span class="text-foreground">' + escapeHtml(item.nameSnapshot) + ' x' + item.qty + '</span>'
                + '<span class="text-foreground font-medium">' + formatPrice(item.lineTotalMinor) + '</span>'
                + '</div>';
        }

        checkoutPanel.innerHTML =
            '<div class="p-6">'
            + '<div class="text-center mb-6">'
            + '<div class="w-16 h-16 mx-auto mb-3 rounded-full bg-success/20 flex items-center justify-center">'
            + '<svg class="w-8 h-8 text-success" aria-hidden="true" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M4.5 12.75l6 6 9-13.5" /></svg>'
            + '</div>'
            + '<h2 id="checkoutTitle" class="text-xl font-bold text-foreground">Payment Complete</h2>'
            + '<p class="text-sm text-muted mt-1">Sale #' + sale.id + '</p>'
            + '</div>'

            // Receipt
            + '<div class="bg-surface-raised rounded-xl border border-border p-4 mb-6 font-mono text-sm">'
            + '<div class="text-center border-b border-border pb-3 mb-3">'
            + '<p class="font-bold text-foreground text-base">Tilly POS</p>'
            + '<p class="text-xs text-muted">' + new Date(sale.createdAt).toLocaleString() + '</p>'
            + '</div>'
            + '<div class="border-b border-border pb-3 mb-3">'
            + itemsHtml
            + '</div>'
            + '<div class="space-y-1">'
            + '<div class="flex justify-between text-muted"><span>Subtotal</span><span>' + formatPrice(sale.subtotalMinor) + '</span></div>'
            + '<div class="flex justify-between text-muted"><span>Discount</span><span>-' + formatPrice(sale.discountMinor) + '</span></div>'
            + '<div class="flex justify-between text-muted"><span>Tax</span><span>' + formatPrice(sale.taxMinor) + '</span></div>'
            + '<div class="flex justify-between font-bold text-foreground text-base pt-2 border-t border-border mt-2"><span>Total</span><span>' + formatPrice(sale.totalMinor) + '</span></div>'
            + '</div>'
            + '<div class="border-t border-border mt-3 pt-3 space-y-1">'
            + '<div class="flex justify-between text-muted"><span>Payment</span><span>' + (paymentInfo.method || 'N/A') + '</span></div>'
            + '<div class="flex justify-between text-muted"><span>Tendered</span><span>' + formatPrice(paymentInfo.amountMinor || 0) + '</span></div>'
            + (changeMinor > 0 ? '<div class="flex justify-between font-semibold text-success"><span>Change</span><span>' + formatPrice(changeMinor) + '</span></div>' : '')
            + '</div>'
            + '</div>'

            // Actions
            + '<div class="grid grid-cols-2 gap-3">'
            + '<button type="button" id="printReceiptBtn" class="min-h-[48px] rounded-xl bg-surface-raised border border-border text-foreground font-semibold hover:bg-primary/10 transition-colors focus:outline-none focus:ring-2 focus:ring-primary" aria-label="Print receipt">'
            + '<span class="flex items-center justify-center gap-2">'
            + '<svg class="w-5 h-5" aria-hidden="true" fill="none" viewBox="0 0 24 24" stroke-width="1.75" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M6.72 13.829c-.24.03-.48.062-.72.096m.72-.096a42.415 42.415 0 0110.56 0m-10.56 0L6.34 18m10.94-4.171c.24.03.48.062.72.096m-.72-.096L17.66 18m0 0l.229 2.523a1.125 1.125 0 01-1.12 1.227H7.231c-.662 0-1.18-.568-1.12-1.227L6.34 18m11.318 0h1.091A2.25 2.25 0 0021 15.75V9.456c0-1.081-.768-2.015-1.837-2.175a48.055 48.055 0 00-1.913-.247M6.34 18H5.25A2.25 2.25 0 013 15.75V9.456c0-1.081.768-2.015 1.837-2.175a48.041 48.041 0 011.913-.247m10.5 0a48.536 48.536 0 00-10.5 0m10.5 0V3.375c0-.621-.504-1.125-1.125-1.125h-8.25c-.621 0-1.125.504-1.125 1.125v3.659M18 10.5h.008v.008H18V10.5zm-3 0h.008v.008H15V10.5z" /></svg>'
            + 'Print</span></button>'
            + '<button type="button" id="newSaleBtn" class="min-h-[48px] rounded-xl bg-gradient-to-r from-primary to-secondary text-white font-semibold shadow-lg shadow-primary/30 hover:shadow-xl transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-secondary focus:ring-offset-2 focus:ring-offset-surface" aria-label="Start new sale">'
            + 'New Sale</button>'
            + '</div>'
            + '</div>';

        document.getElementById('printReceiptBtn').addEventListener('click', function () {
            window.print();
        });

        document.getElementById('newSaleBtn').addEventListener('click', function () {
            closeCheckout();
            clearCart();
            loadProducts(currentCategoryId);
        });
    }

    function closeCheckout() {
        checkoutOverlay.classList.add('hidden');
        document.body.style.overflow = '';
    }

    // ── Utilities ──────────────────────────────────────────────────────
    function escapeHtml(str) {
        if (!str) return '';
        var div = document.createElement('div');
        div.appendChild(document.createTextNode(str));
        return div.innerHTML;
    }

    // ── Event Listeners ────────────────────────────────────────────────
    payBtn.addEventListener('click', openCheckout);
    clearCartBtn.addEventListener('click', clearCart);

    // ── Init ───────────────────────────────────────────────────────────
    loadCategories();
})();
