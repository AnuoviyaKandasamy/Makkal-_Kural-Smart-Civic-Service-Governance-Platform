let allComplaints = [];

document.addEventListener("DOMContentLoaded", () => {
    loadMyComplaints();
});

async function loadMyComplaints() {
    const tableBody = document.getElementById("complaintTable");
    tableBody.innerHTML = `<tr><td colspan="6" style="text-align:center; padding:50px; color:var(--text-muted);">
        <i class="fas fa-sync fa-spin" style="margin-right:8px;"></i> Syncing with municipal directory...
    </td></tr>`;

    try {
        const response = await fetch(`${MK_CONFIG.BASE_URL}/citizen/complaints/my-complaints`, {
            headers: MK_CONFIG.getHeaders()
        });

        if (response.status === 401) {
            localStorage.clear();
            window.location.href = "../login.html";
            return;
        }

        const data = await response.json();
        allComplaints = data;

        updateSummary(allComplaints);
        renderTable(allComplaints);

    } catch (err) {
        tableBody.innerHTML = `<tr><td colspan="6" style="text-align:center; padding:40px; color:var(--danger);">
            <i class="fas fa-exclamation-triangle"></i> Data synchronization error. Please check your connectivity.
        </td></tr>`;
    }
}

function updateSummary(data) {
    document.getElementById("totalCount").innerText = data.length;
    document.getElementById("openCount").innerText = data.filter(c => c.status === 'OPEN').length;
    document.getElementById("progressCount").innerText = data.filter(c => ['ASSIGNED', 'IN_PROGRESS'].includes(c.status)).length;
    document.getElementById("resolvedCount").innerText = data.filter(c => c.status === 'RESOLVED' || c.status === 'COMPLETED').length;
}

function renderTable(data) {
    const table = document.getElementById("complaintTable");
    const emptyState = document.getElementById("emptyState");

    table.innerHTML = "";

    if (data.length === 0) {
        emptyState.style.display = "block";
        return;
    }

    emptyState.style.display = "none";

    data.forEach(item => {
        const dateStr = new Date(item.createdAt).toLocaleDateString("en-IN", {
            day: "2-digit", month: "short", year: "numeric"
        });

        const row = document.createElement("tr");
        row.innerHTML = `
            <td style="font-weight: 800; color: var(--primary-blue);">#${item.id}</td>
            <td>
                <div style="font-weight: 700; color: var(--primary-dark);">${item.title || 'Civic Issue'}</div>
                <div style="font-size: 0.75rem; color: var(--text-muted); font-weight:600;">${item.category}</div>
            </td>
            <td style="max-width: 250px;">
                <div style="white-space: nowrap; overflow: hidden; text-overflow: ellipsis; font-size: 0.85rem; color: var(--text-secondary);">
                    ${item.description}
                </div>
            </td>
            <td>
                <span class="status-pill status-${getStatusClass(item.status)}">${item.status}</span>
            </td>
            <td>
                <div style="font-size: 0.85rem; font-weight: 600;">${dateStr}</div>
            </td>
            <td>
                <button class="btn btn-outline" style="padding: 6px 14px; font-size: 0.8rem;" onclick="trackThis(${item.id})">
                    <i class="fas fa-eye"></i> Details
                </button>
            </td>
        `;
        table.appendChild(row);
    });
}

function getStatusClass(status) {
    const s = status.toUpperCase();
    if (s === 'OPEN') return 'open';
    if (s === 'RESOLVED' || s === 'COMPLETED') return 'resolved';
    if (s === 'ESCALATED') return 'danger';
    return 'warning';
}

function filterTable() {
    const searchVal = document.getElementById("searchInput").value.toLowerCase();
    const statusVal = document.getElementById("statusFilter").value;

    const filtered = allComplaints.filter(item => {
        const matchSearch = item.category.toLowerCase().includes(searchVal) || 
                            (item.title && item.title.toLowerCase().includes(searchVal)) ||
                            String(item.id).includes(searchVal);
        const matchStatus = statusVal === "" || item.status === statusVal;
        return matchSearch && matchStatus;
    });

    renderTable(filtered);
}

function trackThis(id) {
    localStorage.setItem("complaintId", id);
    window.location.href = "track.html";
}
