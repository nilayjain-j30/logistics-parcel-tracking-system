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

    // Only ADMIN can manage hubs
    const hubFormCard = document.getElementById("hubFormCard");
    const addHubButton = document.getElementById("addHubButton");

    if (role !== "ADMIN") {

        if (hubFormCard) {
            hubFormCard.style.display = "none";
        }

        if (addHubButton) {
            addHubButton.style.display = "none";
        }
    }

    // Connect form submission to saveHub()
    const hubForm = document.getElementById("hubForm");

    if (hubForm) {
        hubForm.addEventListener("submit", saveHub);
    }

    loadHubs();

});


// Display messages on the page
function showHubMessage(message, isError = false) {

    const messageElement = document.getElementById("hubMessage");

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


// Load all hubs
async function loadHubs() {

    const tableBody = document.getElementById("hubTableBody");

    if (!tableBody) {
        console.error("Hub table body not found.");
        return;
    }

    tableBody.innerHTML = `
        <tr>
            <td colspan="6">Loading hubs...</td>
        </tr>
    `;

    try {

        const hubs = await apiRequest("/hubs");

        tableBody.innerHTML = "";

        if (!Array.isArray(hubs) || hubs.length === 0) {

            tableBody.innerHTML = `
                <tr>
                    <td colspan="6">No hubs found.</td>
                </tr>
            `;

            return;
        }

        hubs.forEach(hub => {

            const row = document.createElement("tr");

            const values = [
                hub.hubName,
                hub.hubCode,
                hub.city,
                hub.state,
                hub.active ? "Active" : "Inactive"
            ];

            values.forEach(value => {

                const cell = document.createElement("td");
                cell.textContent = value ?? "-";

                row.appendChild(cell);

            });

            const actionCell = document.createElement("td");

            if (getUserRole() === "ADMIN") {

                if (hub.active) {

                    const editButton = document.createElement("button");

                    editButton.textContent = "Edit";
                    editButton.type = "button";
                    editButton.addEventListener("click", () => editHub(hub.id));

                    const deactivateButton = document.createElement("button");

                    deactivateButton.textContent = "Deactivate";
                    deactivateButton.type = "button";

                    deactivateButton.addEventListener(
                        "click",
                        () => deactivateHub(hub.id)
                    );

                    actionCell.append(editButton, deactivateButton);

                } else {

                    actionCell.textContent = "Inactive";

                }

            } else {

                actionCell.textContent = "View only";

            }

            row.appendChild(actionCell);
            tableBody.appendChild(row);

        });

    } catch (error) {

        console.error("Error loading hubs:", error);

        tableBody.innerHTML = `
            <tr>
                <td colspan="6">Unable to load hubs. Please try again.</td>
            </tr>
        `;

    }
}


// Create or update a hub
async function saveHub(event) {

    event.preventDefault();

    if (getUserRole() !== "ADMIN") {
        showHubMessage("Only ADMIN can manage hubs.", true);
        return;
    }

    const hubId = document.getElementById("hubId").value;

    const hubData = {
        hubName: document.getElementById("hubName").value.trim(),
        hubCode: document.getElementById("hubCode").value.trim(),
        address: document.getElementById("address").value.trim(),
        city: document.getElementById("city").value.trim(),
        state: document.getElementById("state").value.trim()
    };

    try {

        if (hubId) {

            await apiRequest(`/hubs/${hubId}`, {
                method: "PUT",
                body: JSON.stringify(hubData)
            });

            showHubMessage("Hub updated successfully.");

        } else {

            await apiRequest("/hubs", {
                method: "POST",
                body: JSON.stringify(hubData)
            });

            showHubMessage("Hub created successfully.");

        }

        resetHubForm();
        closeHubForm();
        await loadHubs();

    } catch (error) {

        console.error("Error saving hub:", error);
        showHubMessage(error.message || "Unable to save hub.", true);

    }
}


// Edit an existing hub
async function editHub(id) {

    if (getUserRole() !== "ADMIN") {
        showHubMessage("Only ADMIN can edit hubs.", true);
        return;
    }

    try {

        const hub = await apiRequest(`/hubs/${id}`);

        document.getElementById("hubId").value = hub.id;
        document.getElementById("hubName").value = hub.hubName;
        document.getElementById("hubCode").value = hub.hubCode;
        document.getElementById("address").value = hub.address;
        document.getElementById("city").value = hub.city;
        document.getElementById("state").value = hub.state;

        const formCard = document.getElementById("hubFormCard");

        if (formCard) {
            formCard.style.display = "block";
            formCard.scrollIntoView({ behavior: "smooth" });
        }

        const formTitle = document.getElementById("formTitle");

        if (formTitle) {
            formTitle.textContent = "Edit Hub";
        }

    } catch (error) {

        console.error("Error loading hub:", error);
        showHubMessage(error.message || "Unable to load hub details.", true);

    }
}


// Deactivate a hub
async function deactivateHub(id) {

    if (getUserRole() !== "ADMIN") {
        showHubMessage("Only ADMIN can deactivate hubs.", true);
        return;
    }

    if (!confirm("Are you sure you want to deactivate this hub?")) {
        return;
    }

    try {

        await apiRequest(`/hubs/${id}/deactivate`, {
            method: "PATCH"
        });

        showHubMessage("Hub deactivated successfully.");

        await loadHubs();

    } catch (error) {

        console.error("Error deactivating hub:", error);
        showHubMessage(error.message || "Unable to deactivate hub.", true);

    }
}


// Reset hub form
function resetHubForm() {

    const hubForm = document.getElementById("hubForm");

    if (hubForm) {
        hubForm.reset();
    }

    const hubId = document.getElementById("hubId");

    if (hubId) {
        hubId.value = "";
    }

    const formTitle = document.getElementById("formTitle");

    if (formTitle) {
        formTitle.textContent = "Add New Hub";
    }

}


// Open hub form
function openHubForm() {

    if (getUserRole() !== "ADMIN") {
        return;
    }

    resetHubForm();

    const formCard = document.getElementById("hubFormCard");

    if (formCard) {
        formCard.style.display = "block";
        formCard.scrollIntoView({ behavior: "smooth" });
    }

}


// Close hub form
function closeHubForm() {

    resetHubForm();

    const formCard = document.getElementById("hubFormCard");

    if (formCard) {
        formCard.style.display = "none";
    }

}
