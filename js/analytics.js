// ==========================
// analytics.js
// ==========================

let categoryChart = null;
let statusChart = null;

/* =========================
   LOAD ANALYTICS
========================= */

async function loadAnalytics() {

    try {

        console.log(
            "Loading Analytics..."
        );

        /* =========================
           TOKEN CHECK
        ========================= */

        const token =
            localStorage.getItem(
                "token"
            );

        if (!token) {

            alert(
                "Login Required"
            );

            window.location.href =
                "../login.html";

            return;
        }

        /* =========================
           API CALL
        ========================= */

        const response =
            await fetch(

                `${API_BASE_URL}/admin/dashboard`,

                {
                    method: "GET",

                    headers:
                        getAuthHeaders()
                }
            );

        console.log(
            "Response Status:",
            response.status
        );

        if (!response.ok) {

            throw new Error(
                "Analytics API Failed"
            );
        }

        const data =
            await response.json();

        console.log(
            "Analytics Data:",
            JSON.stringify(
                data,
                null,
                2
            )
        );

        /* =========================
           COUNTS
        ========================= */

        const totalCount =
            document.getElementById(
                "totalCount"
            );

        const openCount =
            document.getElementById(
                "openCount"
            );

        const resolvedCount =
            document.getElementById(
                "resolvedCount"
            );

        if (totalCount) {

            totalCount.innerText =
                data.total || 0;
        }

        if (openCount) {

            openCount.innerText =
                data.open || 0;
        }

        if (resolvedCount) {

            resolvedCount.innerText =
                data.completed || 0;
        }

        /* =========================
           CATEGORY MAP
        ========================= */

        const categoryMap = {};

        (
            data.recentComplaints || []
        ).forEach(c => {

            const category =
                c.category || "Other";

            categoryMap[category] =
                (categoryMap[category] || 0) + 1;
        });

        console.log(
            "Category Map:",
            categoryMap
        );

        /* =========================
           DESTROY OLD CHARTS
        ========================= */

        if (categoryChart) {

            categoryChart.destroy();
        }

        if (statusChart) {

            statusChart.destroy();
        }

        /* =========================
           CATEGORY CHART
        ========================= */

        const categoryCanvas =
            document.getElementById(
                "categoryChart"
            );

        console.log(
            "Category Canvas:",
            categoryCanvas
        );

        if (categoryCanvas) {

            categoryChart =
                new Chart(
                    categoryCanvas,
                    {

                        type: "doughnut",

                        data: {

                            labels:
                                Object.keys(
                                    categoryMap
                                ),

                            datasets: [

                                {

                                    data:
                                        Object.values(
                                            categoryMap
                                        ),

                                    backgroundColor: [

                                        "#0F4C81",
                                        "#FF9800",
                                        "#2E7D32",
                                        "#D32F2F",
                                        "#6A1B9A"
                                    ],

                                    borderWidth: 2
                                }
                            ]
                        },

                        options: {

                            responsive: true,

                            maintainAspectRatio: false,

                            animation: false,

                            plugins: {

                                legend: {

                                    position: "bottom"
                                }
                            }
                        }
                    }
                );
        }

        /* =========================
           STATUS CHART
        ========================= */

        const statusCanvas =
            document.getElementById(
                "statusChart"
            );

        console.log(
            "Status Canvas:",
            statusCanvas
        );

        if (statusCanvas) {

            statusChart =
                new Chart(
                    statusCanvas,
                    {

                        type: "bar",

                        data: {

                            labels: [

                                "OPEN",
                                "ASSIGNED",
                                "IN_PROGRESS",
                                "COMPLETED",
                                "ESCALATED"
                            ],

                            datasets: [

                                {

                                    label:
                                        "Complaints",

                                    data: [

                                        data.open || 0,

                                        data.assigned || 0,

                                        data.inProgress || 0,

                                        data.completed || 0,

                                        data.escalated || 0
                                    ],

                                    backgroundColor: [

                                        "#FFC107",
                                        "#2196F3",
                                        "#3F51B5",
                                        "#4CAF50",
                                        "#F44336"
                                    ],

                                    borderRadius: 10
                                }
                            ]
                        },

                        options: {

                            responsive: true,

                            maintainAspectRatio: false,

                            animation: false,

                            scales: {

                                y: {

                                    beginAtZero: true,

                                    ticks: {

                                        stepSize: 1
                                    }
                                }
                            },

                            plugins: {

                                legend: {

                                    display: false
                                }
                            }
                        }
                    }
                );
        }

        console.log(
            "Analytics Loaded Successfully"
        );

    } catch (error) {

        console.error(
            "Analytics Error:",
            error
        );

        alert(
            "Analytics Load Failed"
        );
    }
}

/* =========================
   INIT
========================= */

window.onload = () => {

    console.log(
        "Analytics Page Loaded"
    );

    if (
        typeof Chart === "undefined"
    ) {

        console.error(
            "Chart.js Not Loaded"
        );

        return;
    }

    loadAnalytics();
};