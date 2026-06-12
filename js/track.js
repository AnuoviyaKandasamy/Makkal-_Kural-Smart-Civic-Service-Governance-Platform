const TRACK_BASE_URL = window.location.origin + "/makkalkural";

async function trackComplaint() {
    const input = document.getElementById("complaintId");
    const resultContainer = document.getElementById("result");
    const complaintId = input.value.trim();

    if (!complaintId) return;

    resultContainer.innerHTML = '<div class="loader"></div>';

    try {
        const response = await fetch(`${TRACK_BASE_URL}/complaint/track?id=${complaintId}`);
        if (!response.ok) throw new Error("Not Found");
        
        const data = await response.json();
        renderResult(data);
    } catch (err) {
        resultContainer.innerHTML = `<div class="card" style="border-color: var(--danger); color: var(--danger);">
            <i class="fas fa-exclamation-circle"></i> Complaint ID not found or server error.
        </div>`;
    }
}

function renderResult(data) {
    const statusMap = {
        'OPEN': 1,
        'ASSIGNED': 2,
        'IN_PROGRESS': 3,
        'RESOLVED': 4
    };
    
    const currentStep = statusMap[data.status] || 1;

    let html = `
        <div class="card animate-fade-in" style="margin-top: 30px;">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px;">
                <h2 style="margin: 0;">#${data.id} - ${data.title}</h2>
                <span class="badge badge-${data.status.toLowerCase()}">${data.status}</span>
            </div>

            <div class="status-timeline">
                <div class="timeline-item ${currentStep >= 1 ? 'active' : ''}">
                    <div class="timeline-dot"></div>
                    <div class="timeline-content">
                        <h4>Complaint Received</h4>
                        <p>${new Date(data.createdAt).toLocaleString()}</p>
                    </div>
                </div>
                <div class="timeline-item ${currentStep >= 2 ? 'active' : ''}">
                    <div class="timeline-dot"></div>
                    <div class="timeline-content">
                        <h4>Department Assigned</h4>
                        <p>${data.departmentName || 'Processing...'}</p>
                    </div>
                </div>
                <div class="timeline-item ${currentStep >= 3 ? 'active' : ''}">
                    <div class="timeline-dot"></div>
                    <div class="timeline-content">
                        <h4>Work In Progress</h4>
                        <p>Field staff investigating issue</p>
                    </div>
                </div>
                <div class="timeline-item ${currentStep >= 4 ? 'active' : ''}">
                    <div class="timeline-dot"></div>
                    <div class="timeline-content">
                        <h4>Resolved</h4>
                        <p>${data.completedDate ? new Date(data.completedDate).toLocaleString() : 'Pending'}</p>
                    </div>
                </div>
            </div>

            <div style="margin-top: 30px; padding-top: 20px; border-top: 1px solid var(--border-color); display: grid; grid-template-columns: 1fr 1fr; gap: 20px;">
                <div>
                    <span style="color: var(--text-muted); font-size: 0.8rem; text-transform: uppercase;">Category</span>
                    <p><strong>${data.category}</strong></p>
                </div>
                <div>
                    <span style="color: var(--text-muted); font-size: 0.8rem; text-transform: uppercase;">Location</span>
                    <p><strong>${data.location}</strong></p>
                </div>
            </div>
        </div>
    `;
    document.getElementById("result").innerHTML = html;
}
