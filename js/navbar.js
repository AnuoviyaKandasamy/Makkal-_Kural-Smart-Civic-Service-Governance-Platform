/**
 * Makkal Kural - Dynamic Navbar Controller
 */

function injectNavbar() {
    const role = localStorage.getItem("role");
    const name = localStorage.getItem("name") || "User";
    const initials = name.split(' ').map(n => n[0]).join('').toUpperCase();
    
    const navbar = document.querySelector('.navbar');
    if (!navbar) return;

    let navLinks = '';
    let dashboardPath = 'index.html';

    if (role === 'ADMIN') {
        dashboardPath = 'admin/dashboard.html';
        navLinks = `
            <a href="${MK_CONFIG.BASE_URL}/admin/dashboard.html" class="nav-link" data-i18n="dashboard">Dashboard</a>
            <a href="${MK_CONFIG.BASE_URL}/admin/complaints.html" class="nav-link" data-i18n="complaints">Complaints</a>
            <a href="${MK_CONFIG.BASE_URL}/admin/staff.html" class="nav-link" data-i18n="staff_mgmt">Staff Management</a>
            <a href="${MK_CONFIG.BASE_URL}/admin/reports.html" class="nav-link" data-i18n="reports">Reports</a>
        `;
    } else if (role === 'STAFF') {
        dashboardPath = 'staff/dashboard.html';
        navLinks = `
            <a href="${MK_CONFIG.BASE_URL}/staff/dashboard.html" class="nav-link" data-i18n="my_tasks">My Tasks</a>
            <a href="${MK_CONFIG.BASE_URL}/staff/performance.html" class="nav-link" data-i18n="performance">Performance</a>
        `;
    } else if (role === 'CITIZEN') {
        dashboardPath = 'citizen/dashboard.html';
        navLinks = `
            <a href="${MK_CONFIG.BASE_URL}/citizen/dashboard.html" class="nav-link" data-i18n="dashboard">Dashboard</a>
            <a href="${MK_CONFIG.BASE_URL}/citizen/raise-complaint.html" class="nav-link" data-i18n="file_complaint">File Complaint</a>
            <a href="${MK_CONFIG.BASE_URL}/citizen/my-complaints.html" class="nav-link" data-i18n="my_complaints">My Complaints</a>
        `;
    } else {
        // Public Navbar
        navbar.innerHTML = `
            <div class="nav-brand" onclick="location.href='${MK_CONFIG.BASE_URL}/index.html'">
                <div class="nav-logo">MK</div>
                <h2 class="nav-title" data-i18n="nav_title">Makkal Kural</h2>
            </div>
            <div class="nav-links">
                <a href="${MK_CONFIG.BASE_URL}/index.html" class="nav-link" data-i18n="nav_home">Home</a>
                <a href="#features" class="nav-link" data-i18n="nav_features">Features</a>
                <a href="${MK_CONFIG.BASE_URL}/track.html" class="nav-link" data-i18n="nav_track">Track</a>
            </div>
            <div class="nav-actions">
                <button class="btn btn-outline" onclick="location.href='${MK_CONFIG.BASE_URL}/login.html'" data-i18n="nav_signin">Sign In</button>
                <button class="btn btn-primary" onclick="location.href='${MK_CONFIG.BASE_URL}/register.html'" data-i18n="nav_register">Register</button>
            </div>
        `;
        return;
    }

    navbar.innerHTML = `
        <div class="nav-brand" onclick="location.href='${MK_CONFIG.BASE_URL}/${dashboardPath}'">
            <div class="nav-logo">MK</div>
            <h2 class="nav-title" data-i18n="nav_title">Makkal Kural</h2>
        </div>
        
        <div class="nav-links">
            ${navLinks}
        </div>

        <div class="nav-actions">
            <div class="nav-icon-btn"><i class="fa-regular fa-bell"></i></div>
            <div class="user-profile-nav" id="userDropdownTrigger">
                <div class="nav-avatar">${initials}</div>
                <span style="font-weight:600; font-size: 0.9rem;">${name}</span>
                <i class="fa-solid fa-chevron-down" style="font-size: 0.7rem; color: var(--text-muted);"></i>
                
                <div class="user-dropdown" id="navDropdown">
                    <div class="dropdown-header">
                        <strong>${name}</strong>
                        <span>${role}</span>
                    </div>
                    <a href="${MK_CONFIG.BASE_URL}/profile.html"><i class="fa-regular fa-user"></i> <span data-i18n="my_profile">My Profile</span></a>
                    <a href="${MK_CONFIG.BASE_URL}/settings.html"><i class="fa-solid fa-gear"></i> <span data-i18n="settings">Settings</span></a>
                    <div class="dropdown-divider"></div>
                    <a href="#" id="logoutBtn" style="color: var(--danger);"><i class="fa-solid fa-sign-out-alt"></i> <span data-i18n="logout">Logout</span></a>
                </div>
            </div>
        </div>
    `;

    // Dropdown Logic
    const trigger = document.getElementById('userDropdownTrigger');
    const dropdown = document.getElementById('navDropdown');
    const logoutBtn = document.getElementById('logoutBtn');

    if (trigger) {
        trigger.addEventListener('click', (e) => {
            e.stopPropagation();
            dropdown.classList.toggle('active');
        });
    }

    if (logoutBtn) {
        logoutBtn.addEventListener('click', (e) => {
            e.preventDefault();
            localStorage.clear();
            window.location.href = MK_CONFIG.BASE_URL + "/login.html";
        });
    }

    document.addEventListener('click', () => {
        if (dropdown) dropdown.classList.remove('active');
    });
}

// Global CSS for dropdown (since we are creating it dynamically)
const style = document.createElement('style');
style.textContent = `
    .user-profile-nav { position: relative; }
    .user-dropdown {
        position: absolute;
        top: calc(100% + 10px);
        right: 0;
        width: 220px;
        background: white;
        border-radius: var(--radius-md);
        box-shadow: var(--shadow-lg);
        border: 1px solid var(--border);
        padding: 8px;
        display: none;
        flex-direction: column;
        z-index: 1001;
        animation: slideUp 0.3s ease;
    }
    .user-dropdown.active { display: flex; }
    .dropdown-header { padding: 12px; border-bottom: 1px solid var(--border); margin-bottom: 8px; }
    .dropdown-header strong { display: block; color: var(--text-primary); }
    .dropdown-header span { font-size: 0.75rem; color: var(--text-muted); text-transform: uppercase; }
    .user-dropdown a {
        padding: 10px 12px;
        border-radius: var(--radius-sm);
        color: var(--text-secondary);
        font-size: 0.9rem;
        display: flex;
        align-items: center;
        gap: 10px;
        transition: var(--transition);
    }
    .user-dropdown a:hover { background: var(--bg-soft); color: var(--primary); }
    .dropdown-divider { height: 1px; background: var(--border); margin: 8px 0; }
    .nav-icon-btn {
        width: 40px;
        height: 40px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: 50%;
        color: var(--text-secondary);
        cursor: pointer;
        transition: var(--transition);
    }
    .nav-icon-btn:hover { background: var(--bg-soft); color: var(--primary); }
`;
document.head.appendChild(style);

document.addEventListener('DOMContentLoaded', injectNavbar);