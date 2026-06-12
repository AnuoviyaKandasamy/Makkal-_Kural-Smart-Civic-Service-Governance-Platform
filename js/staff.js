let allComplaints = [];

document.addEventListener("DOMContentLoaded", () => {
    loadStaffDashboard();
});

async function loadStaffDashboard() {
    try {
        const response = await fetch(`${MK_CONFIG.BASE_URL}/staff/dashboard`, {
            headers: MK_CONFIG.getHeaders()
        });

        if (!response.ok) throw new Error("Dashboard Failure");

        const result = await response.json();
        
        document.getElementById("assignedCount").innerText = result.assigned || 0;
        document.getElementById("progressCount").innerText = result.inProgress || 0;
        document.getElementById("resolvedCount").innerText = result.completed || 0;

        allComplaints = result.complaints || [];
        renderStaffComplaints(allComplaints);

    } catch (error) {
        console.error(error);
    }
}

function renderStaffComplaints(complaints) {
    const table = document.getElementById("staffComplaintTable");
    table.innerHTML = "";

    if (complaints.length === 0) {
        table.innerHTML = `<tr><td colspan="7" style="text-align:center; padding:40px;">No tasks assigned yet</td></tr>`;
        return;
    }

    complaints.forEach(c => {
        table.innerHTML += `
            <tr>
                <td style="font-weight:700;">#${c.id}</td>
                <td>${c.citizenName || 'Guest'}</td>
                <td><span class="badge" style="background:#f1f5f9; color:var(--text-main);">${c.category}</span></td>
                <td style="max-width:200px; overflow:hidden; text-overflow:ellipsis; white-space:nowrap;">${c.location}</td>
                <td><span class="badge" style="border:1px solid var(--border-color);">${c.priority}</span></td>
                <td><span class="badge badge-${c.status.toLowerCase()}">${c.status}</span></td>
                <td>
                    <div style="display:flex; gap:10px;">
                        <select class="form-input" style="padding:5px; font-size:0.85rem;" onchange="updateStatus(${c.id}, this.value)">
                            <option value="ASSIGNED" ${c.status==='ASSIGNED'?'selected':''}>ASSIGNED</option>
                            <option value="IN_PROGRESS" ${c.status==='IN_PROGRESS'?'selected':''}>IN_PROGRESS</option>
                            <option value="RESOLVED" ${c.status==='RESOLVED'?'selected':''}>RESOLVED</option>
                        </select>
                        <button class="btn btn-outline" style="padding:6px 12px; font-size:0.8rem;" onclick="location.href='complaint-details.html?id=${c.id}'">
                            Details
                        </button>
                    </div>
                </td>
            </tr>
        `;
    });
}

async function updateStatus(id, status) {
    try {
        const response = await fetch(`${MK_CONFIG.BASE_URL}/staff/update-status`, {
            method: "PUT",
            headers: MK_CONFIG.getHeaders(),
            body: JSON.stringify({ id: id, status: status })
        });

        if (response.ok) {
            loadStaffDashboard();
        } else {
            alert("Failed to update status");
        }
    } catch (err) {
        console.error(err);
    }
}
