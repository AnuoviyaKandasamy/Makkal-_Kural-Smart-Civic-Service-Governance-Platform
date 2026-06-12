/* =========================
   COMPLAINT FORM
========================= */

const complaintForm =
    document.getElementById(
        "complaintForm"
    );

/* =========================
   EVENT
========================= */

if (complaintForm) {

    complaintForm.addEventListener(
        "submit",
        async function (event) {

            event.preventDefault();

            await submitComplaint();
        }
    );
}


function checkLogin() {

    const token =
        localStorage.getItem("token");

    if (!token) {

        window.location.href =
            "../login.html";
    }
}
/* =========================
   SUBMIT COMPLAINT
========================= */

async function submitComplaint() {

    /* FORM DATA */

    const formData = new FormData();

    formData.append(
        "category",
        document.getElementById(
            "category"
        ).value
    );

    formData.append(
        "priority",
        document.getElementById(
            "priority"
        ).value
    );

    formData.append(
        "location",
        document.getElementById(
            "location"
        ).value
    );

    formData.append(
        "description",
        document.getElementById(
            "description"
        ).value
    );

    /* IMAGE */

    const imageFile =
        document.getElementById(
            "image"
        ).files[0];

    if (imageFile) {

        formData.append(
            "image",
            imageFile
        );
    }

    try {

        /* API CALL */

        const response = await fetch(

            `${BASE_URL}/complaints`,

            {
                method: "POST",

                headers: {

                    Authorization:
                        "Bearer " +
                        localStorage.getItem(
                            "token"
                        )
                },

                body: formData
            }
        );

        /* RESPONSE */

        const result =
            await response.json();

        if (response.ok) {

            alert(
                "Complaint submitted successfully"
            );

            complaintForm.reset();

        } else {

            alert(
                result.message ||
                "Submission failed"
            );
        }

    } catch (error) {

        console.error(error);

        alert(
            "Server error occurred"
        );
    }
}

/* =========================
   LOAD COMPLAINTS
========================= */

async function loadComplaints() {

    checkAuth();

    try {

        /* API */

        const response = await fetch(

            `${BASE_URL}/complaints/my`,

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

        /* RESULT */

        const complaints =
            await response.json();

        renderComplaints(
            complaints
        );

    } catch (error) {

        console.error(error);

        alert(
            "Failed to load complaints"
        );
    }
}

/* =========================
   RENDER TABLE
========================= */

function renderComplaints(
    complaints
) {

    const tableBody =
        document.getElementById(
            "complaintTableBody"
        );

    if (!tableBody) return;

    tableBody.innerHTML = "";

    complaints.forEach(
        complaint => {

            const row =
                document.createElement("tr");

            row.innerHTML = `

                <td>
                    #${complaint.id}
                </td>

                <td>
                    ${complaint.category}
                </td>

                <td>
                    ${complaint.location}
                </td>

                <td>
                    ${complaint.priority}
                </td>

                <td>

                    <span class="
                        badge
                        ${getStatusBadge(
                complaint.status
            )}
                    ">

                        ${complaint.status}

                    </span>

                </td>

                <td>
                    ${complaint.createdAt}
                </td>

                <td>

                    <button
                        class="view-btn">

                        View

                    </button>

                </td>
            `;

            tableBody.appendChild(
                row
            );
        }
    );
}

/* =========================
   STATUS BADGE
========================= */

function getStatusBadge(
    status
) {

    if (status === "OPEN") {

        return "badge-open";
    }

    if (status === "IN_PROGRESS") {

        return "badge-progress";
    }

    if (status === "RESOLVED") {

        return "badge-resolved";
    }

    if (status === "ESCALATED") {

        return "badge-escalated";
    }

    return "";
}