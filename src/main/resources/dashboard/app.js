const connectionStatus = document.getElementById("connectionStatus");
const versionData = document.getElementById("versionData");
const stateData = document.getElementById("stateData");

async function fetchJson(path) {
  const response = await fetch(path);
  if (!response.ok) {
    throw new Error(`HTTP ${response.status}`);
  }
  return response.json();
}

function renderVersion(payload) {
  if (!payload.success || !payload.data) {
    versionData.textContent = payload.message ?? "Could not load version.";
    return;
  }
  versionData.textContent = JSON.stringify(payload.data, null, 2);
}

function renderState(payload) {
  if (!payload.success) {
    stateData.innerHTML = `<p class="empty">${payload.message ?? "Error loading state."}</p>`;
    return;
  }

  if (!payload.initialized) {
    stateData.innerHTML = `<p class="empty">${payload.message ?? "No country has been initialized yet."}</p>`;
    return;
  }

  stateData.textContent = JSON.stringify(payload.data, null, 2);
}

async function bootstrap() {
  try {
    const [version, state] = await Promise.all([
      fetchJson("/api/version"),
      fetchJson("/api/state")
    ]);
    connectionStatus.textContent = "Connected";
    renderVersion(version);
    renderState(state);
  } catch (error) {
    connectionStatus.textContent = "Disconnected";
    versionData.textContent = "Unavailable";
    stateData.innerHTML = `<p class="empty">${error.message}</p>`;
  }
}

bootstrap();
