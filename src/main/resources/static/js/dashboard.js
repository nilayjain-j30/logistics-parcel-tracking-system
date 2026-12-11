
document.addEventListener("DOMContentLoaded", () => {

    // Check whether the user is allowed to access this page
    if (!protectPage()) {
        return;
    }

    applyRoleBasedNavigation();

    // Check login status
    if (!isLoggedIn()) {
        logout();
        return;
    }

    const role = getUserRole();

    // Dashboard is ADMIN-only
    if (role !== "ADMIN") {
        redirectByRole();
        return;
    }

    displayUserInformation();
    displayCurrentDate();
    loadDashboardStatistics();

});


// Display logged-in user information
function displayUserInformation() {

    const nameElement = document.getElementById("userName");
    const roleElement = document.getElementById("userRole");

    if (nameElement) {
        nameElement.textContent =
            localStorage.getItem("userName") || "Admin";
    }

    if (roleElement) {
        roleElement.textContent = getUserRole();
    }
}


// Display current date
function displayCurrentDate() {

    const dateElement = document.getElementById("currentDate");

    if (dateElement) {
        dateElement.textContent = new Date().toLocaleDateString("en-IN", {
            weekday: "long",
            year: "numeric",
            month: "long",
            day: "numeric"
        });
    }
}


// Safely update dashboard statistics
function updateStatistic(elementId, value) {

    const element = document.getElementById(elementId);

    if (element) {
        element.textContent = value ?? 0;
    }
}


// Load dashboard statistics from backend
async function loadDashboardStatistics() {

    try {

        const data = await apiRequest("/dashboard");

        updateStatistic("totalShipments", data.totalShipments);
        updateStatistic("inTransitShipments", data.inTransitShipments);
        updateStatistic("deliveredShipments", data.deliveredShipments);
        updateStatistic("failedDeliveries", data.failedDeliveries);
        updateStatistic("totalCustomers", data.totalCustomers);
        updateStatistic("totalHubs", data.totalHubs);
        updateStatistic("activeHubs", data.activeHubs);
        updateStatistic("shipmentsBookedToday", data.shipmentsBookedToday);

    } catch (error) {

        console.error("Dashboard loading error:", error);

        const messageElement = document.getElementById("dashboardMessage");

        if (messageElement) {
            messageElement.textContent =
                error.message || "Unable to load dashboard statistics.";
            messageElement.style.display = "block";
        }

    }
}
