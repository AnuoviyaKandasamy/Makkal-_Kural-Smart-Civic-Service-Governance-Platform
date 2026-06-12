/* =========================
   GLOBAL MAP
========================= */

let map;

/* =========================
   INIT MAP
========================= */

async function initializeComplaintMap() {

    checkAuth();

    /* =========================
       CREATE MAP
    ========================== */

    map = L.map(
        "complaintMap"
    ).setView(
        [9.9252, 78.1198], // Madurai

        11
    );

    /* =========================
       TILE LAYER
    ========================== */

    L.tileLayer(

        "https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png",

        {

            attribution:
                "&copy; OpenStreetMap"
        }

    ).addTo(map);

    /* =========================
       LOAD COMPLAINTS
    ========================== */

    await loadComplaintMarkers();
}

/* =========================
   LOAD MARKERS
========================= */

async function loadComplaintMarkers() {

    try {

        /* API */

        const response = await fetch(

            `${BASE_URL}/admin/complaint-locations`,

            {
                method: "GET",

                headers: {

                    Authorization:
                        "Bearer " +
                        localStorage.getItem(
                            "token"
                        )
                }
            }
        );

        const complaints =
            await response.json();

        /* ADD MARKERS */

        complaints.forEach(
            complaint => {

                addComplaintMarker(
                    complaint
                );
            }
        );

    } catch (error) {

        console.error(error);

        alert(
            "Failed to load map data"
        );
    }
}

/* =========================
   ADD MARKER
========================= */

function addComplaintMarker(
    complaint
) {

    const marker =
        L.marker([

            complaint.latitude,

            complaint.longitude

        ]).addTo(map);

    /* POPUP */

    marker.bindPopup(`

        <div style="min-width:220px;">

            <h3>
                Complaint #${complaint.id}
            </h3>

            <hr>

            <p>

                <strong>Category:</strong>

                ${complaint.category}

            </p>

            <p>

                <strong>Status:</strong>

                ${complaint.status}

            </p>

            <p>

                <strong>Priority:</strong>

                ${complaint.priority}

            </p>

            <p>

                <strong>Location:</strong>

                ${complaint.location}

            </p>

        </div>

    `);
}