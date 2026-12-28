const { app, BrowserWindow, ipcMain, dialog, shell, Menu } = require("electron");
const { autoUpdater } = require("electron-updater");
const fs = require("node:fs");
const fsp = fs.promises;
const path = require("node:path");
const { spawn } = require("node:child_process");

let win;
const settingsPath = () => path.join(app.getPath("userData"), "settings.json");
function readSettings() {
  try {
    const saved = JSON.parse(fs.readFileSync(settingsPath(), "utf8"));
    return { gameDir: path.resolve(saved.gameDir || path.join(app.getPath("appData"), ".minecraft")), accent: "crimson" };
  } catch {
    return { gameDir: path.join(app.getPath("appData"), ".minecraft"), accent: "crimson" };
  }
}
async function writeSettings(value) {
  const file = settingsPath();
  await fsp.mkdir(path.dirname(file), { recursive: true });
  const temp = file + ".tmp";
  await fsp.writeFile(temp, JSON.stringify(value, null, 2), "utf8");
  await fsp.rename(temp, file);
  return value;
}
function modsPath() { return path.join(readSettings().gameDir, "mods"); }
async function listMods() {
  const dir = modsPath();
  let entries;
  try { entries = await fsp.readdir(dir, { withFileTypes: true }); }
  catch (error) { if (error.code === "ENOENT") return []; throw error; }
  return entries
    .filter(entry => entry.isFile() && (entry.name.endsWith(".jar") || entry.name.endsWith(".jar.disabled")))
    .map(entry => ({ name: entry.name, enabled: entry.name.endsWith(".jar") }))
    .sort((a, b) => a.name.localeCompare(b.name));
}
function createWindow() {
  win = new BrowserWindow({
    width: 1180, height: 760, minWidth: 900, minHeight: 620,
    frame: false,
    backgroundColor: "#09090d", title: "RUBY Launcher",
    show: false,
    webPreferences: {
      preload: path.join(__dirname, "preload.cjs"),
      contextIsolation: true,
      nodeIntegration: false,
      backgroundThrottling: true
    }
  });
  win.once("ready-to-show", () => win.show());
  win.loadFile("index.html");
  win.webContents.once("did-finish-load", () => {
    if (app.isPackaged) autoUpdater.checkForUpdates().catch(error => sendUpdateStatus("error", error.message));
  });
}
app.whenReady().then(() => { Menu.setApplicationMenu(null); createWindow(); });

function sendUpdateStatus(status, detail = "") {
  if (win && !win.isDestroyed()) win.webContents.send("updates:status", { status, detail });
}
autoUpdater.autoDownload = true;
autoUpdater.autoInstallOnAppQuit = true;
autoUpdater.on("checking-for-update", () => sendUpdateStatus("checking"));
autoUpdater.on("update-available", info => sendUpdateStatus("required", `RUBY Launcher ${info.version} is required. The launcher is locked until the update is installed.`));
autoUpdater.on("update-not-available", () => sendUpdateStatus("current", "You are running the latest version."));
autoUpdater.on("download-progress", progress => sendUpdateStatus("downloading", `Downloading update: ${Math.round(progress.percent)}%`));
autoUpdater.on("update-downloaded", info => sendUpdateStatus("downloaded", `Version ${info.version} is ready. Restart to install.`));
autoUpdater.on("error", error => sendUpdateStatus("error", error.message));
app.on("window-all-closed", () => { if (process.platform !== "darwin") app.quit(); });
app.on("activate", () => { if (BrowserWindow.getAllWindows().length === 0) createWindow(); });

ipcMain.handle("window:minimize", () => win?.minimize());
ipcMain.handle("window:is-maximized", () => !!win?.isMaximized());
ipcMain.handle("window:toggle-maximize", () => { if (!win) return false; if (win.isMaximized()) win.unmaximize(); else win.maximize(); return win.isMaximized(); });
ipcMain.handle("window:close", () => win?.close());
ipcMain.handle("app:version", () => app.getVersion());
ipcMain.handle("settings:get", () => readSettings());
ipcMain.handle("settings:set", async (_e, patch) => {
  if (!patch || typeof patch !== "object" || Array.isArray(patch)) throw new Error("Invalid settings.");
  const current = readSettings();
  const next = { ...current };
  if (typeof patch.gameDir === "string" && patch.gameDir.trim()) next.gameDir = path.resolve(patch.gameDir);
  return writeSettings(next);
});
ipcMain.handle("folder:choose", async () => {
  const result = await dialog.showOpenDialog(win, { properties: ["openDirectory", "createDirectory"] });
  if (result.canceled || !result.filePaths[0]) return null;
  return writeSettings({ ...readSettings(), gameDir: path.resolve(result.filePaths[0]) });
});
ipcMain.handle("mods:list", () => listMods());
ipcMain.handle("mods:refresh", async () => {
  await fsp.mkdir(modsPath(), { recursive: true });
  return listMods();
});
ipcMain.handle("mods:toggle", async (_e, name) => {
  if (typeof name !== "string" || path.basename(name) !== name) throw new Error("Invalid mod filename.");
  const safe = name;
  const source = path.join(modsPath(), safe);
  const targetName = safe.endsWith(".jar.disabled") ? safe.slice(0, -9) : safe.endsWith(".jar") ? safe + ".disabled" : null;
  if (!targetName) throw new Error("Only JAR mods can be toggled.");
  const target = path.join(modsPath(), targetName);
  try { await fsp.rename(source, target); }
  catch (error) { if (error.code === "ENOENT") throw new Error("Mod file no longer exists."); throw error; }
  return listMods();
});
ipcMain.handle("mods:add", async () => {
  const result = await dialog.showOpenDialog(win, { properties: ["openFile", "multiSelections"], filters: [{ name: "Minecraft mods", extensions: ["jar"] }] });
  if (result.canceled) return listMods();
  await fsp.mkdir(modsPath(), { recursive: true });
  for (const file of result.filePaths) {
    const base = path.basename(file);
    if (!base.toLowerCase().endsWith(".jar")) continue;
    let target = path.join(modsPath(), base);
    if (path.resolve(file) === path.resolve(target)) continue;
    const ext = path.extname(base);
    const stem = base.slice(0, -ext.length);
    let suffix = 1;
    while (true) {
      try {
        await fsp.copyFile(file, target, fs.constants.COPYFILE_EXCL);
        break;
      } catch (error) {
        if (error.code !== "EEXIST") throw error;
        target = path.join(modsPath(), `${stem} (${suffix++})${ext}`);
      }
    }
  }
  return listMods();
});
ipcMain.handle("folder:open", async () => {
  await fsp.mkdir(readSettings().gameDir, { recursive: true });
  return shell.openPath(readSettings().gameDir);
});
ipcMain.handle("link:open", (_e, url) => {
  const allowed = [
    "https://github.com/SolarionDevs/Ruby-Client",
    "https://github.com/SolarionDevs/Ruby-Client/releases",
    "https://www.minecraft.net/download"
  ];
  if (allowed.includes(url)) return shell.openExternal(url);
  return false;
});


ipcMain.handle("updates:check", async () => {
  if (!app.isPackaged) return { status: "dev", detail: "Updates are available in the installed app." };
  try { await autoUpdater.checkForUpdates(); return { status: "checking", detail: "Checking for launcher updates…" }; }
  catch (error) { return { status: "error", detail: error.message }; }
});
ipcMain.handle("updates:install", () => { if (app.isPackaged) autoUpdater.quitAndInstall(false, true); });

const SUPPORTED_JAVA_FEATURES = [8, 16, 17, 21, 25];
function runtimeRoot() { return path.join(app.getPath("userData"), "runtimes"); }
function runtimeDir(feature) { return path.join(runtimeRoot(), `temurin-${feature}-windows-x64`); }
async function findJavaExe(root, depth = 0) {
  if (depth > 5) return null;
  let entries;
  try { entries = await fsp.readdir(root, { withFileTypes: true }); } catch { return null; }
  for (const entry of entries) {
    const full = path.join(root, entry.name);
    if (entry.isFile() && entry.name.toLowerCase() === "java.exe") return full;
    if (entry.isDirectory()) { const found = await findJavaExe(full, depth + 1); if (found) return found; }
  }
  return null;
}
async function runtimeStatus() {
  const results = [];
  for (const feature of SUPPORTED_JAVA_FEATURES) {
    const directory = runtimeDir(feature);
    const javaPath = await findJavaExe(directory);
    results.push({ feature, installed: !!javaPath, javaPath });
  }
  return results;
}
async function installRuntime(feature) {
  if (!SUPPORTED_JAVA_FEATURES.includes(feature)) throw new Error("Unsupported Java runtime version.");
  if (process.platform !== "win32" || process.arch !== "x64") throw new Error("Automatic runtime installation currently supports Windows x64 only.");
  const directory = runtimeDir(feature);
  const existing = await findJavaExe(directory);
  if (existing) return { feature, installed: true, javaPath: existing };
  const api = `https://api.adoptium.net/v3/assets/latest/${feature}/hotspot?architecture=x64&image_type=jre&os=windows&vendor=eclipse`;
  const response = await fetch(api, { headers: { accept: "application/json" } });
  if (!response.ok) throw new Error(`Eclipse Temurin Java ${feature} is not currently available (${response.status}).`);
  const assets = await response.json();
  const link = assets?.[0]?.binary?.package?.link;
  if (!link) throw new Error(`No Windows x64 JRE package was returned for Java ${feature}.`);
  await fsp.mkdir(directory, { recursive: true });
  const archive = path.join(runtimeRoot(), `temurin-${feature}.zip`);
  const download = await fetch(link);
  if (!download.ok) throw new Error(`Runtime download failed (${download.status}).`);
  await fsp.writeFile(archive, Buffer.from(await download.arrayBuffer()));
  try {
    await new Promise((resolve, reject) => {
      const child = spawn("powershell.exe", ["-NoProfile", "-NonInteractive", "-Command", "Expand-Archive", "-LiteralPath", archive, "-DestinationPath", directory, "-Force"], { windowsHide: true });
      let error = "";
      child.stderr.on("data", chunk => { error += chunk.toString(); });
      child.on("error", reject);
      child.on("close", code => code === 0 ? resolve() : reject(new Error(error || `Runtime extraction failed (exit ${code}).`)));
    });
    const javaPath = await findJavaExe(directory);
    if (!javaPath) throw new Error("The downloaded runtime did not contain java.exe.");
    return { feature, installed: true, javaPath };
  } catch (error) {
    await fsp.rm(directory, { recursive: true, force: true });
    throw error;
  } finally {
    await fsp.rm(archive, { force: true });
  }
}

ipcMain.handle("runtimes:list", () => runtimeStatus());
ipcMain.handle("runtimes:install", (_event, feature) => installRuntime(Number(feature)));
ipcMain.handle("versions:catalog", async () => {
  const response = await fetch("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json");
  if (!response.ok) throw new Error(`Minecraft version catalogue unavailable (${response.status}).`);
  const manifest = await response.json();
  return { latest: manifest.latest, versions: manifest.versions.map(v => ({ id: v.id, type: v.type, releaseTime: v.releaseTime, url: v.url })) };
});
