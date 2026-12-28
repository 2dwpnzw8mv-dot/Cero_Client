const { app, BrowserWindow, ipcMain, dialog, shell } = require("electron");
const fs = require("node:fs");
const fsp = fs.promises;
const path = require("node:path");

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
}
app.whenReady().then(createWindow);
app.on("window-all-closed", () => { if (process.platform !== "darwin") app.quit(); });
app.on("activate", () => { if (BrowserWindow.getAllWindows().length === 0) createWindow(); });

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
    "https://github.com/2dwpnzw8mv-dot/Cero_Client",
    "https://github.com/2dwpnzw8mv-dot/Cero_Client/releases",
    "https://www.minecraft.net/download"
  ];
  if (allowed.includes(url)) return shell.openExternal(url);
  return false;
});
