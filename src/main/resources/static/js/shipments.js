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

    // Only customers can book shipments
    const bookingSection = document.getElementById("bookingSection");
    const openBookingButton = document.getElementById("openBookingButton");

    if (role !== "CUSTOMER") {

        if (bookingSection) {
            bookingSection.style.display = "none";
        }

        if (openBookingButton) {
            openBookingButton.style.display = "none";
        }
    }

    // Attach booking form submit event
    const shipmentForm = document.getElementById("shipmentForm");

    if (shipmentForm) {
        shipmentForm.addEventListener("submit", bookShipment);
    }

    loadShipments();
    loadHubs();

});


// Display shipment messages
function showShipmentMessage(message, isError = false) {

    const messageElement = document.getElementById("shipmentMessage");
    if (messageElement) {

        messageElement.textContent = message;
        messageElement.className = isError
            ? "error-message"
            : "success-message";

        messageElement.style.display = "block";

    } else {
        alert(message);
    }
}


// Load shipments based on user role
async function loadShipments() {

    const role = getUserRole();

    const tableBody = document.getElementById("shipmentTableBody");

    if (!tableBody) {
        console.error("Shipment table body not found.");
        return;
    }

    tableBody.innerHTML = `
        <tr>
            <td colspan="8">Loading shipments...</td>
        </tr>
    `;

    try {

        let endpoint;

        if (role === "CUSTOMER") {
            endpoint = "/shipments/my";
        } else if (role === "ADMIN" || role === "STAFF") {
            endpoint = "/shipments";
        } else {
            logout();
            return;
        }

        const shipments = await apiRequest(endpoint);

        tableBody.innerHTML = "";

        if (!Array.isArray(shipments) || shipments.length === 0) {

            tableBody.innerHTML = `
                <tr>
                    <td colspan="8">No shipments found.</td>
                </tr>
            `;

            return;
        }

        shipments.forEach(shipment => {

            const row = document.createElement("tr");

            const values = [
                shipment.trackingNumber,
                shipment.senderName,
                shipment.receiverName,
                shipment.originHubName,
                shipment.destinationHubName,
                shipment.weight != null
                    ? shipment.weight + " kg"
                    : "-",
                shipment.shippingCharge != null
                    ? shipment.shippingCharge
                    : "-",
                formatShipmentStatus(shipment.currentStatus)
            ];

            values.forEach(value => {

                const cell = document.createElement("td");
                cell.textContent = value ?? "-";

                row.appendChild(cell);

            });

            tableBody.appendChild(row);

        });

    } catch (error) {

        console.error("Error loading shipments:", error);

        tableBody.innerHTML = `
            <tr>
                <td colspan="8">Unable to load shipments. Please try again.</td>
            </tr>
        `;

    }
}


// Book a new shipment
async function bookShipment(event) {

    event.preventDefault();

    if (getUserRole() !== "CUSTOMER") {
        showShipmentMessage("Only customers can book shipments.", true);
        return;
    }

    const shipmentForm = document.getElementById("shipmentForm");

    const originHubValue = document.getElementById("originHubId").value;
    const destinationHubValue = document.getElementById("destinationHubId").value;

    if (!originHubValue || !destinationHubValue) {
        showShipmentMessage("Please select both origin and destination hubs.", true);
        return;
    }

    const shipmentData = {

        senderName:
            document.getElementById("senderName").value.trim(),

        senderMobile:
            document.getElementById("senderMobile").value.trim(),

        receiverName:
            document.getElementById("receiverName").value.trim(),

        receiverMobile:
            document.getElementById("receiverMobile").value.trim(),

        originHubId: Number(originHubValue),

        destinationHubId: Number(destinationHubValue),

        weight: Number(document.getElementById("weight").value),

        serviceType:
        document.getElementById("serviceType").value,

        paymentMethod:
        document.getElementById("paymentMethod").value
    };

    if (shipmentData.originHubId === shipmentData.destinationHubId) {
        showShipmentMessage(
            "Origin and destination hubs must be different.",
            true
        );
        return;
    }

    if (
        !shipmentData.senderName ||
        !shipmentData.senderMobile ||
        !shipmentData.receiverName ||
        !shipmentData.receiverMobile ||
        !Number.isFinite(shipmentData.weight) ||
        shipmentData.weight <= 0
    ) {
        showShipmentMessage("Please enter valid shipment details.", true);
        return;
    }

    try {

        const result = await apiRequest("/shipments", {
            method: "POST",
            body: JSON.stringify(shipmentData)
        });

        showShipmentMessage(
            "Shipment booked successfully! Tracking Number: " +
            result.trackingNumber
        );

        if (shipmentForm) {
            shipmentForm.reset();
        }

        await loadShipments();

    } catch (error) {

        console.error("Error booking shipment:", error);

        showShipmentMessage(
            error.message || "Unable to book shipment.",
            true
        );

    }
}


// Load active hubs for shipment booking
async function loadHubs() {

    const originSelect = document.getElementById("originHubId");
    const destinationSelect = document.getElementById("destinationHubId");

    if (!originSelect || !destinationSelect) {
        return;
    }

    try {

        const role = getUserRole();

        const endpoint = role === "CUSTOMER"
            ? "/hubs/active"
            : "/hubs";

        const hubs = await apiRequest(endpoint);

        originSelect.innerHTML =
            '<option value="">Select Origin Hub</option>';

        destinationSelect.innerHTML =
            '<option value="">Select Destination Hub</option>';

        if (!Array.isArray(hubs) || hubs.length === 0) {
            showShipmentMessage("No active hubs are currently available.", true);
            return;
        }

        hubs.filter(hub => hub.active).forEach(hub => {

            const optionText = `${hub.hubName} - ${hub.city}`;

            const originOption = document.createElement("option");
            originOption.value = hub.id;
            originOption.textContent = optionText;

            originSelect.appendChild(originOption);

            const destinationOption = document.createElement("option");
            destinationOption.value = hub.id;
            destinationOption.textContent = optionText;

            destinationSelect.appendChild(destinationOption);

        });

    } catch (error) {

        console.error("Error loading hubs:", error);

        showShipmentMessage(
            "Unable to load hubs. Please try again.",
            true
        );

    }
}


// Format shipment status
function formatShipmentStatus(status) {

    if (!status) {
        return "-";
    }

    return status
        .replaceAll("_", " ")
        .toLowerCase()
        .replace(/\b\w/g, character => character.toUpperCase());

}

function openBookingForm() {
    const bookingSection = document.getElementById("bookingSection");

    if (bookingSection) {
        bookingSection.style.display = "block";
    }
}

function closeBookingForm() {
    const bookingSection = document.getElementById("bookingSection");

    if (bookingSection) {
        bookingSection.style.display = "none";
    }
}
