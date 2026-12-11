
document.addEventListener("DOMContentLoaded", () => {

    const registerForm = document.getElementById("registerForm");
    const registerMessage = document.getElementById("registerMessage");

    registerForm.addEventListener("submit", async (event) => {

        event.preventDefault();

        const name = document.getElementById("name").value.trim();
        const email = document.getElementById("email").value.trim();
        const mobile = document.getElementById("mobile").value.trim();
        const password = document.getElementById("password").value;
        const confirmPassword =
            document.getElementById("confirmPassword").value;

        if (!name || !email || !mobile || !password) {
            registerMessage.textContent = "Please fill all fields.";
            return;
        }

        if (!/^[0-9]{10}$/.test(mobile)) {
            registerMessage.textContent =
                "Mobile number must contain exactly 10 digits.";
            return;
        }

        if (password.length < 8) {
            registerMessage.textContent =
                "Password must contain at least 8 characters.";
            return;
        }

        if (password !== confirmPassword) {
            registerMessage.textContent =
                "Passwords do not match.";
            return;
        }

        try {

            const result = await apiRequest("/auth/register", {
                method: "POST",
                body: JSON.stringify({
                    name,
                    email,
                    mobile,
                    password
                })
            });

            registerMessage.textContent =
                "Registration successful! Please login.";

            registerForm.reset();

            setTimeout(() => {
                window.location.href = "/pages/login.html";
            }, 1500);

        } catch (error) {

            registerMessage.textContent = error.message;
        }
    });
});