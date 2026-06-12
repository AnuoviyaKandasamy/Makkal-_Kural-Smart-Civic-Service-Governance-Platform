let trendChartInstance = null;
let categoryChartInstance = null;

document.addEventListener("DOMContentLoaded", () => {
    loadDashboardStats();
});

async function loadDashboardStats() {
    try {
        const response = await fetch(`${MK_CONFIG.BASE_URL}/admin/dashboard`, {
            headers: MK_CONFIG.getHeaders()
        });

        if (!response.ok) throw new Error("API Failure");

        const result = await response.json();

        // Update Counter Widgets
        document.getElementById("totalCitizens").innerText = result.totalCitizens || 0;
        document.getElementById("totalStaff").innerText = result.totalStaff || 0;
        document.getElementById("totalComplaints").innerText = result.total || 0;
        document.getElementById("openComplaints").innerText = result.open || 0;
        document.getElementById("resolvedComplaints").innerText = result.completed || 0;
        document.getElementById("escalatedComplaints").innerText = result.escalated || 0;

        renderRecentComplaints(result.recentComplaints || []);
        initializeCharts(result);

    } catch (error) {
        console.error("Dashboard Error:", error);
    }
}

function renderRecentComplaints(complaints) {
    const table = document.getElementById("recentComplaintTable");
    table.innerHTML = "";

    if (complaints.length === 0) {
        table.innerHTML = `<tr><td colspan="8" style="text-align:center; padding:40px;">No complaints found</td></tr>`;
        return;
    }

    complaints.forEach(c => {
        table.innerHTML += `
            <tr>
                <td style="font-weight:700;">#${c.id}</td>
                <td>
                    <div style="display:flex; align-items:center; gap:10px;">
                        <div style="width:32px; height:32px; background:var(--accent-blue); color:white; border-radius:50%; display:flex; align-items:center; justify-content:center; font-size:0.8rem;">
                            ${(c.citizenName || 'U').charAt(0).toUpperCase()}
                        </div>
                        <span>${c.citizenName || 'Unknown'}</span>
                    </div>
                </td>
                <td><span class="badge" style="background:#f1f5f9; color:var(--text-main);">${c.category}</span></td>
                <td><span class="badge badge-${c.status.toLowerCase()}">${c.status}</span></td>
                <td><span class="badge" style="border:1px solid var(--border-color);">${c.priority}</span></td>
                <td>
                    <select class="form-input" style="padding:5px; font-size:0.85rem;" onchange="updateStatus(${c.id}, this.value)">
                        <option value="OPEN" ${c.status==='OPEN'?'selected':''}>OPEN</option>
                        <option value="ASSIGNED" ${c.status==='ASSIGNED'?'selected':''}>ASSIGNED</option>
                        <option value="IN_PROGRESS" ${c.status==='IN_PROGRESS'?'selected':''}>IN_PROGRESS</option>
                        <option value="RESOLVED" ${c.status==='RESOLVED'?'selected':''}>RESOLVED</option>
                        <option value="ESCALATED" ${c.status==='ESCALATED'?'selected':''}>ESCALATED</option>
                    </select>
                </td>
                <td>
                    <input type="number" class="form-input" style="width:80px; padding:5px;" placeholder="ID" id="staff_${c.id}">
                </td>
                <td>
                    <button class="btn btn-primary" style="padding:6px 12px; font-size:0.8rem;" onclick="reassign(${c.id})">Assign</button>
                </td>
            </tr>
        `;
    });
}

function initializeCharts(data) {
    // 1. Department Doughnut Chart
    const deptCtx = document.getElementById('pieChart').getContext('2d');
    const deptLabels = Object.keys(data.departmentData || {});
    const deptValues = Object.values(data.departmentData || {});

    if (categoryChartInstance) categoryChartInstance.destroy();
    categoryChartInstance = new Chart(deptCtx, {
        type: 'doughnut',
        data: {
            labels: deptLabels,
            datasets: [{
                data: deptValues,
                backgroundColor: ['#306EE8', '#10B981', '#F59E0B', '#EF4444', '#8B5CF6']
            }]
        },
        options: { responsive: true, maintainAspectRatio: false }
    });

    // 2. Status Trend Bar Chart
    const trendCtx = document.getElementById('lineChart').getContext('2d');
    if (trendChartInstance) trendChartInstance.destroy();
    trendChartInstance = new Chart(trendCtx, {
        type: 'bar',
        data: {
            labels: ['Open', 'Assigned', 'In Progress', 'Resolved', 'Escalated'],
            datasets: [{
                label: 'Volume',
                data: [data.open, data.assigned, data.inProgress, data.completed, data.escalated],
                backgroundColor: '#306EE8',
                borderRadius: 5
            }]
        },
        options: { responsive: true, maintainAspectRatio: false }
    });
}

async function updateStatus(id, status) {
    const res = await fetch(`${MK_CONFIG.BASE_URL}/admin/update-status`, {
        method: "PUT",
        headers: MK_CONFIG.getHeaders(),
        body: JSON.stringify({ complaintId: id, status: status })
    });
    if(res.ok) loadDashboardStats();
}

async function reassign(id) {
    const staffId = document.getElementById(`staff_${id}`).value;
    if(!staffId) return alert("Enter Staff ID");
    const res = await fetch(`${MK_CONFIG.BASE_URL}/admin/reassign`, {
        method: "PUT",
        headers: MK_CONFIG.getHeaders(),
        body: JSON.stringify({ complaintId: id, staffId: staffId })
    });
    if(res.ok) loadDashboardStats();
}
