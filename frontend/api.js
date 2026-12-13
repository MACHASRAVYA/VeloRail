
/* =================================
   VELORAIL API CONFIGURATION
================================= */

const API_BASE_URL = "https://velorail-backend.onrender.com/api";

// Reusable API request function
async function apiRequest(endpoint, options = {}) {
    try {
        const token = localStorage.getItem("token");

        const response = await fetch(`${API_BASE_URL}${endpoint}`, {
            ...options,
            headers: {
                "Content-Type": "application/json",
                ...(token ? { Authorization: `Bearer ${token}` } : {}),
                ...options.headers
            }
        });

        const data = await response.json().catch(() => null);

        if (!response.ok) {
            throw new Error(
                data?.message || `Request failed: ${response.status}`
            );
        }

        return data;

    } catch (error) {
        console.error("API Error:", error.message);
        throw error;
    }
}

// GET request
async function apiGet(endpoint) {
    return apiRequest(endpoint, {
        method: "GET"
    });
}

// POST request
async function apiPost(endpoint, body) {
    return apiRequest(endpoint, {
        method: "POST",
        body: JSON.stringify(body)
    });
}

// PUT request
async function apiPut(endpoint, body) {
    return apiRequest(endpoint, {
        method: "PUT",
        body: JSON.stringify(body)
    });
}

// DELETE request
async function apiDelete(endpoint) {
    return apiRequest(endpoint, {
        method: "DELETE"
    });
}
