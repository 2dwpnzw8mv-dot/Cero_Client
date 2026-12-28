const $ = id => document.getElementById(id);
const repoUrl = "https://github.com/2dwpnzw8mv-dot/Cero_Client";
const releasesUrl = repoUrl + "/releases";\nwindow.ruby.getVersion().then(v => { const el = $("launcher-version"); if (el) el.textContent = v; });\n$("win-min").addEventListener("click", () => window.ruby.minimize());\n$("win-max").addEventListener("click", () => window.ruby.toggleMaximize());\n$("win-close").addEventListener("click", () => window.ruby.close());
let toastTimer;
function toast(message) { const el=$("toast"); el.textContent=message; el.classList.add("show"); clearTimeout(toastTimer); toastTimer=setTimeout(()=>el.classList.remove("show"),2600); }
function showPage(name) {
  document.querySelectorAll(".page").forEach(p=>p.classList.toggle("active",p.id==="page-"+name));
  document.querySelectorAll(".nav-item").forEach(b=>b.classList.toggle("active",b.dataset.page===name));
  $("page-title").textContent=({home:"Dashboard",mods:"Mod Manager",versions:"Game Versions",settings:"Settings"})[name];
  if(name==="mods") refreshMods();
}
document.querySelectorAll(".nav-item").forEach(b=>b.addEventListener("click",()=>showPage(b.dataset.page)));
$("manage-mods").addEventListener("click",()=>showPage("mods"));
$("quick-mods").addEventListener("click",()=>showPage("mods"));
$("quick-folder").addEventListener("click",()=>window.ruby.openFolder());
$("open-folder").addEventListener("click",async()=>{await window.ruby.openFolder();});
$("launch-info").addEventListener("click",()=>toast("Game launching is planned for a future launcher update."));
$("open-releases").addEventListener("click",()=>window.ruby.openLink(releasesUrl));
$("repo-link").addEventListener("click",()=>window.ruby.openLink(repoUrl));
$("official-launcher").addEventListener("click",()=>window.ruby.openLink("https://www.minecraft.net/download"));
$("choose-folder").addEventListener("click",async()=>{const s=await window.ruby.chooseFolder();if(s)updateSettings(s);});
$("add-mods").addEventListener("click",async()=>{const mods=await window.ruby.addMods();renderMods(mods);toast("Mod folder updated.");});
$("refresh-mods").addEventListener("click",refreshMods);
async function refreshMods(){try{const mods=await window.ruby.refreshMods();renderMods(mods);}catch(e){toast(e.message);}}
function renderMods(mods){
  $("mod-count").textContent=mods.filter(m=>m.enabled).length;
  $("mods-location").textContent="Folder: "+(window.currentGameDir||"Minecraft")+"/mods";
  mods.sort((a,b)=>a.name.localeCompare(b.name));
  const list=$("mods-list");
  if(!mods.length){list.innerHTML='<div class="empty-state">No JAR mods found yet.<br>Choose <b>＋ ADD MODS</b> to add Fabric mods.</div>';return;}
  list.replaceChildren();
  for(const mod of mods){
    const row=document.createElement("div");row.className="mod-row";
    const icon=document.createElement("div");icon.className="mod-icon";icon.textContent="▦";
    const info=document.createElement("div");
    const name=document.createElement("div");name.className="mod-name";name.textContent=mod.name.replace(/\.disabled$/,"");
    const state=document.createElement("div");state.className="mod-state";state.textContent=mod.enabled?"ENABLED":"DISABLED";
    info.append(name,state);
    const button=document.createElement("button");button.className=mod.enabled?"outline-btn":"primary-btn";button.textContent=mod.enabled?"DISABLE":"ENABLE";
    button.addEventListener("click",async()=>{try{renderMods(await window.ruby.toggleMod(mod.name));toast("Mod state changed.");}catch(e){toast(e.message);}});
    row.append(icon,info,button);list.append(row);
  }
}
function updateSettings(s){
  window.currentGameDir=s.gameDir;
  $("full-game-path").textContent=s.gameDir;
  $("game-path-short").textContent=s.gameDir;
}
(async()=>{const s=await window.ruby.getSettings();updateSettings(s);})();

const updateStatus = $("update-status");
const checkUpdatesButton = $("check-updates");
function showUpdateStatus(data) {
  if (!updateStatus) return;
  const labels = { checking: "Checking GitHub Releases…", available: data.detail, downloading: data.detail, downloaded: data.detail, current: data.detail, error: "Update check failed: " + data.detail, dev: data.detail };
  updateStatus.textContent = labels[data.status] || data.detail || "Update status unavailable.";
  if (data.status === "downloaded") { checkUpdatesButton.textContent = "RESTART & UPDATE"; checkUpdatesButton.dataset.install = "true"; }
}
window.ruby.onUpdateStatus(showUpdateStatus);
checkUpdatesButton?.addEventListener("click", async () => {
  if (checkUpdatesButton.dataset.install === "true") { await window.ruby.installUpdate(); return; }
  checkUpdatesButton.disabled = true;
  showUpdateStatus(await window.ruby.checkForUpdates());
  setTimeout(() => { checkUpdatesButton.disabled = false; }, 2500);
});
