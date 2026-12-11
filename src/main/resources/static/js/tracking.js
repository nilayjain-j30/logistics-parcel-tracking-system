
let currentTrackingNumber = null;


// ==========================================
// 1. PAGE INITIALIZATION
// ==========================================

document.addEventListener("DOMContentLoaded", () => {

    const trackingForm = document.getElementById("trackingForm");
    const statusUpdateForm = document.getElementById("statusUpdateForm");

    // Tracking form submission
    if (trackingForm) {

        trackingForm.addEventListener("submit", (event) => {
            event.preventDefault();
            trackShipment();
        });

    }

    // Shipment status update form submission
    if (statusUpdateForm) {

        statusUpdateForm.addEventListener(
            "submit",
            updateShipmentStatus
        );

    }

    // Hide status update form for customers and guests
    configureStatusUpdateSection();

});


// ==========================================
// 2. TRACK SHIPMENT
// ==========================================

async function trackShipment() {

    const trackingNumber =
        document.getElementById("trackingNumber").value.trim();

    const trackingMessage =
        document.getElementById("trackingMessage");

    const trackingResult =
        document.getElementById("trackingResult");

    if (!trackingNumber) {

        trackingMessage.textContent =
            "Please enter a tracking number.";

        trackingResult.hidden = true;
        currentTrackingNumber = null;

        configureStatusUpdateSection();

        return;
    }

    try {

        trackingMessage.textContent = "Searching shipment...";

        trackingResult.hidden = true;

        // Public API: JWT not required
        const response = await fetch(
            getApiUrl(
                `/tracking/${encodeURIComponent(trackingNumber)}`
            )
        );

        const result = await response.json();

        if (!response.ok) {

            throw new Error(
                result.message ||
                result.error ||
                "Shipment not found."
            );

        }

        // Save tracking number
        currentTrackingNumber = trackingNumber;

        // Display shipment information
        displayTrackingDetails(result);

        // Show update form only for ADMIN and STAFF
        configureStatusUpdateSection();

        trackingMessage.textContent = "";

    } catch (error) {

        console.error("Tracking error:", error);

        currentTrackingNumber = null;

        trackingResult.hidden = true;

        configureStatusUpdateSection();

        trackingMessage.textContent =
            error.message || "Unable to find shipment.";

    }

}


// ==========================================
// 3. DISPLAY TRACKING DETAILS
// ==========================================

function displayTrackingDetails(shipment) {

    const trackingResult =
        document.getElementById("trackingResult");

    if (!trackingResult) {
        return;
    }

    trackingResult.hidden = false;

    setText("resultTrackingNumber", shipment.trackingNumber);

    setText("senderName", shipment.senderName);

    setText("receiverName", shipment.receiverName);

    // Use backend response fields
    setText(
        "originHub",
        shipment.originHubName || shipment.originHub
    );

    setText(
        "destinationHub",
        shipment.destinationHubName || shipment.destinationHub
    );

    setText(
        "currentStatus",
        formatStatus(shipment.currentStatus)
    );

    displayTrackingHistory(shipment.trackingHistory);

}


// ==========================================
// 4. HELPER TO UPDATE TEXT
// ==========================================

function setText(elementId, value) {

    const element = document.getElementById(elementId);

    if (element) {
        element.textContent = value ?? "-";
    }

}


// ==========================================
// 5. DISPLAY TRACKING HISTORY
// ==========================================

function displayTrackingHistory(history) {

    const historyContainer =
        document.getElementById("trackingHistory");

    if (!historyContainer) {
        return;
    }

    historyContainer.innerHTML = "";

    if (!Array.isArray(history) || history.length === 0) {

        historyContainer.textContent =
            "No tracking history available.";

        return;
    }

    history.forEach(event => {

        const item = document.createElement("div");
        item.className = "timeline-item";

        const status = document.createElement("h4");
        status.textContent = formatStatus(event.status);

        const description = document.createElement("p");
        description.textContent = event.description || "-";

        const location = document.createElement("p");
        location.textContent =
            `Location: ${event.location || "-"}`;

        const updatedBy = document.createElement("p");
        updatedBy.textContent =
            `Updated by: ${event.updatedBy || "-"}`;

        const date = document.createElement("small");

        date.textContent = event.createdAt
            ? new Date(event.createdAt).toLocaleString("en-IN")
            : "-";

        item.append(
            status,
            description,
            location,
            updatedBy,
            date
        );

        historyContainer.appendChild(item);

    });

}


// ==========================================
// 6. FORMAT SHIPMENT STATUS
// ==========================================

function formatStatus(status) {

    if (!status) {
        return "-";
    }

    return status
        .replaceAll("_", " ")
        .toLowerCase()
        .replace(/\b\w/g, character =>
            character.toUpperCase()
        );

}


// ==========================================
// 7. CONFIGURE STATUS UPDATE FORM
// ==========================================

function configureStatusUpdateSection() {

    const section =
        document.getElementById("statusUpdateSection");

    if (!section) {
        return;
    }

    const role = getUserRole();

    const isAuthorized =
        isLoggedIn() &&
        (role === "ADMIN" || role === "STAFF");

    // Show form only to ADMIN and STAFF
    // Require a successfully tracked shipment
    section.hidden = !(
        isAuthorized &&
        currentTrackingNumber
    );

}


// ==========================================
// 8. UPDATE SHIPMENT STATUS
// ==========================================

async function updateShipmentStatus(event) {

    event.preventDefault();

    const message =
        document.getElementById("statusUpdateMessage");

    if (!message) {
        return;
    }

    if (!currentTrackingNumber) {

        message.textContent =
            "Please track a shipment first.";

        return;
    }

    if (getUserRole() !== "ADMIN" && getUserRole() !== "STAFF") {

        message.textContent =
            "You are not authorized to update shipment status.";

        return;
    }

    const requestData = {

        status: document.getElementById("newStatus").value,

        location: document
            .getElementById("updateLocation")
            .value.trim(),

        description: document
            .getElementById("updateDescription")
            .value.trim()

    };

    if (
        !requestData.status ||
        !requestData.location ||
        !requestData.description
    ) {

        message.textContent =
            "Please fill in all status update fields.";

        return;
    }

    try {

        message.textContent =
            "Updating shipment status...";

        // Protected API: JWT attached by apiRequest()
        await apiRequest(
            `/tracking/${encodeURIComponent(currentTrackingNumber)}/status`,
            {
                method: "PATCH",

                body: JSON.stringify(requestData)
            }
        );

        // Clear update form
        document
            .getElementById("statusUpdateForm")
            .reset();

        // Refresh shipment details and tracking history
        await trackShipment();

        message.textContent =
            "Shipment status updated successfully.";

    } catch (error) {

        console.error("Status update error:", error);

        message.textContent =
            error.message ||
            "Unable to update shipment status.";

    }

}
