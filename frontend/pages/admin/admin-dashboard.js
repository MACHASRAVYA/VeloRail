
// ========================================
// VELORAIL ADMIN DASHBOARD
// ========================================

const API_BASE_URL = "https://velorail-backend.onrender.com/api";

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

// ========================================
// API REQUEST
// ========================================

async function apiRequest(endpoint) {
    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        method: "GET",
        headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json"
        }
    });

    const responseText = await response.text();

    let data;
    try {
        data = responseText ? JSON.parse(responseText) : {};
    } catch {
        data = responseText;
    }

    if (!response.ok) {
        throw new Error(
            typeof data === "string"
                ? data
                : data.message || `HTTP ${response.status}`
        );
    }

    return data;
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

        // Main statistics
        document.getElementById("totalTrains").textContent =
            trainList.length;

        document.getElementById("totalBookings").textContent =
            bookingList.length;

        document.getElementById("totalUsers").textContent =
            userList.length;

        // Booking statistics
        const pendingCount = bookingList.filter(booking =>
            String(booking.bookingStatus).toUpperCase() === "WAITING"
        ).length;

        document.getElementById("pendingBookings").textContent =
            pendingCount;

        // Passenger account statistics
        const activeCount = userList.filter(user =>
            user.enabled === true
        ).length;

        const inactiveCount = userList.length - activeCount;

        const activeElement = document.getElementById("activeUsers");
        const inactiveElement = document.getElementById("inactiveUsers");

        if (activeElement) activeElement.textContent = activeCount;
        if (inactiveElement) inactiveElement.textContent = inactiveCount;

        // Recent bookings
        displayBookings(bookingList);

    } catch (error) {
        console.error("Dashboard loading error:", error);

        ["totalTrains", "totalBookings", "totalUsers", "pendingBookings",
         "activeUsers", "inactiveUsers"].forEach(id => {
            const element = document.getElementById(id);
            if (element) element.textContent = "--";
        });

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

    const recentBookings = [...bookings]
        .sort((a, b) =>
            new Date(b.bookingDate || 0) - new Date(a.bookingDate || 0)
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
