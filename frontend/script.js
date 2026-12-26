const API_BASE = "http://localhost:8081/api/auth";
const message = document.getElementById("message");

function showMessage(text, isError = false) {
    message.textContent = text;
    message.style.color = isError ? "#b42318" : "#167044";
}

async function postJson(path, body) {
    const response = await fetch(`${API_BASE}${path}`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
    });

    const data = await response.json();
    if (!response.ok || !data.success) {
        throw new Error(data.message || "Request failed.");
    }
    return data;
}

document.getElementById("register-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
        const data = await postJson("/register", {
            name: document.getElementById("register-name").value,
            email: document.getElementById("register-email").value,
            password: document.getElementById("register-password").value
        });
        showMessage(data.message);
    } catch (error) {
        showMessage(error.message, true);
    }
});

document.getElementById("login-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    const email = document.getElementById("login-email").value;
    try {
        const data = await postJson("/login", {
            email,
            password: document.getElementById("login-password").value
        });
        document.getElementById("otp-email").value = email;
        showMessage(data.message);
    } catch (error) {
        showMessage(error.message, true);
    }
});

document.getElementById("otp-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
        const data = await postJson("/verify-otp", {
            email: document.getElementById("otp-email").value,
            otp: document.getElementById("otp-code").value
        });
        // Demo only: session token is kept in memory, not localStorage.
        // A real application should use secure, HttpOnly, SameSite cookies.
        window.demoSessionToken = data.sessionToken;
        showMessage(`${data.message} Demo session token received.`);
    } catch (error) {
        showMessage(error.message, true);
    }
});
