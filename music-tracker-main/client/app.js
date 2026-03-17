const $ = (id) => document.getElementById(id);

const state = {
  trackers: [],
  logs: [],
  sessions: [],
  selectedTracker: null,
  selectedLog: null,
  selectedSession: null
};

function apiBaseUrl() {
  return $("baseUrl").value.trim().replace(/\/$/, "");
}

function setStatus(message, isError = false) {
  const el = $("status");
  el.className = `status show ${isError ? "err" : "ok"}`;
  el.textContent = message;
}

function clearStatus() {
  const el = $("status");
  el.className = "status";
  el.textContent = "";
}

async function request(path, options = {}) {
  const response = await fetch(apiBaseUrl() + path, {
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    ...options
  });

  const contentType = response.headers.get("content-type") || "";
  const body = contentType.includes("application/json")
    ? await response.json()
    : await response.text();

  if (!response.ok) {
    const message = typeof body === "string" && body.trim() ? body : `Request failed with status ${response.status}`;
    throw new Error(message);
  }

  return body;
}

function escapeHtml(value) {
  return String(value ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#39;");
}

function formatDate(dateText) {
  if (!dateText) return "—";
  const date = new Date(`${dateText}T00:00:00`);
  return Number.isNaN(date.getTime()) ? dateText : date.toLocaleDateString(undefined, {
    year: "numeric",
    month: "long",
    day: "numeric"
  });
}

function formatDateTime(dateTimeText) {
  if (!dateTimeText) return "—";
  const date = new Date(dateTimeText);
  return Number.isNaN(date.getTime()) ? dateTimeText : date.toLocaleString(undefined, {
    year: "numeric",
    month: "short",
    day: "numeric",
    hour: "numeric",
    minute: "2-digit"
  });
}

function toDateTimeLocal(dateTimeText) {
  if (!dateTimeText) return "";
  return String(dateTimeText).slice(0, 16);
}

function fromDateTimeLocal(value) {
  if (!value) return null;
  return value.length === 16 ? `${value}:00` : value;
}

function updateCounts() {
  $("trackerCount").textContent = state.trackers.length;
  $("logCount").textContent = state.logs.length;
  $("sessionCount").textContent = state.sessions.length;
}

function renderTrackers() {
  const container = $("trackersList");
  if (!state.trackers.length) {
    container.innerHTML = `<div class="empty">No trackers found yet. Add one above or check that your backend and database seed data are running.</div>`;
    updateCounts();
    return;
  }

  container.innerHTML = state.trackers.map((tracker) => `
    <div class="item ${state.selectedTracker?.trackerId === tracker.trackerId ? "selected" : ""}">
      <div class="item-title">${escapeHtml(tracker.name || "Unnamed tracker")}</div>
      <div class="small">Tracker ID: ${tracker.trackerId}</div>
      <div class="small">Created: ${formatDateTime(tracker.createdAt)}</div>
      <div class="actions">
        <button onclick="selectTracker(${tracker.trackerId})" class="primary">View daily logs</button>
      </div>
    </div>
  `).join("");

  updateCounts();
}

function renderLogs() {
  const intro = $("logsIntro");
  const tools = $("logsTools");
  const list = $("logsList");

  if (!state.selectedTracker) {
    intro.textContent = "Choose a tracker first. Daily logs summarize one day of listening.";
    tools.hidden = true;
    list.innerHTML = `<div class="empty">No tracker selected yet.</div>`;
    updateCounts();
    return;
  }

  intro.textContent = `Showing daily logs for: ${state.selectedTracker.name}`;
  tools.hidden = false;

  if (!state.logs.length) {
    list.innerHTML = `<div class="empty">This tracker has no daily logs yet. Use the form above to add one.</div>`;
    updateCounts();
    return;
  }

  list.innerHTML = state.logs.map((log) => `
    <div class="item ${state.selectedLog?.dailyLogId === log.dailyLogId ? "selected" : ""}">
      <div class="item-title">${formatDate(log.logDate)}</div>
      <div class="small">Daily log ID: ${log.dailyLogId}</div>
      <div class="small">Total listening time: ${log.totalMinutes ?? 0} minutes</div>
      <div class="small">Top artist: ${escapeHtml(log.topArtist || "Not set")}</div>
      <div class="small">Top genre: ${escapeHtml(log.topGenre || "Not set")}</div>
      <div class="actions">
        <button onclick="selectLog(${log.dailyLogId})" class="primary">View sessions</button>
      </div>
    </div>
  `).join("");

  updateCounts();
}

function renderSessions() {
  const intro = $("sessionsIntro");
  const tools = $("sessionsTools");
  const container = $("sessionsList");

  if (!state.selectedLog) {
    intro.textContent = "Choose a daily log first. Sessions are the individual listening periods inside that log.";
    tools.hidden = true;
    container.innerHTML = `<div class="empty">No daily log selected yet.</div>`;
    updateCounts();
    return;
  }

  intro.textContent = `Showing sessions for ${formatDate(state.selectedLog.logDate)} in tracker ${state.selectedTracker?.name || ""}.`;
  tools.hidden = false;

  if (!state.sessions.length) {
    container.innerHTML = `<div class="empty">This daily log has no sessions yet. Use the form above to add one.</div>`;
    updateCounts();
    return;
  }

  container.innerHTML = `
    <table>
      <thead>
        <tr>
          <th>Artist</th>
          <th>Genre</th>
          <th>Start</th>
          <th>End</th>
          <th>Minutes</th>
          <th>Action</th>
        </tr>
      </thead>
      <tbody>
        ${state.sessions.map((session) => `
          <tr class="${state.selectedSession?.sessionId === session.sessionId ? "selected" : ""}">
            <td>${escapeHtml(session.artist || "—")}</td>
            <td>${escapeHtml(session.genre || "—")}</td>
            <td>${formatDateTime(session.startTime)}</td>
            <td>${formatDateTime(session.endTime)}</td>
            <td>${session.minutes ?? 0}</td>
            <td><button onclick="selectSession(${session.sessionId})">Edit</button></td>
          </tr>
        `).join("")}
      </tbody>
    </table>
  `;

  updateCounts();
}

function syncEditors() {
  const trackerEditor = $("selectedTrackerEditor");
  trackerEditor.hidden = !state.selectedTracker;
  if (state.selectedTracker) {
    $("editTrackerName").value = state.selectedTracker.name || "";
  }

  const logEditor = $("selectedLogEditor");
  logEditor.hidden = !state.selectedLog;
  if (state.selectedLog) {
    $("editLogMinutes").value = state.selectedLog.totalMinutes ?? 0;
    $("editLogDate").value = state.selectedLog.logDate || "";
    $("editLogArtist").value = state.selectedLog.topArtist || "";
    $("editLogGenre").value = state.selectedLog.topGenre || "";
  }

  const sessionEditor = $("selectedSessionEditor");
  sessionEditor.hidden = !state.selectedSession;
  if (state.selectedSession) {
    $("editSessionStart").value = toDateTimeLocal(state.selectedSession.startTime);
    $("editSessionEnd").value = toDateTimeLocal(state.selectedSession.endTime);
    $("editSessionMinutes").value = state.selectedSession.minutes ?? 0;
    $("editSessionArtist").value = state.selectedSession.artist || "";
    $("editSessionGenre").value = state.selectedSession.genre || "";
  }
}

function rerender() {
  renderTrackers();
  renderLogs();
  renderSessions();
  syncEditors();
}

async function checkHealth() {
  try {
    const result = await request("/health");
    setStatus(typeof result === "string" ? result : "Server is running.");
  } catch (error) {
    setStatus(`Could not reach the server: ${error.message}`, true);
  }
}

async function loadTrackers(preserveSelection = true) {
  const previousTrackerId = preserveSelection ? state.selectedTracker?.trackerId : null;
  state.trackers = await request("/trackers");

  state.selectedTracker = previousTrackerId
    ? state.trackers.find((tracker) => tracker.trackerId === previousTrackerId) || null
    : null;

  if (!state.selectedTracker) {
    state.logs = [];
    state.sessions = [];
    state.selectedLog = null;
    state.selectedSession = null;
  }

  rerender();
}

async function selectTracker(trackerId) {
  state.selectedTracker = state.trackers.find((tracker) => tracker.trackerId === trackerId) || null;
  state.selectedLog = null;
  state.selectedSession = null;
  state.sessions = [];
  rerender();

  try {
    state.logs = await request(`/trackers/${trackerId}/logs`);
    setStatus(`Loaded daily logs for tracker “${state.selectedTracker?.name || trackerId}”.`);
  } catch (error) {
    state.logs = [];
    setStatus(`Could not load daily logs: ${error.message}`, true);
  }

  rerender();
}

async function selectLog(logId) {
  state.selectedLog = state.logs.find((log) => log.dailyLogId === logId) || null;
  state.selectedSession = null;
  rerender();

  try {
    state.sessions = await request(`/logs/${logId}/sessions`);
    setStatus(`Loaded listening sessions for ${formatDate(state.selectedLog?.logDate)}.`);
  } catch (error) {
    state.sessions = [];
    setStatus(`Could not load listening sessions: ${error.message}`, true);
  }

  rerender();
}

function selectSession(sessionId) {
  state.selectedSession = state.sessions.find((session) => session.sessionId === sessionId) || null;
  syncEditors();
  renderSessions();
  setStatus(`Editing session ${sessionId}.`);
}
window.selectTracker = selectTracker;
window.selectLog = selectLog;
window.selectSession = selectSession;

async function refreshAll() {
  try {
    clearStatus();
    await checkHealth();
    await loadTrackers(true);
    if (state.selectedTracker) {
      await selectTracker(state.selectedTracker.trackerId);
    }
    if (state.selectedLog) {
      await selectLog(state.selectedLog.dailyLogId);
    }
  } catch (error) {
    setStatus(error.message, true);
  }
}

async function addTracker() {
  const name = $("newTrackerName").value.trim();
  if (!name) {
    setStatus("Please enter a tracker name.", true);
    return;
  }

  try {
    await request("/trackers", {
      method: "POST",
      body: JSON.stringify({ name })
    });
    $("newTrackerName").value = "";
    await loadTrackers(false);
    setStatus(`Tracker “${name}” was added.`);
  } catch (error) {
    setStatus(`Could not add tracker: ${error.message}`, true);
  }
}

async function renameTracker() {
  if (!state.selectedTracker) {
    setStatus("Please choose a tracker first.", true);
    return;
  }

  const name = $("editTrackerName").value.trim();
  if (!name) {
    setStatus("Tracker name cannot be blank.", true);
    return;
  }

  try {
    await request(`/trackers/${state.selectedTracker.trackerId}`, {
      method: "PUT",
      body: JSON.stringify({ name })
    });
    await loadTrackers(true);
    setStatus("Tracker name updated.");
  } catch (error) {
    setStatus(`Could not update tracker: ${error.message}`, true);
  }
}

async function deleteTracker() {
  if (!state.selectedTracker) {
    setStatus("Please choose a tracker first.", true);
    return;
  }

  const trackerName = state.selectedTracker.name;
  if (!window.confirm(`Delete the tracker "${trackerName}"?`)) return;

  try {
    await request(`/trackers/${state.selectedTracker.trackerId}`, { method: "DELETE" });
    state.selectedTracker = null;
    state.selectedLog = null;
    state.selectedSession = null;
    state.logs = [];
    state.sessions = [];
    await loadTrackers(false);
    setStatus(`Tracker “${trackerName}” deleted.`);
  } catch (error) {
    setStatus(`Could not delete tracker: ${error.message}`, true);
  }
}

async function addLog() {
  if (!state.selectedTracker) {
    setStatus("Please choose a tracker first.", true);
    return;
  }

  const payload = {
    trackerId: state.selectedTracker.trackerId,
    logDate: $("newLogDate").value,
    totalMinutes: Number($("newLogMinutes").value || 0),
    topArtist: $("newLogArtist").value.trim(),
    topGenre: $("newLogGenre").value.trim()
  };

  if (!payload.logDate) {
    setStatus("Please choose a date for the daily log.", true);
    return;
  }

  try {
    await request("/logs", {
      method: "POST",
      body: JSON.stringify(payload)
    });
    $("newLogDate").value = "";
    $("newLogMinutes").value = "";
    $("newLogArtist").value = "";
    $("newLogGenre").value = "";
    await selectTracker(state.selectedTracker.trackerId);
    setStatus("Daily log added.");
  } catch (error) {
    setStatus(`Could not add daily log: ${error.message}`, true);
  }
}

async function saveLog() {
  if (!state.selectedLog) {
    setStatus("Please choose a daily log first.", true);
    return;
  }

  const payload = {
    totalMinutes: Number($("editLogMinutes").value || 0),
    topArtist: $("editLogArtist").value.trim(),
    topGenre: $("editLogGenre").value.trim()
  };

  try {
    await request(`/logs/${state.selectedLog.dailyLogId}`, {
      method: "PUT",
      body: JSON.stringify(payload)
    });
    await selectTracker(state.selectedTracker.trackerId);
    if (state.logs.some((log) => log.dailyLogId === state.selectedLog.dailyLogId)) {
      await selectLog(state.selectedLog.dailyLogId);
    }
    setStatus("Daily log updated.");
  } catch (error) {
    setStatus(`Could not update daily log: ${error.message}`, true);
  }
}

async function deleteLog() {
  if (!state.selectedLog) {
    setStatus("Please choose a daily log first.", true);
    return;
  }

  if (!window.confirm(`Delete the daily log for ${formatDate(state.selectedLog.logDate)}?`)) return;

  try {
    await request(`/logs/${state.selectedLog.dailyLogId}`, { method: "DELETE" });
    state.selectedLog = null;
    state.selectedSession = null;
    state.sessions = [];
    await selectTracker(state.selectedTracker.trackerId);
    setStatus("Daily log deleted.");
  } catch (error) {
    setStatus(`Could not delete daily log: ${error.message}`, true);
  }
}

async function addSession() {
  if (!state.selectedLog) {
    setStatus("Please choose a daily log first.", true);
    return;
  }

  const startTime = fromDateTimeLocal($("newSessionStart").value);
  const endTime = fromDateTimeLocal($("newSessionEnd").value);
  const payload = {
    dailyLogId: state.selectedLog.dailyLogId,
    startTime,
    endTime,
    minutes: Number($("newSessionMinutes").value || 0),
    artist: $("newSessionArtist").value.trim(),
    genre: $("newSessionGenre").value.trim()
  };

  if (!payload.startTime || !payload.endTime) {
    setStatus("Please enter both a start time and an end time.", true);
    return;
  }

  try {
    await request("/sessions", {
      method: "POST",
      body: JSON.stringify(payload)
    });
    $("newSessionStart").value = "";
    $("newSessionEnd").value = "";
    $("newSessionMinutes").value = "";
    $("newSessionArtist").value = "";
    $("newSessionGenre").value = "";
    await selectLog(state.selectedLog.dailyLogId);
    setStatus("Listening session added.");
  } catch (error) {
    setStatus(`Could not add listening session: ${error.message}`, true);
  }
}

async function saveSession() {
  if (!state.selectedSession) {
    setStatus("Please choose a session first.", true);
    return;
  }

  const payload = {
    startTime: fromDateTimeLocal($("editSessionStart").value),
    endTime: fromDateTimeLocal($("editSessionEnd").value),
    minutes: Number($("editSessionMinutes").value || 0),
    artist: $("editSessionArtist").value.trim(),
    genre: $("editSessionGenre").value.trim()
  };

  if (!payload.startTime || !payload.endTime) {
    setStatus("Please enter both a start time and an end time.", true);
    return;
  }

  try {
    await request(`/sessions/${state.selectedSession.sessionId}`, {
      method: "PUT",
      body: JSON.stringify(payload)
    });
    await selectLog(state.selectedLog.dailyLogId);
    setStatus("Listening session updated.");
  } catch (error) {
    setStatus(`Could not update listening session: ${error.message}`, true);
  }
}

async function deleteSession() {
  if (!state.selectedSession) {
    setStatus("Please choose a session first.", true);
    return;
  }

  if (!window.confirm(`Delete session ${state.selectedSession.sessionId}?`)) return;

  try {
    await request(`/sessions/${state.selectedSession.sessionId}`, { method: "DELETE" });
    state.selectedSession = null;
    await selectLog(state.selectedLog.dailyLogId);
    setStatus("Listening session deleted.");
  } catch (error) {
    setStatus(`Could not delete listening session: ${error.message}`, true);
  }
}

$("healthBtn").addEventListener("click", checkHealth);
$("refreshAllBtn").addEventListener("click", refreshAll);
$("loadTrackersBtn").addEventListener("click", async () => {
  try {
    await loadTrackers(false);
    setStatus("Trackers loaded.");
  } catch (error) {
    setStatus(`Could not load trackers: ${error.message}`, true);
  }
});
$("addTrackerBtn").addEventListener("click", addTracker);
$("renameTrackerBtn").addEventListener("click", renameTracker);
$("deleteTrackerBtn").addEventListener("click", deleteTracker);
$("addLogBtn").addEventListener("click", addLog);
$("saveLogBtn").addEventListener("click", saveLog);
$("deleteLogBtn").addEventListener("click", deleteLog);
$("addSessionBtn").addEventListener("click", addSession);
$("saveSessionBtn").addEventListener("click", saveSession);
$("deleteSessionBtn").addEventListener("click", deleteSession);

refreshAll();
