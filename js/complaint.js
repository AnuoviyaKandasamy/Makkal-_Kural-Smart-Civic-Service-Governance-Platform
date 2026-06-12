/**
 * Makkal Kural - Grievance Submission Controller
 */

let currentLat = null;
let currentLon = null;

document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("complaintForm");
    if (form) {
        form.addEventListener("submit", (e) => {
            e.preventDefault();
            submitComplaint();
        });
    }

    const imageInput = document.getElementById("image");
    if (imageInput) {
        imageInput.addEventListener("change", previewImage);
    }
    
    // Create Alert Container
    const container = document.createElement('div');
    container.id = 'alert-container';
    container.style.cssText = 'position: fixed; top: 20px; left: 50%; transform: translateX(-50%); z-index: 9999; width: 90%; max-width: 500px; pointer-events: none;';
    document.body.appendChild(container);
});

async function submitComplaint() {
    const submitBtn = document.querySelector('#complaintForm button[type="submit"]');
    const form = document.getElementById("complaintForm");

    if (!submitBtn) return;

    // Data Extraction
    const title = document.getElementById("title") ? document.getElementById("title").value.trim() : "";
    const category = document.getElementById("category").value;
    const priority = document.getElementById("priority").value;
    const description = document.getElementById("description").value.trim();
    const location = document.getElementById("location").value.trim();
    const imageFile = document.getElementById("image").files[0];

    // UI Feedback - Loading
    const originalBtnContent = submitBtn.innerHTML;
    submitBtn.disabled = true;
    submitBtn.innerHTML = '<i class="fas fa-circle-notch fa-spin"></i> Processing Grievance...';
    
    // Form Data Construction
    const formData = new FormData();
    formData.append("title", title);
    formData.append("category", category);
    formData.append("priority", priority);
    formData.append("description", description);
    formData.append("location", location);
    if (currentLat) formData.append("latitude", currentLat);
    if (currentLon) formData.append("longitude", currentLon);
    if (imageFile) formData.append("image", imageFile);

    try {
        const response = await fetch(`${MK_CONFIG.BASE_URL}/citizen/complaints`, {
            method: "POST",
            headers: {
                "Authorization": "Bearer " + localStorage.getItem("token")
            },
            body: formData
        });

        const result = await response.json();

        if (response.ok) {
            // SUCCESS POPUP
            showSuccessPopup(result.id);
            
            form.reset();
            const preview = document.getElementById("preview");
            const dropZone = document.getElementById("dropZone");
            if (preview) preview.style.display = "none";
            if (dropZone) dropZone.style.display = "block";
            currentLat = null;
            currentLon = null;

            setTimeout(() => {
                window.location.href = `my-complaints.html`;
            }, 3500);

        } else {
            showErrorPopup(result.message || "Submission failed.");
        }
    } catch (err) {
        console.error(err);
        showErrorPopup("Network anomaly detected. Please verify server connection.");
    } finally {
        submitBtn.disabled = false;
        submitBtn.innerHTML = originalBtnContent;
    }
}

function showSuccessPopup(id) {
    const container = document.getElementById('alert-container');
    const alert = document.createElement('div');
    alert.style.cssText = `
        background: #10B981;
        color: white;
        padding: 20px 30px;
        border-radius: 12px;
        box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.2);
        display: flex;
        align-items: center;
        gap: 15px;
        margin-bottom: 15px;
        animation: slideDown 0.5s cubic-bezier(0.68, -0.55, 0.265, 1.55);
        pointer-events: auto;
    `;
    
    alert.innerHTML = `
        <i class="fas fa-check-circle" style="font-size: 2rem;"></i>
        <div>
            <h4 style="margin: 0; font-size: 1.1rem;">Submission Successful!</h4>
            <p style="margin: 5px 0 0 0; opacity: 0.9;">Grievance registered with ID: <strong>#${id}</strong></p>
        </div>
    `;
    
    container.appendChild(alert);

    // Style for animation
    if (!document.getElementById('alert-style')) {
        const style = document.createElement('style');
        style.id = 'alert-style';
        style.textContent = `
            @keyframes slideDown {
                from { transform: translateY(-100px); opacity: 0; }
                to { transform: translateY(0); opacity: 1; }
            }
            @keyframes fadeOut {
                from { opacity: 1; }
                to { opacity: 0; }
            }
        `;
        document.head.appendChild(style);
    }

    setTimeout(() => {
        alert.style.animation = 'fadeOut 0.5s forwards';
        setTimeout(() => alert.remove(), 500);
    }, 4000);
}

function showErrorPopup(msg) {
    const container = document.getElementById('alert-container');
    const alert = document.createElement('div');
    alert.style.cssText = `
        background: #EF4444;
        color: white;
        padding: 15px 25px;
        border-radius: 10px;
        box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 10px;
        animation: slideDown 0.4s ease-out;
        pointer-events: auto;
    `;
    
    alert.innerHTML = `
        <i class="fas fa-exclamation-circle" style="font-size: 1.5rem;"></i>
        <p style="margin: 0;">${msg}</p>
    `;
    
    container.appendChild(alert);
    setTimeout(() => {
        alert.style.animation = 'fadeOut 0.5s forwards';
        setTimeout(() => alert.remove(), 500);
    }, 4000);
}

function getLocation() {
    const locInput = document.getElementById("location");
    const locBtn = event.currentTarget;
    if (!navigator.geolocation) {
        alert("Geolocation not supported by this browser.");
        return;
    }

    const originalIcon = locBtn && locBtn.innerHTML ? locBtn.innerHTML : '<i class="fas fa-location-arrow"></i>';
    if(locBtn && locBtn.innerHTML) locBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i>';
    
    navigator.geolocation.getCurrentPosition(
        async (pos) => {
            const { latitude, longitude } = pos.coords;
            currentLat = latitude;
            currentLon = longitude;

            try {
                // Determine user language
                const userLang = localStorage.getItem('preferredLanguage') || 'en';
                const acceptLang = userLang === 'ta' ? 'ta,en;q=0.9' : 'en-US,en;q=0.9';

                // Reverse Geocoding for Exact and Detailed Address
                // Using high zoom level (18) for pinpoint accuracy
                const res = await fetch(`https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=${latitude}&lon=${longitude}&addressdetails=1&zoom=18`, {
                    headers: {
                        'Accept-Language': acceptLang
                    }
                });
                const data = await res.json();
                
                if (data && data.address) {
                    const a = data.address;
                    // Building a very detailed address string
                    const parts = [];
                    
                    // High-accuracy parts first
                    if (a.house_number) parts.push(a.house_number);
                    if (a.building) parts.push(a.building);
                    if (a.road) parts.push(a.road);
                    if (a.neighbourhood) parts.push(a.neighbourhood);
                    if (a.suburb) parts.push(a.suburb);
                    if (a.village || a.town || a.city_district) parts.push(a.village || a.town || a.city_district);
                    if (a.city) parts.push(a.city);
                    if (a.state_district) parts.push(a.state_district);
                    if (a.state) parts.push(a.state);
                    if (a.postcode) parts.push(a.postcode);

                    const detailedAddress = parts.join(", ");
                    locInput.value = detailedAddress || data.display_name;
                    
                    // Add visual confirmation
                    locInput.style.borderColor = '#10B981';
                    setTimeout(() => locInput.style.borderColor = '', 2000);
                } else {
                    locInput.value = `${latitude.toFixed(6)}, ${longitude.toFixed(6)}`;
                }
            } catch (err) {
                console.error("Geocoding error:", err);
                locInput.value = `${latitude.toFixed(6)}, ${longitude.toFixed(6)}`;
            } finally {
                if(locBtn && locBtn.innerHTML) locBtn.innerHTML = originalIcon;
            }
        },
        (err) => {
            if(locBtn && locBtn.innerHTML) locBtn.innerHTML = originalIcon;
            let errorMsg = "Location access denied.";
            if(err.code === 2) errorMsg = "Position unavailable. Please try again or enter manually.";
            if(err.code === 3) errorMsg = "Location request timed out.";
            alert(errorMsg);
        },
        { 
            enableHighAccuracy: true, // Use GPS for maximum precision
            timeout: 15000, 
            maximumAge: 0  // Force fresh location, no caching
        }
    );
}

function previewImage(event) {
    const preview = document.getElementById("preview");
    const dropZone = document.getElementById("dropZone");
    const file = event.target.files[0];
    if (!file) {
        if (preview) preview.style.display = "none";
        if (dropZone) dropZone.style.display = "block";
        return;
    }
    const reader = new FileReader();
    reader.onload = () => {
        if (preview) {
            preview.src = reader.result;
            preview.style.display = "block";
        }
        if (dropZone) dropZone.style.display = "none";
    };
    reader.readAsDataURL(file);
}