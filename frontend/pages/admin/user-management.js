
const defaultUsers = [
    {
        id: "USR1001",
        name: "Arun Kumar",
        email: "arun@gmail.com",
        phone: "9876543210",
        status: "ACTIVE"
    },
    {
        id: "USR1002",
        name: "Priya Sharma",
        email: "priya@gmail.com",
        phone: "9876543211",
        status: "ACTIVE"
    },
    {
        id: "USR1003",
        name: "Rahul Kumar",
        email: "rahul@gmail.com",
        phone: "9876543212",
        status: "INACTIVE"
    },
    {
        id: "USR1004",
        name: "Sneha R",
        email: "sneha@gmail.com",
        phone: "9876543213",
        status: "ACTIVE"
    }
];

let users;

try {
    const savedUsers = JSON.parse(
        localStorage.getItem("adminUsers")
    );

    users = Array.isArray(savedUsers) ? savedUsers : defaultUsers;
} catch {
    users = defaultUsers;
}

const tableBody = document.getElementById("userTableBody");
const searchInput = document.getElementById("searchUser");

function saveUsers() {
    localStorage.setItem("adminUsers", JSON.stringify(users));
}

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[char]);
}

function displayUsers() {

    const total = users.length;
    const active = users.filter(user =>
        user.status === "ACTIVE"
    ).length;

    const inactive = total - active;

    document.getElementById("totalUsers").textContent = total;
    document.getElementById("activeUsers").textContent = active;
    document.getElementById("inactiveUsers").textContent = inactive;

    const keyword = searchInput.value.trim().toLowerCase();

    const filteredUsers = users.filter(user =>
        user.id.toLowerCase().includes(keyword) ||
        user.name.toLowerCase().includes(keyword) ||
        user.email.toLowerCase().includes(keyword)
    );

    tableBody.innerHTML = "";

    if (filteredUsers.length === 0) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="6" class="empty-message">
                    No users found.
                </td>
            </tr>
        `;
        return;
    }

    filteredUsers.forEach(user => {
        const index = users.indexOf(user);

        const statusClass = user.status === "ACTIVE"
            ? "active-status"
            : "inactive-status";

        const buttonClass = user.status === "ACTIVE"
            ? "deactivate-btn"
            : "activate-btn";

        const buttonText = user.status === "ACTIVE"
            ? "Deactivate"
            : "Activate";

        tableBody.innerHTML += `
            <tr>
                <td>${escapeHTML(user.id)}</td>
                <td>${escapeHTML(user.name)}</td>
                <td>${escapeHTML(user.email)}</td>
                <td>${escapeHTML(user.phone)}</td>

                <td>
                    <span class="status ${statusClass}">
                        ${escapeHTML(user.status)}
                    </span>
                </td>

                <td>
                    <button
                        class="action-btn ${buttonClass}"
                        data-index="${index}">
                        ${buttonText}
                    </button>
                </td>
            </tr>
        `;
    });
}

tableBody.addEventListener("click", function(event) {

    const button = event.target.closest(".action-btn");

    if (!button) return;

    const index = Number(button.dataset.index);
    const user = users[index];

    if (!user) return;

    user.status = user.status === "ACTIVE"
        ? "INACTIVE"
        : "ACTIVE";

    saveUsers();
    displayUsers();

    document.getElementById("userMessage").textContent =
        `${user.name}'s account status updated to ${user.status}.`;
});

searchInput.addEventListener("input", displayUsers);

displayUsers();
