const API = "http://localhost:8080/api";

const loginForm = document.getElementById("login-form");
const registerForm = document.getElementById("register-form");
const tabLogin = document.getElementById("tab-login");
const tabRegister = document.getElementById("tab-register");
const message = document.getElementById("message");

function show(text, type) {
  message.textContent = text;
  message.className = type;
}

tabLogin.addEventListener("click", () => {
  loginForm.classList.remove("hidden");
  registerForm.classList.add("hidden");
  tabLogin.classList.add("active");
  tabRegister.classList.remove("active");
  show("", "");
});

tabRegister.addEventListener("click", () => {
  registerForm.classList.remove("hidden");
  loginForm.classList.add("hidden");
  tabRegister.classList.add("active");
  tabLogin.classList.remove("active");
  show("", "");
});

registerForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  const body = {
    username: document.getElementById("reg-username").value.trim(),
    email: document.getElementById("reg-email").value.trim(),
    password: document.getElementById("reg-password").value
  };
  try {
    const res = await fetch(API + "/auth/register", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body)
    });
    const data = await res.json().catch(() => ({}));
    if (res.ok) {
      show("Registered! You can log in now.", "success");
      tabLogin.click();
      show("Registered! You can log in now.", "success");
    } else {
      show(data.error || "Registration failed. Check your details.", "error");
    }
  } catch (err) {
    show("Cannot reach the server. Is the backend running?", "error");
  }
});

loginForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  const username = document.getElementById("login-username").value.trim();
  const password = document.getElementById("login-password").value;
  const token = btoa(username + ":" + password);
  try {
    const res = await fetch(API + "/me", {
      headers: { "Authorization": "Basic " + token }
    });
    if (res.ok) {
      sessionStorage.setItem("auth", token);
      sessionStorage.setItem("username", username);
      window.location.href = "index.html";
    } else {
      show("Wrong username or password.", "error");
    }
  } catch (err) {
    show("Cannot reach the server. Is the backend running?", "error");
  }
});
