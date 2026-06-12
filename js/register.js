/**
 * Makkal Kural - Enterprise Registration Controller
 */

document.addEventListener("DOMContentLoaded", () => {
    const registerForm = document.getElementById("registerForm");
    if (!registerForm) return;

    registerForm.addEventListener("submit", async (e) => {
        e.preventDefault();

        // 1. Reset UI State
        const submitBtn = registerForm.querySelector('button[type="submit"]');
        const originalBtnText = submitBtn.innerHTML;
        submitBtn.disabled = true;
        submitBtn.innerHTML = '<i class="fas fa-circle-notch fa-spin"></i> Processing Enrollment...';

        // 2. Data Extraction
        const data = {
            name: document.getElementById("name").value.trim(),
            email: document.getElementById("email").value.trim(),
            phone: document.getElementById("phone").value.trim(),
            password: document.getElementById("password").value,
            address: document.getElementById("address").value.trim(),
            securityQ1: document.getElementById("q1").value,
            securityA1: document.getElementById("a1").value.trim(),
            securityQ2: document.getElementById("q2").value,
            securityA2: document.getElementById("a2").value.trim(),
            securityQ3: document.getElementById("q3").value,
            securityA3: document.getElementById("a3").value.trim()
        };

        const confirmPassword = document.getElementById("confirmPassword").value;

        // 3. Validation
        if (data.password.length < 8) {
            showError("Security policy requires at least 8 characters.");
            resetBtn();
            return;
        }

        if (data.password !== confirmPassword) {
            showError("Passwords do not match. Please verify.");
            resetBtn();
            return;
        }

        try {
            const response = await fetch(`${MK_CONFIG.BASE_URL}/register`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(data)
            });

            const result = await response.json();

            if (response.status === 201) {
                // Success State
                registerForm.innerHTML = `
                    <div class="text-center animate-fade" style="padding: 40px 0;">
                        <div style="width: 80px; height: 80px; background: var(--success); color: white; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 2.5rem; margin: 0 auto 24px; box-shadow: var(--shadow-lg);">
                            <i class="fas fa-check"></i>
                        </div>
                        <h2 style="margin-bottom: 12px;">Enrollment Successful!</h2>
                        <p class="text-muted" style="margin-bottom: 32px;">Welcome to Makkal Kural. Your digital citizen account is now active. Please sign in to continue.</p>
                        <button class="btn btn-primary" style="width: 100%;" onclick="location.href='login.html'">Proceed to Sign In</button>
                    </div>
                `;
            } else {
                showError(result.message || "Enrollment failed. Please try again.");
                resetBtn();
            }
        } catch (err) {
            console.error(err);
            showError("Network anomaly detected. Please ensure server availability.");
            resetBtn();
        }

        function resetBtn() {
            submitBtn.disabled = false;
            submitBtn.innerHTML = originalBtnText;
        }
    });
});

function showError(msg) {
    let errorBox = document.getElementById("errorMessage");
    if(!errorBox) {
        errorBox = document.createElement('div');
        errorBox.id = "errorMessage";
        errorBox.className = "form-error animate-fade";
        document.getElementById("registerForm").prepend(errorBox);
    }
    errorBox.innerText = msg;
    errorBox.style.display = "block";
    errorBox.scrollIntoView({ behavior: 'smooth', block: 'center' });
}