const { contextBridge, ipcRenderer } = require("electron");
contextBridge.exposeInMainWorld("ruby", {
  getVersion: () => ipcRenderer.invoke("app:version"),
  minimize: () => ipcRenderer.invoke("window:minimize"),
  toggleMaximize: () => ipcRenderer.invoke("window:toggle-maximize"),
  close: () => ipcRenderer.invoke("window:close"),
  getSettings: () => ipcRenderer.invoke("settings:get"),
  setSettings: patch => ipcRenderer.invoke("settings:set", patch),
  chooseFolder: () => ipcRenderer.invoke("folder:choose"),
  listMods: () => ipcRenderer.invoke("mods:list"),
  refreshMods: () => ipcRenderer.invoke("mods:refresh"),
  toggleMod: name => ipcRenderer.invoke("mods:toggle", name),
  addMods: () => ipcRenderer.invoke("mods:add"),
  openFolder: () => ipcRenderer.invoke("folder:open"),
  openLink: url => ipcRenderer.invoke("link:open", url),
  checkForUpdates: () => ipcRenderer.invoke("updates:check"),
  installUpdate: () => ipcRenderer.invoke("updates:install"),
  getVersionCatalog: () => ipcRenderer.invoke("versions:catalog"),
  getRuntimes: () => ipcRenderer.invoke("runtimes:list"),
  installRuntime: feature => ipcRenderer.invoke("runtimes:install", feature),
  onUpdateStatus: callback => ipcRenderer.on("updates:status", (_event, data) => callback(data))
});
