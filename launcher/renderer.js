const $ = id => document.getElementById(id);
const repoUrl = "https://github.com/SolarionDevs/Ruby-Client";
const releasesUrl = repoUrl + "/releases";
let toastTimer;
function toast(message) { const el=$("toast"); if(!el)return; el.textContent=message; el.classList.add("show"); clearTimeout(toastTimer); toastTimer=setTimeout(()=>el.classList.remove("show"),2600); }
function showPage(name) {
  document.querySelectorAll(".page").forEach(p=>p.classList.toggle("active",p.id==="page-"+name));
  document.querySelectorAll(".nav-item").forEach(b=>b.classList.toggle("active",b.dataset.page===name));
  $("page-title").textContent=({home:"Dashboard",mods:"Mod Manager",versions:"Game Versions",settings:"Settings"})[name]||"Dashboard";
  if(name==="mods") refreshMods();
  if(name==="versions"){loadVersions();loadRuntimes();}
}
document.querySelectorAll(".nav-item").forEach(b=>b.addEventListener("click",()=>showPage(b.dataset.page)));
$("win-min")?.addEventListener("click",()=>window.ruby.minimize());
$("win-max")?.addEventListener("click",()=>window.ruby.toggleMaximize());
$("win-close")?.addEventListener("click",()=>window.ruby.close());
$("manage-mods")?.addEventListener("click",()=>showPage("mods"));
$("quick-mods")?.addEventListener("click",()=>showPage("mods"));
$("quick-folder")?.addEventListener("click",()=>window.ruby.openFolder());
$("open-folder")?.addEventListener("click",()=>window.ruby.openFolder());
$("launch-info")?.addEventListener("click",()=>toast("Game launching is not ready: Minecraft installation and Microsoft sign-in are not configured."));
$("create-instance")?.addEventListener("click",async()=>{
  const button=$("create-instance"); button.disabled=true; button.textContent="CREATING…";
  try { const result=await window.ruby.createInstance({name:$("instance-name").value.trim(),minecraftVersion:$("instance-version").value,loader:$("instance-loader").value}); $("instance-name").value=""; toast("Created "+result.name+" and installed "+result.rubyRelease); await refreshInstances(); }
  catch(error){toast(error.message);} finally{button.disabled=false;button.textContent="CREATE INSTANCE + INSTALL RUBY";}
});
$("refresh-instances")?.addEventListener("click",refreshInstances);
async function refreshInstances(){
  const list=$("instances-list"); if(!list)return;
  try{
    const instances=await window.ruby.listInstances(); list.replaceChildren();
    if(!instances.length){list.textContent="No RUBY instances yet. Create one above.";return;}
    for(const instance of instances){
      const row=document.createElement("div");row.className="runtime-row";
      const info=document.createElement("div");info.className="runtime-info";
      const title=document.createElement("strong");title.textContent=instance.name;
      const detail=document.createElement("small");detail.textContent="Minecraft "+instance.minecraftVersion+" · Fabric · RUBY "+(instance.rubyInstalled?"installed":"missing");
      info.append(title,detail);const button=document.createElement("button");button.className="outline-btn";button.textContent="OPEN FOLDER";button.addEventListener("click",()=>window.ruby.openInstance(instance.name));row.append(info,button);list.append(row);
    }
  }catch(error){list.textContent="Could not load instances: "+error.message;}
}
$("open-releases")?.addEventListener("click",()=>window.ruby.openLink(releasesUrl));
$("repo-link")?.addEventListener("click",()=>window.ruby.openLink(repoUrl));
$("official-launcher")?.addEventListener("click",()=>window.ruby.openLink("https://www.minecraft.net/download"));
$("choose-folder")?.addEventListener("click",async()=>{const s=await window.ruby.chooseFolder();if(s)updateSettings(s);});
$("add-mods")?.addEventListener("click",async()=>{const mods=await window.ruby.addMods();renderMods(mods);toast("Mod folder updated.");});
$("refresh-mods")?.addEventListener("click",refreshMods);
async function refreshMods(){try{renderMods(await window.ruby.refreshMods());}catch(e){toast(e.message);}}
function renderMods(mods){
  $("mod-count").textContent=mods.filter(m=>m.enabled).length;
  $("mods-location").textContent="Folder: "+(window.currentGameDir||"Minecraft")+"/mods";
  mods.sort((a,b)=>a.name.localeCompare(b.name));
  const list=$("mods-list"); if(!list)return;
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
function updateSettings(s){window.currentGameDir=s.gameDir;$("full-game-path").textContent=s.gameDir;$("game-path-short").textContent=s.gameDir;}

async function loadRuntimes(){
  const panel=$("runtime-list"); if(!panel||panel.dataset.loaded==="true")return;
  panel.textContent="Checking installed Java runtimes…";
  try{
    const runtimes=await window.ruby.getRuntimes();panel.replaceChildren();
    const intro=document.createElement("p");intro.className="catalog-note";intro.textContent="Install managed Eclipse Temurin JREs for Windows x64. Minecraft versions have different Java requirements; automatic selection will be connected to game launching.";panel.append(intro);
    for(const runtime of runtimes){
      const row=document.createElement("div");row.className="runtime-row";
      const info=document.createElement("div");info.className="runtime-info";
      const title=document.createElement("strong");title.textContent="Java "+runtime.feature;
      const detail=document.createElement("small");detail.textContent=runtime.installed?"Installed · "+runtime.javaPath:"Not installed";
      info.append(title,detail);
      const button=document.createElement("button");button.className=runtime.installed?"ghost-btn":"outline-btn";button.textContent=runtime.installed?"INSTALLED":"INSTALL";button.disabled=runtime.installed;
      button.addEventListener("click",async()=>{button.disabled=true;button.textContent="DOWNLOADING…";detail.textContent="Downloading and extracting runtime…";try{const result=await window.ruby.installRuntime(runtime.feature);detail.textContent="Installed · "+result.javaPath;button.textContent="INSTALLED";toast("Java "+runtime.feature+" installed.");}catch(e){detail.textContent=e.message;button.textContent="RETRY";button.disabled=false;}});
      row.append(info,button);panel.append(row);
    }
    panel.dataset.loaded="true";
  }catch(e){panel.textContent="Could not inspect Java runtimes: "+e.message;}
}
\nasync function loadVersions(){
  const list=$("version-list"); if(!list||list.dataset.loaded==="true")return;
  list.textContent="Loading Mojang's official version catalogue…";
  try{
    const data=await window.ruby.getVersionCatalog();
    list.replaceChildren();
    const summary=document.createElement("p");
    summary.className="catalog-summary";
    summary.textContent=`Catalogue: ${data.versions.length} versions · Latest release ${data.latest.release} · Latest snapshot ${data.latest.snapshot}`;
    list.append(summary);
    const select=document.createElement("select");select.className="version-select";select.setAttribute("aria-label","Minecraft Java version");
    for(const v of data.versions){const option=document.createElement("option");option.value=v.id;option.textContent=`${v.id} · ${v.type}`;select.append(option);}
    list.append(select);
    const note=document.createElement("p");note.className="catalog-note";note.textContent="This is the live official version catalogue. Selecting a version here does not install or launch it yet; runtime, loader and game installation support are still being implemented.";
    list.append(note);list.dataset.loaded="true";
  }catch(e){list.textContent="Could not load version catalogue: "+e.message;}
}
const updateStatus=$("update-status"),checkUpdatesButton=$("check-updates");
function lockForUpdate(detail){
  const gate=$("required-update"); if(!gate)return;
  $("required-update-detail").textContent=detail||"A newer RUBY Launcher version is required.";
  gate.hidden=false;
  document.body.classList.add("update-locked");
  document.querySelectorAll("button").forEach(b=>{if(b.id!=="required-update-install"&&b.id!=="win-close")b.disabled=true;});
}
function showUpdateStatus(data){
  if(!updateStatus)return;
  const labels={checking:"Checking GitHub Releases…",required:data.detail,available:data.detail,downloading:data.detail,downloaded:data.detail,current:data.detail,error:"Update check failed: "+data.detail,dev:data.detail};
  updateStatus.textContent=labels[data.status]||data.detail||"Update status unavailable.";
  if(data.status==="required"||data.status==="available"||data.status==="downloading")lockForUpdate(data.detail);
  if(data.status==="downloaded"){
    lockForUpdate(data.detail);
    $("required-update-install").textContent="RESTART & INSTALL UPDATE";
    checkUpdatesButton.textContent="RESTART & UPDATE";
    checkUpdatesButton.dataset.install="true";
  }
}
window.ruby.onUpdateStatus(showUpdateStatus);
$("required-update-install")?.addEventListener("click",()=>window.ruby.installUpdate());
checkUpdatesButton?.addEventListener("click",async()=>{
  if(checkUpdatesButton.dataset.install==="true"){await window.ruby.installUpdate();return;}
  checkUpdatesButton.disabled=true;showUpdateStatus(await window.ruby.checkForUpdates());setTimeout(()=>{checkUpdatesButton.disabled=false;},2500);
});
(async()=>{try{const v=await window.ruby.getVersion();if($("launcher-version"))$("launcher-version").textContent=v;updateSettings(await window.ruby.getSettings());refreshInstances();}catch(e){toast(e.message);}})();
