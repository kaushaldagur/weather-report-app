const API = "http://localhost:8080/api";
const token = sessionStorage.getItem("auth");
const username = sessionStorage.getItem("username") || "";

if (!token) {
  window.location.href = "login.html";
}

const authHeaders = { "Authorization": "Basic " + token };

document.getElementById("meta").textContent =
  "User: " + username + " | Generated: " + new Date().toLocaleString();

(async function () {
  try {
    const res = await fetch(API + "/history", { headers: authHeaders });
    if (!res.ok) { document.getElementById("meta").textContent = "Please log in again."; return; }
    const items = await res.json();
    const tbody = document.getElementById("rows");
    items.forEach(h => {
      const tr = document.createElement("tr");
      [h.city, h.country, h.temperature, h.feelsLike, h.humidity, h.pressure,
       h.windSpeed, h.description, new Date(h.searchedAt).toLocaleString()].forEach(v => {
        const td = document.createElement("td");
        td.textContent = v;
        tr.appendChild(td);
      });
      tbody.appendChild(tr);
    });
  } catch (e) {
    document.getElementById("meta").textContent = "Cannot reach the server.";
  }
})();

document.getElementById("dl-pdf").addEventListener("click", () => {
  html2pdf().set({
    margin: 10,
    filename: "weather-report.pdf",
    jsPDF: { unit: "mm", format: "a4", orientation: "landscape" }
  }).from(document.getElementById("report-area")).save();
});

document.getElementById("dl-csv").addEventListener("click", async () => {
  try {
    const res = await fetch(API + "/export/csv", { headers: authHeaders });
    if (!res.ok) { alert("CSV export failed. Is the backend restarted?"); return; }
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
