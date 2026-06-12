function setLanguage(lang) {
    localStorage.setItem('preferredLanguage', lang);
    applyTranslations();
    document.documentElement.lang = lang;
}

function getLanguage() {
    return localStorage.getItem('preferredLanguage') || 'en';
}

function applyTranslations() {
    const lang = getLanguage();
    const elements = document.querySelectorAll('[data-i18n]');
    
    elements.forEach(el => {
        const key = el.getAttribute('data-i18n');
        if (translations[lang] && translations[lang][key]) {
            if (el.tagName === 'INPUT' && (el.type === 'text' || el.type === 'email' || el.type === 'password')) {
                 if(el.placeholder !== undefined) el.placeholder = translations[lang][key];
            } else {
                el.innerHTML = translations[lang][key];
            }
        }
    });
}

function injectLanguageSelector() {
    const navActions = document.querySelectorAll('.nav-actions');
    
    navActions.forEach(nav => {
        if (nav.querySelector('.language-selector')) return;

        const selector = document.createElement('div');
        selector.className = 'language-selector';
        selector.innerHTML = `
            <select onchange="setLanguage(this.value)" class="lang-select">
                <option value="en" ${getLanguage() === 'en' ? 'selected' : ''}>English</option>
                <option value="ta" ${getLanguage() === 'ta' ? 'selected' : ''}>தமிழ்</option>
            </select>
        `;
        nav.prepend(selector);
    });
}

function injectBackButton() {
    const path = window.location.pathname;
    // Don't show on home page
    if (path.endsWith('index.html') || path.endsWith('/')) {
        const isRoot = path.endsWith('makkalkural/') || path.endsWith('makkalkural/index.html') || path === '/' || path.endsWith('index.html');
        if (isRoot) return;
    }

    const navContainer = document.querySelector('.nav-container');
    if (!navContainer) {
        if (!document.querySelector('.global-back-btn')) {
            const fallbackBtn = document.createElement('button');
            fallbackBtn.className = 'global-back-btn';
            fallbackBtn.innerHTML = '<i class="fas fa-arrow-left"></i>';
            fallbackBtn.onclick = goBack;
            document.body.appendChild(fallbackBtn);
        }
        return;
    }

    if (navContainer.querySelector('.nav-back-btn')) return;

    const backBtn = document.createElement('button');
    backBtn.className = 'nav-back-btn';
    backBtn.innerHTML = '<i class="fas fa-arrow-left"></i>';
    backBtn.onclick = goBack;
    navContainer.prepend(backBtn);
}

function goBack() {
    if (window.history.length > 1 && document.referrer.includes(window.location.host)) {
        window.history.back();
    } else {
        window.location.href = (typeof MK_CONFIG !== 'undefined' ? MK_CONFIG.BASE_URL : '/') + '/index.html';
    }
}

/**
 * Ensures the People Logo is applied consistently across all pages
 */
function applyGlobalLogo() {
    const logos = document.querySelectorAll('.nav-logo, .login-logo');
    logos.forEach(logo => {
        logo.innerHTML = '<i class="fas fa-users"></i>';
        // Add required styles if missing
        if (!logo.classList.contains('people-logo-styled')) {
            logo.style.background = 'var(--primary, #0077B6)';
            logo.style.color = 'white';
            logo.style.borderRadius = '50%';
            logo.style.display = 'flex';
            logo.style.alignItems = 'center';
            logo.style.justifyContent = 'center';
            logo.classList.add('people-logo-styled');
        }
    });
}

// Global CSS for elements
const i18nStyle = document.createElement('style');
i18nStyle.textContent = `
    .language-selector {
        margin-right: 15px;
        display: flex;
        align-items: center;
    }
    .lang-select {
        padding: 5px 10px;
        border-radius: 8px;
        border: 1px solid #e2e8f0;
        background: white;
        font-size: 0.85rem;
        font-weight: 600;
        cursor: pointer;
        outline: none;
        transition: all 0.3s ease;
    }
    .lang-select:hover { border-color: var(--primary, #0077B6); }

    .nav-back-btn {
        background: none;
        border: none;
        color: var(--primary, #0077B6);
        font-size: 1.2rem;
        margin-right: 15px;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        padding: 8px;
        border-radius: 50%;
        transition: all 0.2s ease;
    }
    .nav-back-btn:hover {
        background: rgba(0, 119, 182, 0.1);
        transform: translateX(-3px);
    }

    .global-back-btn {
        position: fixed;
        top: 20px;
        left: 20px;
        width: 40px;
        height: 40px;
        border-radius: 50%;
        background: white;
        color: var(--primary, #0077B6);
        display: flex;
        align-items: center;
        justify-content: center;
        box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        z-index: 10001;
        cursor: pointer;
        border: 1px solid #e2e8f0;
    }
`;
document.head.appendChild(i18nStyle);

document.addEventListener('DOMContentLoaded', () => {
    applyTranslations();
    injectLanguageSelector();
    injectBackButton();
    applyGlobalLogo(); // Ensure logo is same everywhere
});