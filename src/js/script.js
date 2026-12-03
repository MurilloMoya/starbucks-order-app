// Aberto na própria máquina (Live Server ou localhost), o front usa a API local.
// Publicado na Netlify, usa a API hospedada no Render.
const LOCAL_HOSTNAMES = ['localhost', '127.0.0.1'];
const API_URL = LOCAL_HOSTNAMES.includes(window.location.hostname)
    ? 'http://localhost:8080'
    : 'https://coffee-clone-api.onrender.com';

const mobileBtn = document.querySelector('.btn-mobile');
const navLinks = document.getElementById('nav-links');
const icon = document.querySelector('.btn-mobile i')

mobileBtn.addEventListener('click', () => {
    navLinks.classList.toggle('show');
    icon.classList.toggle('fa-times');
    icon.classList.toggle('fa-bars');
});

const backToTopBtn = document.getElementById('back-to-top');

window.addEventListener('scroll', () => {
    const header = document.getElementById('header');
    if (window.scrollY > 0) {
        header.style.boxShadow = '0 4px 10px rgba(0, 0, 0, 0.1)';
    } else {
        header.style.boxShadow = 'none';
    }

    backToTopBtn.classList.toggle('show', window.scrollY > 400);
})

const navAnchors = document.querySelectorAll('#nav-links a');
const headerOffset = 96;

function smoothScrollTo(target, duration = 800) {
    const startY = window.scrollY;
    const endY = target.getBoundingClientRect().top + startY - headerOffset;
    const distance = endY - startY;
    let startTime = null;

    function animateScroll(currentTime) {
        if (startTime === null) startTime = currentTime;
        const progress = Math.min((currentTime - startTime) / duration, 1);
        const ease = 1 - Math.pow(1 - progress, 3);

        window.scrollTo(0, startY + distance * ease);

        if (progress < 1) requestAnimationFrame(animateScroll);
    }

    requestAnimationFrame(animateScroll);
}

navAnchors.forEach((anchor) => {
    anchor.addEventListener('click', (e) => {
        const target = document.querySelector(anchor.getAttribute('href'));
        if (!target) return;

        e.preventDefault();

        navLinks.classList.remove('show');
        icon.classList.remove('fa-times');
        icon.classList.add('fa-bars');

        smoothScrollTo(target);
    });
});

backToTopBtn.addEventListener('click', () => {
    smoothScrollTo(document.getElementById('home'));
});

const sections = document.querySelectorAll('#home, #trending, #about, #products, #order');

const activeLinkObserver = new IntersectionObserver(
    (entries) => {
        entries.forEach((entry) => {
            if (!entry.isIntersecting) return;

            navAnchors.forEach((link) => link.classList.remove('active'));

            const activeLink = document.querySelector(`#nav-links a[href="#${entry.target.id}"]`);
            activeLink.classList.add('active');
        });
    },
    { threshold: 0.5 }
);

sections.forEach((section) => activeLinkObserver.observe(section));

const revealTargets = document.querySelectorAll(
    '.trending-card, .product-card, .about-info, .about-image, .home-actions, .order-form'
);
revealTargets.forEach((el) => el.classList.add('reveal'));

const revealTextTargets = document.querySelectorAll(
    '.title, .home-title, .home-descripition'
);
revealTextTargets.forEach((el) => el.classList.add('reveal-text'));

const revealObserver = new IntersectionObserver(
    (entries) => {
        entries.forEach((entry) => {
            entry.target.classList.toggle('is-visible', entry.isIntersecting);
        });
    },
    { threshold: 0.15 }
);

revealTargets.forEach((el) => revealObserver.observe(el));
revealTextTargets.forEach((el) => revealObserver.observe(el));

const API_OFFLINE_MESSAGE = 'Não foi possível falar com o servidor. Verifique se a API está rodando e tente de novo.';
const PRODUCTS_NOT_LOADED_MESSAGE = 'Não foi possível carregar os produtos. Verifique se a API está rodando e recarregue a página.';

const orderError = document.getElementById('order-error');
const orderErrorText = document.getElementById('order-error-text');

function showOrderError(message) {
    orderErrorText.textContent = message;
    orderError.classList.remove('hide');
}

function hideOrderError() {
    orderError.classList.add('hide');
}

// Transforma o "detail" de erro da API em texto para o usuário.
// Ele pode ser uma frase ({"detail": "Produto não encontrado"})
// ou uma lista de campos inválidos ({"detail": [{"field": ..., "message": ...}]}).
function getErrorMessage(data) {
    if (data && typeof data.detail === 'string') {
        return data.detail;
    }
    if (data && Array.isArray(data.detail)) {
        return data.detail.map((error) => error.message).join(' ');
    }
    return 'Algo deu errado. Tente de novo.';
}

// Chama a API e devolve o JSON da resposta. Se a API estiver fora do ar ou responder
// com erro, a Promise é rejeitada com uma mensagem pronta para mostrar na tela.
function requestApi(path, options) {
    return fetch(`${API_URL}${path}`, options)
        .catch(() => {
            throw new Error(API_OFFLINE_MESSAGE);
        })
        .then((response) =>
            response.json()
                .catch(() => null)
                .then((data) => {
                    if (!response.ok) {
                        throw new Error(getErrorMessage(data));
                    }

                    return data;
                })
        );
}

const orderProductSelect = document.getElementById('order-product');
const orderLoading = document.getElementById('order-loading');
const orderSubmit = document.getElementById('order-submit');
let products = [];

// O botão começa desabilitado no HTML e só é liberado quando o cardápio chega.
// No plano gratuito do Render a API "dorme" e a primeira chamada pode demorar,
// por isso o aviso de carregamento fica visível até a resposta (ou o erro).

requestApi('/products')
    .then((data) => {
        products = data;
        orderProductSelect.innerHTML = '';

        products.forEach((product) => {
            const option = document.createElement('option');
            option.value = product.id;
            option.textContent = product.name;
            orderProductSelect.appendChild(option);
        });

        orderSubmit.disabled = false;
    })
    .catch((error) => {
        showOrderError(PRODUCTS_NOT_LOADED_MESSAGE);
        console.error(error);
    })
    .finally(() => {
        orderLoading.classList.add('hide');
    });

function getSizePrice(product, size) {
    if (size === 'Pequeno') return product.price_small;
    if (size === 'Médio') return product.price_medium;
    if (size === 'Grande') return product.price_large;
}

const orderForm = document.getElementById('order-form');
const orderList = document.getElementById('order-list');
const orderEmpty = document.getElementById('order-empty');

function updateOrderEmptyState() {
    orderEmpty.classList.toggle('hide', orderList.children.length > 0);
}

orderForm.addEventListener('submit', (e) => {
    e.preventDefault();

    const name = document.getElementById('order-name').value;
    const productId = Number(document.getElementById('order-product').value);
    const size = document.getElementById('order-size').value;
    const quantity = Number(document.getElementById('order-quantity').value);

    let selectedProduct = null;
    for (let i = 0; i < products.length; i++) {
        if (products[i].id === productId) {
            selectedProduct = products[i];
        }
    }

    // Sem produtos carregados (API fora do ar) não há como calcular o preço nem enviar o pedido.
    if (!selectedProduct) {
        showOrderError(PRODUCTS_NOT_LOADED_MESSAGE);
        return;
    }

    const unitPrice = getSizePrice(selectedProduct, size);
    const total = unitPrice * quantity;
    let totalText = total.toFixed(2);
    totalText = totalText.replace('.', ',');

    requestApi('/orders', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            customer_name: name,
            product_id: selectedProduct.id,
            size: size,
            quantity: quantity,
        }),
    })
        .then((order) => {
            // Monta o item com createElement/textContent (e não innerHTML) para que o nome
            // digitado seja sempre exibido como texto, nunca interpretado como HTML (evita XSS).
            const item = document.createElement('li');
            item.className = 'order-item';

            const description = document.createElement('span');
            const orderNumber = document.createElement('strong');
            orderNumber.textContent = `#${order.id}`;
            description.appendChild(orderNumber);
            description.append(` ${name} - ${quantity}x ${selectedProduct.name} (${size}) - R$ ${totalText}`);

            const removeButton = document.createElement('button');
            removeButton.type = 'button';
            removeButton.className = 'order-remove';
            removeButton.setAttribute('aria-label', 'Remover item');

            const trashIcon = document.createElement('i');
            trashIcon.className = 'fa-solid fa-trash';
            removeButton.appendChild(trashIcon);

            item.append(description, removeButton);

            removeButton.addEventListener('click', () => {
                // Evita um segundo clique enquanto a exclusão ainda está em andamento.
                removeButton.disabled = true;

                requestApi(`/orders/${order.id}`, { method: 'DELETE' })
                    .then(() => {
                        item.remove();
                        updateOrderEmptyState();
                        hideOrderError();
                    })
                    .catch((error) => {
                        removeButton.disabled = false;
                        showOrderError(error.message);
                        console.error(error);
                    });
            });

            orderList.appendChild(item);
            orderForm.reset();
            updateOrderEmptyState();
            hideOrderError();
        })
        .catch((error) => {
            // O formulário não é limpo, para o usuário corrigir e tentar de novo.
            showOrderError(error.message);
            console.error(error);
        });
});

updateOrderEmptyState();