(function(){
  const bridge=window.AndroidApp;
  if(!bridge?.updateInfo)return;
  const button=document.querySelector('#updates');button.hidden=false;
  const dialog=document.querySelector('#updateDialog');
  function show(info){
    document.querySelector('#updateVersion').textContent='Versión de la pizarra: '+info.version;
    document.querySelector('#updateStatus').textContent=info.message||'Lista para buscar mejoras.';
    document.querySelector('#applyUpdates').hidden=!(info.pending>info.version);
    document.querySelector('#downloadNative').hidden=info.status!=='native';
    document.querySelector('#checkUpdates').disabled=['checking','downloading'].includes(info.status);
    button.textContent=info.pending>info.version?'Mejoras listas':'Actualizaciones';
  }
  window.onPizarraUpdate=show;
  button.onclick=()=>{show(JSON.parse(bridge.updateInfo()));dialog.showModal()};
  document.querySelector('#closeUpdates').onclick=()=>dialog.close();
  document.querySelector('#checkUpdates').onclick=()=>bridge.checkUpdates();
  document.querySelector('#applyUpdates').onclick=()=>bridge.applyUpdate();
  document.querySelector('#downloadNative').onclick=()=>bridge.downloadAndroidUpdate();
  show(JSON.parse(bridge.updateInfo()));
  function ready(){
    if(typeof render==='function'&&typeof drawRosterImport==='function'&&window.RosterImport&&window.BoardLogic&&document.querySelector('#pieces .piece'))bridge.markReady();
  }
  if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',ready,{once:true});else ready();
})();
