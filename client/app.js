const $ = (id) => document.getElementById(id);

function baseUrl() {
  return $("baseUrl").value.replace(/\/$/, "");
}

function setStatus(msg, isError = false) {
  const el = $("status");
  el.innerHTML = isError ? `<span class="err">Error:</span> ${msg}` : `<span class="ok">OK:</span> ${msg}`;
}

async function callApi(path, outEl) {
  const url = baseUrl() + path;

  try {
    const resp = await fetch(url, { method: "GET" });
    const contentType = resp.headers.get("content-type") || "";

    let body;
    if (contentType.includes("application/json")) {
      body = await resp.json();
    } else {
      body = await resp.text();
    }

    outEl.textContent = JSON.stringify(
      { request: { method: "GET", url }, response: { status: resp.status, body } },
      null,
      2
    );

    if (!resp.ok) {
      setStatus(`${resp.status} calling ${path}`, true);
      return;
    }
    setStatus(`${resp.status} calling ${path}`);
  } catch (e) {
    outEl.textContent = JSON.stringify(
      { request: { method: "GET", url }, error: String(e) },
      null,
      2
    );
    setStatus(String(e), true);
  }
}

const handlers = {
  health: () => callApi("/health", $("outTrackers")),
  getTrackers: () => callApi("/trackers", $("outTrackers")),
  getTrackerById: () => {
    const id = Number($("trackerId").value);
    if (!id) return setStatus("Enter a trackerId first.", true);
    return callApi(`/trackers/${id}`, $("outTrackers"));
  },

  getAllLogs: () => callApi("/logs", $("outLogs")),
  getLogById: () => {
    const id = Number($("logId").value);
    if (!id) return setStatus("Enter a dailyLogId first.", true);
    return callApi(`/logs/${id}`, $("outLogs"));
  },
  getLogsByTracker: () => {
    const trackerId = Number($("trackerIdForLogs").value);
    if (!trackerId) return setStatus("Enter a trackerId first.", true);
    return callApi(`/trackers/${trackerId}/logs`, $("outLogs"));
  },

  getAllSessions: () => callApi("/sessions", $("outSessions")),
  getSessionById: () => {
    const id = Number($("sessionId").value);
    if (!id) return setStatus("Enter a sessionId first.", true);
    return callApi(`/sessions/${id}`, $("outSessions"));
  },
  getSessionsByLog: () => {
    const logId = Number($("logIdForSessions").value);
    if (!logId) return setStatus("Enter a dailyLogId first.", true);
    return callApi(`/logs/${logId}/sessions`, $("outSessions"));
  }
};

document.querySelectorAll("button[data-call]").forEach((btn) => {
  btn.addEventListener("click", () => handlers[btn.dataset.call]());
});

$("healthBtn").addEventListener("click", () => handlers.health());

// Try a quick health check on load.
handlers.health();
