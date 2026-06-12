// ==========================
// auth.js
// ==========================

window.API_BASE_URL =
    "http://localhost:8080/makkalkural";

/* =========================
   CHECK AUTH
========================= */

function checkAuth() {

    const token =
        localStorage.getItem("token");

    if (!token) {

        window.location.href =
            "../login.html";

        return false;
    }

    return true;
}

/* =========================
   GET AUTH HEADERS
========================= */

function getAuthHeaders() {

    return {

        "Authorization":
            "Bearer " +
            localStorage.getItem("token"),

        "Content-Type":
            "application/json"
    };
}

/* =========================
   LOGOUT
========================= */

function logout() {

    const confirmLogout =
        confirm("Logout ?");

    if (confirmLogout) {

        localStorage.clear();

        window.location.href =
            "../login.html";
    }
}