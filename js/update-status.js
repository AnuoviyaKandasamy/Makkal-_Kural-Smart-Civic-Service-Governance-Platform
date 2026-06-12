
/* =========================
   BASE URL
========================= */

const BASE_URL =
    "http://localhost:8080/makkalkural";

/* =========================
   UPDATE STATUS
========================= */

async function updateStatus() {

    const complaintId =
        document.getElementById(
            "complaintId"
        ).value;

    const status =
        document.getElementById(
            "status"
        ).value;

    const updatedBy =
        document.getElementById(
            "updatedBy"
        ).value;

    const citizenName =
        document.getElementById(
            "citizenName"
        ).value;

    const result =
        document.getElementById(
            "result"
        );

    /* =========================
       VALIDATION
    ========================== */

    if (!complaintId || !status || !updatedBy) {

        result.innerHTML =
            "<p style='color:red'>Please fill all required fields</p>";

        return;
    }

    result.innerHTML =
        "Updating...";

    try {

        /* =========================
           API CALL (YOUR SERVLET)
        ========================== */

        const response = await fetch(

            `${BASE_URL}/complaint/update-status`,

            {
                method: "POST",

                headers: {

                    "Content-Type":
                        "application/x-www-form-urlencoded"
                },

                body: new URLSearchParams({

                    complaintId,
                    status,
                    updatedBy,
                    citizenName
                })
            }
        );

        const text =
            await response.text();

        /* =========================
           RESPONSE
        ========================== */

        if (text.includes("Status Updated")) {

            result.innerHTML =
                "<p style='color:green'>✔ Status Updated Successfully</p>";

        } else {

            result.innerHTML =
                "<p style='color:red'>" + text + "</p>";
        }

    } catch (error) {

        console.error(error);

        result.innerHTML =
            "<p style='color:red'>Server Error</p>";
    }
}