
// ========================================
// VELORAIL ADMIN DASHBOARD
// ========================================

// Admin authentication
const token = localStorage.getItem("token");
const userRole = localStorage.getItem("userRole");

if (!token || userRole !== "ADMIN") {
    window.location.href = "admin-login.html";
}

// Display admin name
const adminName = localStorage.getItem("userName");

if (adminName) {
    document.getElementById("adminName").textContent = adminName;
}

// Escape HTML values
function escapeHTML(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

// ========================================
// LOAD DASHBOARD DATA
// ========================================

async function loadDashboard() {
    const table = document.getElementById("recentBookings");

    try {
        const [bookings, trains, users] = await Promise.all([
            apiRequest("/bookings/admin/all"),
            apiRequest("/trains"),
            apiRequest("/users/admin/all")
        ]);

        const bookingList = Array.isArray(bookings) ? bookings : [];
        const trainList = Array.isArray(trains) ? trains : [];
        const userList = Array.isArray(users) ? users : [];

        // Dashboard statistics
        document.getElementById("totalTrains").textContent =
            trainList.length;

        document.getElementById("totalBookings").textContent =
            bookingList.length;

        document.getElementById("totalUsers").textContent =
            userList.length;

        // Count waiting bookings
        const pendingCount = bookingList.filter(booking =>
            String(booking.bookingStatus).toUpperCase() === "WAITING"
        ).length;

        document.getElementById("pendingBookings").textContent =
            pendingCount;

        // Display recent bookings
        displayBookings(bookingList);

    } catch (error) {
        console.error("Dashboard loading error:", error);

        document.getElementById("totalTrains").textContent = "--";
        document.getElementById("totalBookings").textContent = "--";
        document.getElementById("totalUsers").textContent = "--";
        document.getElementById("pendingBookings").textContent = "--";

        table.innerHTML = `
            <tr>
                <td colspan="5">
                    Unable to load dashboard data:
                    ${escapeHTML(error.message)}
                </td>
            </tr>
        `;
    }
}

// ========================================
// DISPLAY RECENT BOOKINGS
// ========================================

function displayBookings(bookings) {
    const table = document.getElementById("recentBookings");

    if (!bookings || bookings.length === 0) {
        table.innerHTML = `
            <tr>
                <td colspan="5">No bookings found.</td>
            </tr>
        `;
        return;
    }

    // Sort bookings by latest date
    const recentBookings = [...bookings]
        .sort((a, b) =>
            new Date(b.bookingDate) - new Date(a.bookingDate)
        )
        .slice(0, 5);

    table.innerHTML = recentBookings.map(booking => `
        <tr>
            <td>${escapeHTML(booking.bookingId)}</td>
            <td>${escapeHTML(booking.passengerName)}</td>
            <td>
                ${escapeHTML(booking.trainName)}
                (${escapeHTML(booking.trainNumber)})
            </td>
            <td>${escapeHTML(booking.bookingDate || "N/A")}</td>
            <td>
                <span class="status">
                    ${escapeHTML(booking.bookingStatus)}
                </span>
            </td>
        </tr>
    `).join("");
}

// ========================================
// NAVIGATION
// ========================================

function viewAllBookings() {
    window.location.href = "booking-management.html";
}

function goToTrainManagement() {
    window.location.href = "train-management.html";
}

function goToScheduleManagement() {
    window.location.href = "schedule-management.html";
}

// ========================================
// LOGOUT
// ========================================

function logoutAdmin() {
    localStorage.removeItem("token");
    localStorage.removeItem("userId");
    localStorage.removeItem("userName");
    localStorage.removeItem("userEmail");
    localStorage.removeItem("userRole");

    window.location.href = "admin-login.html";
}

// ========================================
// INITIALIZE
// ========================================

if (token && userRole === "ADMIN") {
    loadDashboard();
}
