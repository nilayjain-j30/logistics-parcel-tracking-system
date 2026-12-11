
document.addEventListener("DOMContentLoaded", () => {

    const loginForm = document.getElementById("loginForm");
    const loginMessage = document.getElementById("loginMessage");

    const togglePassword =
        document.getElementById("togglePassword");

    const passwordInput =
        document.getElementById("password");

    if (togglePassword && passwordInput) {

        togglePassword.addEventListener("click", () => {

            passwordInput.type =
                passwordInput.type === "password"
                    ? "text"
                    : "password";
        });
    }

    loginForm.addEventListener("submit", async (event) => {

        event.preventDefault();

        const email =
            document.getElementById("email").value.trim();

        const password = passwordInput.value;

        if (!email || !password) {
            loginMessage.textContent =
                "Please enter email and password.";
            return;
        }

        try {

            const result = await apiRequest("/auth/login", {
                method: "POST",
                body: JSON.stringify({
                    email,
                    password
                })
            });

            saveLoginData(result);

            loginMessage.textContent = "Login successful!";

            setTimeout(() => {
                redirectByRole();
            }, 500);

        } catch (error) {

            loginMessage.textContent = error.message;
        }
    });
});