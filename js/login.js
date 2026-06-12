document.addEventListener("DOMContentLoaded", () => {
    const loginForm = document.getElementById("loginForm");
    if (!loginForm) return;

    loginForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const errorBox = document.getElementById("errorMessage");
        const submitBtn = loginForm.querySelector('button[type="submit"]');

        if (errorBox) {
            errorBox.style.display = "none";
        }

        // UI Loading State
        const originalBtnText = submitBtn.innerHTML;
        submitBtn.disabled = true;
        submitBtn.innerHTML = '<i class="fas fa-circle-notch fa-spin"></i> Authenticating...';

        try {
            const response = await fetch(`${MK_CONFIG.BASE_URL}/login`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ email, password })
            });

            const result = await response.json();

            if (response.ok) {
                localStorage.setItem("token", result.token);
                localStorage.setItem("role", result.role);
                localStorage.setItem("email", result.email);
                localStorage.setItem("name", result.name);

                // Role based redirect
                switch(result.role) {
                    case 'ADMIN': window.location.href = "admin/dashboard.html"; break;
                    case 'STAFF': window.location.href = "staff/dashboard.html"; break;
                    default: window.location.href = "citizen/dashboard.html"; break;
                }
            } else {
                if (errorBox) {
                    errorBox.innerText = result.message || "Invalid credentials. Please try again.";
                    errorBox.style.display = "block";
                } else {
                    alert(result.message || "Invalid credentials");
                }
                resetBtn();
            }
        } catch (err) {
            console.error(err);
            if (errorBox) {
                errorBox.innerText = "Connection error. Please ensure the server is running.";
                errorBox.style.display = "block";
            } else {
                alert("Connection error");
            }
            resetBtn();
        }

        function resetBtn() {
            submitBtn.disabled = false;
            submitBtn.innerHTML = originalBtnText;
        }
    });
});