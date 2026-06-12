/**
 * Centralized API Config
 */
const MK_CONFIG = {
    // Dynamic Base URL detection
    BASE_URL: (() => {
        const path = window.location.pathname.split('/');
        // If we're at localhost:8080/makkalkural/, path[1] is 'makkalkural'
        // If we're at localhost:8080/, path[1] might be something else
        const rootPath = path[1] && !path[1].includes('.') ? path[1] : '';
        return window.location.origin + (rootPath ? '/' + rootPath : '');
    })(),

    getHeaders: () => {
        const token = localStorage.getItem("token");
        return {
            "Content-Type": "application/json",
            "Accept": "application/json",
            ...(token ? { "Authorization": "Bearer " + token } : {})
        };
    },
    
    // Auth Guard Utility
    checkAuth: () => {
        const token = localStorage.getItem("token");
        const path = window.location.pathname;
        
        // Don't redirect if we're on public pages
        const isPublicPage = path.endsWith('index.html') || 
                             path.endsWith('/') || 
                             path.includes('login.html') || 
                             path.includes('register.html') ||
                             path.includes('track.html');

        if (!token && !isPublicPage) {
            window.location.href = MK_CONFIG.BASE_URL + '/login.html';
        }
    }
};

// Logout Utility
function logout() {
    localStorage.clear();
    window.location.href = MK_CONFIG.BASE_URL + '/login.html';
}

// Auto-run auth check
if (typeof window !== 'undefined') {
    MK_CONFIG.checkAuth();
}