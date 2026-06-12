/**
 * Makkal Kural - Public Site Controller
 */

document.addEventListener("DOMContentLoaded", () => {
    // 1. Check if user is already logged in
    const token = localStorage.getItem("token");
    const role = localStorage.getItem("role");

    if (token && role) {
        // Redirect if they land on home while logged in
        const dashboardBtn = document.querySelector('.btn-primary');
        if (dashboardBtn) {
            dashboardBtn.innerText = "Go to Dashboard";
            dashboardBtn.onclick = () => {
                switch(role) {
                    case 'ADMIN': window.location.href = "admin/dashboard.html"; break;
                    case 'STAFF': window.location.href = "staff/dashboard.html"; break;
                    default: window.location.href = "citizen/dashboard.html"; break;
                }
            };
        }
    }

    // 2. Animated Counter Logic
    const counters = document.querySelectorAll('.counter');
    const speed = 200;

    counters.forEach(counter => {
        const updateCount = () => {
            const target = +counter.getAttribute('data-target') || parseInt(counter.innerText.replace(/[^0-9]/g, ''));
            const count = +counter.innerText.replace(/[^0-9]/g, '');
            
            // Logic to handle suffix (k, %)
            const suffix = counter.innerText.includes('k') ? 'k' : (counter.innerText.includes('%') ? '%' : '');
            
            const inc = target / speed;

            if (count < target) {
                counter.innerText = Math.ceil(count + inc) + suffix;
                setTimeout(updateCount, 1);
            } else {
                counter.innerText = target + suffix;
            }
        };

        // Trigger on scroll? 
        updateCount();
    });
});
