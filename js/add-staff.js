/**
 * Makkal Kural - Staff Onboarding Controller
 */

document.getElementById("staffForm").addEventListener("submit", async function(e) {
    e.preventDefault();

    const submitBtn = this.querySelector('button[type="submit"]');
    const originalBtnContent = submitBtn.innerHTML;

    // 1. Data Extraction
    const data = {
        name: document.getElementById("name").value.trim(),
        email: document.getElementById("email").value.trim(),
        password: document.getElementById("password").value,
        department: document.getElementById("department").value,
        wardNumber: document.getElementById("ward").value.trim()
    };

    // 2. UI Feedback - Loading
    submitBtn.disabled = true;
    submitBtn.innerHTML = '<i class="fas fa-circle-notch fa-spin"></i> Processing Onboarding...';

    try {
        const response = await fetch(`${MK_CONFIG.BASE_URL}/admin/add-staff`, {
            method: "POST",
            headers: MK_CONFIG.getHeaders(),
            body: JSON.stringify(data)
        });

        const result = await response.json();

        if (response.ok) {
            // SUCCESS STATE
            alert("✅ Staff personnel onboarded successfully to the Makkal Kural network.");
            this.reset();
        } else {
            alert("❌ " + (result.message || "Failed to onboard staff. Please verify department/ward validity."));
        }

    } catch (err) {
        console.error(err);
        alert("⚠️ Network or Server Anomaly detected. Please ensure server availability.");
    } finally {
        submitBtn.disabled = false;
        submitBtn.innerHTML = originalBtnContent;
    }
});