const API_BASE_URL =
    "http://localhost:8080/makkalkural";

/* =========================
   LOAD DETAILS
========================= */

async function loadComplaintDetails() {

    const params =
        new URLSearchParams(
            window.location.search
        );

    const complaintId =
        params.get("id");

    if (!complaintId) {

        alert("Complaint ID Missing");

        return;
    }

    try {

        const response =
            await fetch(
                `${API_BASE_URL}/staff/dashboard`,
                {
                    method: "GET",

                    headers: {
                        Authorization:
                            "Bearer " +
                            localStorage.getItem("token")
                    }
                }
            );

        if (!response.ok) {

            alert("Failed To Load");

            return;
        }

        const result =
            await response.json();

        const complaints =
            result.complaints || [];

        const complaint =
            complaints.find(
                c => c.id == complaintId
            );

        if (!complaint) {

            alert("Complaint Not Found");

            return;
        }

        /* =========================
           SET VALUES
        ========================= */

        document.getElementById(
            "complaintId"
        ).innerText =
            "#" + complaint.id;

        document.getElementById(
            "category"
        ).innerText =
            complaint.category || "-";

        document.getElementById(
            "priority"
        ).innerText =
            complaint.priority || "-";

        document.getElementById(
            "description"
        ).innerText =
            complaint.description || "-";

        document.getElementById(
            "location"
        ).innerText =
            getLocationName(
                complaint.location
            );

        /* =========================
           STATUS
        ========================= */

        document.getElementById(
            "status"
        ).innerHTML = `

            <span class="status-badge ${complaint.status}">

                ${complaint.status}

            </span>
        `;

        /* =========================
           IMAGE
        ========================= */

        const image =
            document.getElementById(
                "complaintImage"
            );

        const noImage =
            document.getElementById(
                "noImageMsg"
            );

        if (
            complaint.imagePath &&
            complaint.imagePath !== "null"
        ) {

            image.src =
                getImageUrl(
                    complaint.imagePath
                );

            image.style.display =
                "block";

            noImage.style.display =
                "none";

            image.onerror = function () {

                image.style.display =
                    "none";

                noImage.style.display =
                    "block";
            };

        } else {

            image.style.display =
                "none";

            noImage.style.display =
                "block";
        }

        /* =========================
           STATUS SELECT
        ========================= */

        document.getElementById(
            "updateStatus"
        ).value =
            complaint.status;

    } catch (e) {

        console.error(e);

        alert("Server Error");
    }
}

/* =========================
   UPDATE COMPLAINT
========================= */

document.addEventListener(
    "DOMContentLoaded",
    () => {

        const form =
            document.getElementById(
                "statusUpdateForm"
            );

        if (form) {

            form.addEventListener(
                "submit",
                async function (e) {

                    e.preventDefault();

                    const params =
                        new URLSearchParams(
                            window.location.search
                        );

                    const complaintId =
                        params.get("id");

                    const status =
                        document.getElementById(
                            "updateStatus"
                        ).value;

                    try {

                        const response =
                            await fetch(
                                `${API_BASE_URL}/staff/update-status`,
                                {
                                    method: "PUT",

                                    headers: {

                                        "Content-Type":
                                            "application/json",

                                        Authorization:
                                            "Bearer " +
                                            localStorage.getItem(
                                                "token"
                                            )
                                    },

                                    body: JSON.stringify({
                                        id: complaintId,
                                        status: status
                                    })
                                }
                            );

                        const result =
                            await response.json();

                        if (response.ok) {

                            alert(
                                "Complaint Updated Successfully"
                            );

                            location.reload();

                        } else {

                            alert(
                                result.message
                            );
                        }

                    } catch (e) {

                        console.error(e);

                        alert(
                            "Update Failed"
                        );
                    }
                }
            );
        }
    }
);

/* =========================
   LOCATION NAME
========================= */

function getLocationName(location) {

    if (
        !location ||
        location === "null"
    ) {

        return "-";
    }

    if (location.includes(",")) {

        const parts =
            location.split(",");

        if (parts.length === 2) {

            const lat =
                parseFloat(parts[0]);

            const lng =
                parseFloat(parts[1]);

            if (
                lat >= 9.53 &&
                lat <= 9.54 &&
                lng >= 77.65 &&
                lng <= 77.66
            ) {

                return "Rajapalayam";
            }

            return "Tamil Nadu";
        }
    }

    return location;
}

/* =========================
   IMAGE URL
========================= */

function getImageUrl(imagePath) {

    if (
        !imagePath ||
        imagePath === "null"
    ) {

        return "../images/no-image.png";
    }

    imagePath =
        imagePath.replace(/^\/+/, "");

    return `${API_BASE_URL}/${encodeURI(imagePath)}`;
}