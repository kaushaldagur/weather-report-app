const API = "http://localhost:8080/api";
const token = sessionStorage.getItem("auth");

if (!token) {
  window.location.href = "login.html";
}

const headers = { "Authorization": "Basic " + token };
const message = document.getElementById("message");
const result = document.getElementById("result");
const historyList = document.getElementById("history");

document.getElementById("user").textContent = sessionStorage.getItem("username") || "";

document.getElementById("logout").addEventListener("click", () => {
  sessionStorage.clear();
  window.location.href = "login.html";
});

function showResult(w) {
  result.innerHTML =
    "<h2>" + w.city + ", " + w.country + "</h2>" +
    '<div class="temp">' + w.temperature + "&deg;C</div>" +
    "<p>" + w.description + "</p>" +
    "<p>Feels like: " + w.feelsLike + "&deg;C</p>" +
    "<p>Humidity: " + w.humidity + "%</p>" +
    "<p>Pressure: " + w.pressure + " hPa</p>" +
    "<p>Wind: " + w.windSpeed + " m/s</p>";
  result.classList.remove("hidden");
}

async function loadHistory() {
  try {
    const res = await fetch(API + "/history", { headers });
    if (res.status === 401) { sessionStorage.clear(); window.location.href = "login.html"; return; }
    const items = await res.json();
    historyList.innerHTML = "";
    items.forEach(h => {
      const li = document.createElement("li");
      li.textContent = h.city + ", " + h.country + " - " + h.temperature + "°C, " +
        h.description + " (" + new Date(h.searchedAt).toLocaleString() + ")";
      historyList.appendChild(li);
    });
  } catch (e) {
    historyList.innerHTML = "<li>Could not load history.</li>";
  }
}

document.getElementById("search-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const city = document.getElementById("city").value.trim();
  message.textContent = "Loading...";
  message.className = "";
  result.classList.add("hidden");
  try {
    const res = await fetch(API + "/weather?city=" + encodeURIComponent(city), { headers });
    const data = await res.json();
    if (res.ok) {
      message.textContent = "";
      showResult(data);
      loadHistory();
    } else {
      message.textContent = data.error || "Something went wrong.";
      message.className = "error";
    }
  } catch (err) {
    message.textContent = "Cannot reach the server. Is the backend running?";
    message.className = "error";
  }
});

loadHistory();

document.getElementById("export-csv").addEventListener("click", async () => {
  try {
    const res = await fetch(API + "/export/csv", { headers });
    if (!res.ok) { alert("Export failed."); return; }
    const blob = await res.blob();
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = "weather-report.csv";
    a.click();
    URL.revokeObjectURL(url);
  } catch (e) {
    alert("Cannot reach the server.");
  }
});

document.getElementById("view-report").addEventListener("click", () => {
  window.open("report.html", "_blank");
});
