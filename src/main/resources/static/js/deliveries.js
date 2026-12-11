
document.addEventListener("DOMContentLoaded", () => {

    if (!protectPage()) {
        return;
    }

    applyRoleBasedNavigation();

    if (!isLoggedIn()) {
        logout();
        return;
    }

    const role = getUserRole();

    // Only ADMIN and STAFF can access Delivery Management
    if (role !== "ADMIN" && role !== "STAFF") {
        alert("You are not authorized to access Delivery Management.");
        redirectByRole();
        return;
    }

    loadDeliveryCounts();
    loadDeliveries("ready");

});


// Backend delivery API endpoints
const deliveryEndpoints = {
    ready: "/deliveries/ready",
    out: "/deliveries/out-for-delivery",
    delivered: "/deliveries/delivered",
    failed: "/deliveries/failed"
};


// Load counts for all delivery categories
async function loadDeliveryCounts() {

    try {

        const [ready, out, delivered, failed] = await Promise.all([
            apiRequest(deliveryEndpoints.ready),
            apiRequest(deliveryEndpoints.out),
            apiRequest(deliveryEndpoints.delivered),
            apiRequest(deliveryEndpoints.failed)
        ]);

        updateDeliveryCount("readyCount", ready);
        updateDeliveryCount("outForDeliveryCount", out);
        updateDeliveryCount("deliveredCount", delivered);
        updateDeliveryCount("failedCount", failed);

    } catch (error) {

        console.error("Error loading delivery counts:", error);

    }
}


// Safely update a delivery count
function updateDeliveryCount(elementId, deliveries) {

    const element = document.getElementById(elementId);

    if (element) {
        element.textContent = Array.isArray(deliveries)
            ? deliveries.length
            : 0;
    }
}


// Load deliveries based on selected category
async function loadDeliveries(type) {

    const endpoint = deliveryEndpoints[type];

    if (!endpoint) {
        console.error("Invalid delivery type:", type);
        return;
    }

    const tableBody = document.getElementById("deliveryTableBody");

    if (!tableBody) {
        console.error("Delivery table body not found.");
        return;
    }

    tableBody.innerHTML = `
        <tr>
            <td colspan="7">Loading deliveries...</td>
        </tr>
    `;

    try {

        const deliveries = await apiRequest(endpoint);

        tableBody.innerHTML = "";

        if (!Array.isArray(deliveries) || deliveries.length === 0) {

            tableBody.innerHTML = `
                <tr>
                    <td colspan="7">No shipments found.</td>
                </tr>
            `;

            return;
        }

        deliveries.forEach(shipment => {

            const row = document.createElement("tr");

            const values = [
                shipment.trackingNumber,
                shipment.senderName,
                shipment.receiverName,
                shipment.originHubName,
                shipment.destinationHubName,
                shipment.weight != null ? shipment.weight + " kg" : "-",
                formatStatus(shipment.currentStatus)
            ];

            values.forEach(value => {

                const cell = document.createElement("td");

                cell.textContent = value ?? "-";

                row.appendChild(cell);

            });

            tableBody.appendChild(row);

        });

    } catch (error) {

        console.error("Error loading deliveries:", error);

        tableBody.innerHTML = `
            <tr>
                <td colspan="7">Unable to load deliveries. Please try again.</td>
            </tr>
        `;

    }
}


// Format shipment status for display
function formatStatus(status) {

    if (!status) {
        return "-";
    }

    return status
        .replaceAll("_", " ")
        .toLowerCase()
        .replace(/\b\w/g, character => character.toUpperCase());

}
document.addEventListener("DOMContentLoaded", () => {

    if (!protectPage()) {
        return;
    }

    applyRoleBasedNavigation();

    if (!isLoggedIn()) {
        logout();
        return;
    }

    const role = getUserRole();

    if (role !== "ADMIN" && role !== "STAFF") {
        alert("You are not authorized to access Delivery Management.");
        redirectByRole();
        return;
    }

    // ADD THIS CODE
    const deliveryTabs = document.querySelectorAll(".delivery-tab");

    deliveryTabs.forEach(tab => {
        tab.addEventListener("click", () => {

            const type = tab.dataset.status;

            // Remove active class from all tabs
            deliveryTabs.forEach(item => {
                item.classList.remove("active");
            });

            // Activate clicked tab
            tab.classList.add("active");

            // Load selected deliveries
            loadDeliveries(type);
        });
    });

    loadDeliveryCounts();
    loadDeliveries("ready");

});