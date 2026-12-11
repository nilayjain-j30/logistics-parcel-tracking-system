
document.addEventListener("DOMContentLoaded", () => {

    protectPage();
    applyRoleBasedNavigation();

    if (!isLoggedIn()) {
        return;
    }

    if (getUserRole() !== "ADMIN") {
        window.location.href = "/pages/shipments.html";
        return;
    }

    displayCurrentDate();

    // Filter buttons
    const filterButtons = document.querySelectorAll("[data-role]");

    filterButtons.forEach(button => {
        button.addEventListener("click", () => {

            filterButtons.forEach(item =>
                item.classList.remove("active")
            );

            button.classList.add("active");

            const selectedRole = button.dataset.role;
            loadUsers(selectedRole);
        });
    });

    loadUsers();
});


// Store all users received from backend
let allUsers = [];


// Load users from backend
async function loadUsers(role = "ALL") {

    const tableBody = document.getElementById("userTableBody");
    const message = document.getElementById("userMessage");

    tableBody.innerHTML = `
        <tr>
            <td colspan="7">Loading users...</td>
        </tr>
    `;

    message.textContent = "";

    try {

        const users = await apiRequest("/users");

        allUsers = Array.isArray(users) ? users : [];

        updateUserStatistics();

        const filteredUsers = role === "ALL"
            ? allUsers
            : allUsers.filter(user => user.role === role);

        displayUsers(filteredUsers);

    } catch (error) {

        console.error("Error loading users:", error);

        tableBody.innerHTML = `
            <tr>
                <td colspan="7">Unable to load users.</td>
            </tr>
        `;

        showUserMessage(error.message || "Failed to load users.", true);
    }
}


// Update statistics
function updateUserStatistics() {

    document.getElementById("totalUsers").textContent =
        allUsers.length;

    document.getElementById("totalCustomers").textContent =
        allUsers.filter(user => user.role === "CUSTOMER").length;

    document.getElementById("totalStaff").textContent =
        allUsers.filter(user => user.role === "STAFF").length;

    document.getElementById("totalAdmins").textContent =
        allUsers.filter(user => user.role === "ADMIN").length;
}


// Display users in table
function displayUsers(users) {

    const tableBody = document.getElementById("userTableBody");

    tableBody.innerHTML = "";

    if (users.length === 0) {

        tableBody.innerHTML = `
            <tr>
                <td colspan="7">No users found.</td>
            </tr>
        `;

        return;
    }

    users.forEach(user => {

        const row = document.createElement("tr");

        const statusText = user.active ? "Active" : "Inactive";

        let actionButton = "";

        if (user.role === "CUSTOMER") {

            actionButton = `
                <button class="secondary-btn"
                        type="button"
                        onclick="updateUserRole(${user.id}, 'STAFF')">
                    Promote to Staff
                </button>
            `;

        } else if (user.role === "STAFF") {

            actionButton = `
                <button class="secondary-btn"
                        type="button"
                        onclick="updateUserRole(${user.id}, 'CUSTOMER')">
                    Change to Customer
                </button>
            `;
        }

        const statusButton = user.active
            ? `<button class="secondary-btn"
                       type="button"
                       onclick="toggleUserStatus(${user.id}, false)">
                   Deactivate
               </button>`
            : `<button class="secondary-btn"
                       type="button"
                       onclick="toggleUserStatus(${user.id}, true)">
                   Activate
               </button>`;

        row.innerHTML = `
            <td>${user.id}</td>
            <td>${escapeHTML(user.name)}</td>
            <td>${escapeHTML(user.email)}</td>
            <td>${escapeHTML(user.mobile || "-")}</td>
            <td>${user.role}</td>
            <td>${statusText}</td>
            <td>
                ${actionButton}
                ${statusButton}
            </td>
        `;

        tableBody.appendChild(row);
    });
}


// Promote or change user role
async function updateUserRole(userId, newRole) {

    const confirmed = confirm(
        `Are you sure you want to change this user's role to ${newRole}?`
    );

    if (!confirmed) {
        return;
    }

    try {

        await apiRequest(`/users/${userId}/role`, {
            method: "PATCH",
            body: JSON.stringify({
                role: newRole
            })
        });

        showUserMessage("User role updated successfully.", false);

        loadUsers(getSelectedRole());

    } catch (error) {

        console.error("Error updating user role:", error);

        showUserMessage(
            error.message || "Unable to update user role.",
            true
        );
    }
}


// Activate or deactivate user
async function toggleUserStatus(userId, activate) {

    const action = activate ? "activate" : "deactivate";

    const confirmed = confirm(
        `Are you sure you want to ${action} this user?`
    );

    if (!confirmed) {
        return;
    }

    try {

        await apiRequest(`/users/${userId}/${action}`, {
            method: "PATCH"
        });

        showUserMessage(
            `User ${action}d successfully.`,
            false
        );

        loadUsers(getSelectedRole());

    } catch (error) {

        console.error("Error changing user status:", error);

        showUserMessage(
            error.message || `Unable to ${action} user.`,
            true
        );
    }
}


// Get currently selected role filter
function getSelectedRole() {

    const activeButton = document.querySelector(
        ".delivery-tab.active[data-role]"
    );

    return activeButton ? activeButton.dataset.role : "ALL";
}


// Display messages
function showUserMessage(message, isError) {

    const messageElement = document.getElementById("userMessage");

    messageElement.textContent = message;

    messageElement.style.color = isError
        ? "#dc2626"
        : "#16a34a";
}


// Escape HTML to prevent HTML injection
function escapeHTML(value) {

    return String(value ?? "").replace(/[&<>"']/g, character => {

        const entities = {
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        };

        return entities[character];
    });
}
