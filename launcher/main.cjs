const { app, BrowserWindow, ipcMain, dialog, shell } = require("electron");
const fs = require("node:fs");
const path = require("node:path");

let win;
const settingsPath = () => path.join(app.getPath("userData"), "settings.json");
function readSettings() {
  try { return JSON.parse(fs.readFileSync(settingsPath(), "utf8")); }
  catch { return { gameDir: path.join(app.getPath("appData"), ".minecraft"), accent: "crimson" }; }
}
function writeSettings(value) {
  fs.mkdirSync(path.dirname(settingsPath()), { recursive: true });
  fs.writeFileSync(settingsPath(), JSON.stringify(value, null, 2));
  return value;
}
function modsPath() { return path.join(readSettings().gameDir, "mods"); }
function listMods() {
  const dir = modsPath();
  if (!fs.existsSync(dir)) return [];
  return fs.readdirSync(dir, { withFileTypes: true })
    .filter(x => x.isFile() && (x.name.endsWith(".jar") || x.name.endsWith(".jar.disabled")))
    .map(x => ({ name: x.name, enabled: x.name.endsWith(".jar"), path: path.join(dir, x.name) }));
}
function createWindow() {
  win = new BrowserWindow({
    width: 1180, height: 760, minWidth: 900, minHeight: 620,
    backgroundColor: "#09090d", title: "RUBY Launcher",
    webPreferences: { preload: path.join(__dirname, "preload.cjs"), contextIsolation: true, nodeIntegration: false }
  });
  win.loadFile("index.html");
}
app.whenReady().then(createWindow);
app.on("window-all-closed", () => { if (process.platform !== "darwin") app.quit(); });
app.on("activate", () => { if (BrowserWindow.getAllWindows().length === 0) createWindow(); });

ipcMain.handle("settings:get", () => readSettings());
ipcMain.handle("settings:set", (_e, patch) => writeSettings({ ...readSettings(), ...patch }));
ipcMain.handle("folder:choose", async () => {
  const result = await dialog.showOpenDialog(win, { properties: ["openDirectory", "createDirectory"] });
  if (result.canceled || !result.filePaths[0]) return null;
  return writeSettings({ ...readSettings(), gameDir: result.filePaths[0] });
});
ipcMain.handle("mods:list", () => listMods());
ipcMain.handle("mods:refresh", () => { fs.mkdirSync(modsPath(), { recursive: true }); return listMods(); });
ipcMain.handle("mods:toggle", (_e, name) => {
  const safe = path.basename(name);
  const source = path.join(modsPath(), safe);
  if (!fs.existsSync(source)) throw new Error("Mod file no longer exists.");
  const targetName = safe.endsWith(".jar.disabled") ? safe.slice(0, -9) : safe + ".disabled";
  fs.renameSync(source, path.join(modsPath(), targetName));
  return listMods();
});
ipcMain.handle("mods:add", async () => {
  const result = await dialog.showOpenDialog(win, { properties: ["openFile", "multiSelections"], filters: [{ name: "Minecraft mods", extensions: ["jar"] }] });
  if (result.canceled) return listMods();
  fs.mkdirSync(modsPath(), { recursive: true });
  for (const file of result.filePaths) {
    const target = path.join(modsPath(), path.basename(file));
    if (path.resolve(file) !== path.resolve(target)) fs.copyFileSync(file, target);
  }
  return listMods();
});
ipcMain.handle("folder:open", async () => {
  fs.mkdirSync(readSettings().gameDir, { recursive: true });
  return shell.openPath(readSettings().gameDir);
});
ipcMain.handle("link:open", (_e, url) => {
  const allowed = [
    "https://github.com/2dwpnzw8mv-dot/Cero_Client",
    "https://github.com/2dwpnzw8mv-dot/Cero_Client/releases",
    "https://www.minecraft.net/download"
  ];
  if (allowed.includes(url)) return shell.openExternal(url);
});
