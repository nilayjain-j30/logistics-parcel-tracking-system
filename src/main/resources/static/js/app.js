
const API_BASE_URL = "/api";

function getApiUrl(endpoint) {
    return `${API_BASE_URL}${endpoint}`;
}

function saveLoginData(data) {

    localStorage.setItem("token", data.token);
    localStorage.setItem("userId", data.id);
    localStorage.setItem("userName", data.name);
    localStorage.setItem("userEmail", data.email);
    localStorage.setItem("userRole", data.role);

}

function getToken() {
    return localStorage.getItem("token");
}

function getUserRole() {
    return localStorage.getItem("userRole");
}

function isLoggedIn() {
    return !!getToken();
}


function logout() {

    localStorage.clear();

    window.location.href = "/pages/login.html";

}

//req handeling api
async function apiRequest(endpoint, options = {}) {

    const token = getToken();

    const headers = {
        "Content-Type": "application/json",
        ...options.headers
    };

    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    const response = await fetch(getApiUrl(endpoint), {
        ...options,
        headers
    });

    if (response.status === 401) {
        logout();
        throw new Error("Session expired. Please login again.");
    }

    const contentType = response.headers.get("content-type");

    const result = contentType &&
    contentType.includes("application/json")
        ? await response.json()
        : null;

    if (!response.ok) {

        throw new Error(
            result?.message ||
            result?.error ||
            "Something went wrong"
        );

    }

    return result;

}

function redirectByRole() {

    const role = getUserRole();

    if (role === "ADMIN") {

        window.location.href = "/pages/dashboard.html";

    } else if (role === "STAFF") {

        window.location.href = "/pages/shipments.html";

    } else if (role === "CUSTOMER") {

        window.location.href = "/pages/shipments.html";

    } else {

        logout();

    }

}

const rolePermissions = {

    ADMIN: [
        "dashboard.html",
        "shipments.html",
        "tracking.html",
        "hubs.html",
        "deliveries.html",
        "users.html"
    ],

    STAFF: [
        "shipments.html",
        "tracking.html",
        "hubs.html",
        "deliveries.html"
    ],

    CUSTOMER: [
        "shipments.html",
        "tracking.html"
    ]

};

function protectPage() {

    const currentPage =
        window.location.pathname.split("/").pop();

    const publicPages = [
        "login.html",
        "register.html",
        "tracking.html"
    ];

    if (publicPages.includes(currentPage)) {
        return true;
    }

    if (!isLoggedIn()) {

        window.location.href = "/pages/login.html";

        return false;

    }

    const role = getUserRole();

    const allowedPages = rolePermissions[role] || [];

    if (!allowedPages.includes(currentPage)) {

        redirectByRole();

        return false;

    }

    return true;

}


function applyRoleBasedNavigation() {

    const role = (getUserRole() || "").trim().toUpperCase();

    document.querySelectorAll("[data-roles]").forEach(element => {

        const allowedRoles = element.dataset.roles
            .split(",")
            .map(item => item.trim().toUpperCase());

        element.style.display = allowedRoles.includes(role)
            ? ""
            : "none";
    });
}
document.addEventListener("DOMContentLoaded", () => {
    if (isLoggedIn()) {
        applyRoleBasedNavigation();
    }
});


function redirectIfLoggedIn() {

    const currentPage =
        window.location.pathname.split("/").pop();

    if (
        isLoggedIn() &&
        (
            currentPage === "login.html" ||
            currentPage === "register.html"
        )
    ) {

        redirectByRole();

    }

}
