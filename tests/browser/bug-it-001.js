'use strict';
// Navegador Chrome real por CDP. Credenciales QA solo por stdin/memoria; nunca se imprimen.
const cp=require('child_process'),fs=require('fs'),os=require('os'),path=require('path');
(async()=>{
 let input='';for await(const b of process.stdin)input+=b;const cfg=JSON.parse(input);input='';
 const profile=fs.mkdtempSync(path.join(os.tmpdir(),'edugestion-bug-it-001-'));fs.chmodSync(profile,0o700);fs.mkdirSync(path.join(profile,'Default'));
 fs.writeFileSync(path.join(profile,'Default','Preferences'),JSON.stringify({credentials_enable_service:false,profile:{password_manager_enabled:false}}),{mode:0o600});
 const child=cp.spawn('/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',['--headless=new','--no-first-run','--no-default-browser-check','--disable-background-networking','--disable-component-update','--disable-save-password-bubble','--user-data-dir='+profile,'--remote-debugging-address=127.0.0.1','--remote-debugging-port=0','about:blank'],{stdio:['ignore','ignore','pipe']});
 let ws,step='iniciar navegador',checks=0,serial=0,lastStatus=0,session;const pending=new Map();let seq=0;
 try{
 const endpoint=await new Promise((resolve,reject)=>{child.stderr.on('data',b=>{const m=b.toString().match(/DevTools listening on (ws:\/\/\S+)/);if(m)resolve(m[1]);});child.once('exit',()=>reject(Error()));setTimeout(()=>reject(Error()),15000).unref();});
 ws=new WebSocket(endpoint);await new Promise(r=>ws.onopen=r);
 ws.onmessage=e=>{const r=JSON.parse(e.data);if(r.id){const p=pending.get(r.id);if(!p)return;pending.delete(r.id);r.error?p.reject(Error('CDP')):p.resolve(r.result);}else if(r.sessionId===session&&r.method==='Network.responseReceived'&&r.params.type==='Document'){serial++;lastStatus=r.params.response.status;}};
 const cmd=(method,params={},sid=session)=>new Promise((resolve,reject)=>{const id=++seq;pending.set(id,{resolve,reject});ws.send(JSON.stringify({id,method,params,...(sid?{sessionId:sid}:{})}));});
 const ev=async expression=>{const r=await cmd('Runtime.evaluate',{expression,returnByValue:true});if(r.exceptionDetails)throw Error('DOM');return r.result.value;};
 const wait=async predicate=>{const until=Date.now()+15000;while(Date.now()<until){try{if(await predicate())return;}catch(e){}await new Promise(r=>setTimeout(r,50));}throw Error('Tiempo');};
 const loaded=async mark=>{await wait(async()=>serial>mark&&await ev('document.readyState==="complete"'));await new Promise(r=>setTimeout(r,80));};
 const go=async url=>{const mark=serial;await cmd('Page.navigate',{url});await loaded(mark);};
 const click=async expression=>{const mark=serial;await ev('setTimeout(()=>{'+expression+'},0);true');await loaded(mark);};
 const assert=(b)=>{if(!b)throw Error('Verificación');checks++;};
 const formExpr=op=>`Array.from(document.forms).find(f=>f.querySelector('input[name="op"][value="${op}"]')||f.querySelector('button[name="op"][value="${op}"]'))`;
 const submit=async(op,fields={},button)=>{const expression=formExpr(op);assert(await ev(`Boolean(${expression})`));assert(await ev(`(()=>{const f=${expression},v=${JSON.stringify(fields)};for(const k in v){const e=f.querySelector('[name="'+k+'"]');if(!e)return false;e.value=v[k];e.dispatchEvent(new Event('change',{bubbles:true}));}return f.checkValidity();})()`));await click(`(${expression}).querySelector(${JSON.stringify(button||('button[name="op"][value="'+op+'"],button'))}).click()`);};
 const t=await cmd('Target.createTarget',{url:'about:blank'},undefined);const a=await cmd('Target.attachToTarget',{targetId:t.targetId,flatten:true},undefined);session=a.sessionId;await cmd('Page.enable');await cmd('Network.enable');
 const base='http://127.0.0.1:8080/'+cfg.context;
 step='login QA desde JSP';await go(base+'/institucional/login');await ev(`(()=>{document.querySelector('input[name="usuario"]').value=${JSON.stringify(cfg.user)};document.querySelector('input[name="password"]').value=${JSON.stringify(cfg.initial)};})()`);await click('document.querySelector("form").querySelector("button").click()');
 assert((await ev('location.pathname')).endsWith('/clave'));
 step='cambio inicial QA desde JSP';await ev(`(()=>{for(const [k,v] of Object.entries(${JSON.stringify({actual:cfg.initial,nueva:cfg.personal,confirmar:cfg.personal})})){document.querySelector('input[name="'+k+'"]').value=v;}})()`);await click('document.querySelector("input[name=actual]").closest("form").querySelector("button").click()');
 assert(lastStatus===200);const landing=await ev('location.pathname');console.log(cfg.context+' llegada tras login/cambio: '+landing);
 const targetData={rol:'DOCENTE',usuario:cfg.target,nombres:'TEST BUG IT001',apellidos:'QA ficticio',tipo:'PASAPORTE',numero:cfg.document,pais:'ZZ',nacimiento:'1980-01-01',correo:'qa@example.invalid',telefono:'000000000',direccion:'',especialidad:'Matemática',password:cfg.targetPassword,confirmar:cfg.targetPassword,motivo:'TEST BUG-IT-001 creación QA'};
 if(cfg.mode==='reproduce'){
  step='reproducir Administrar';await click('document.querySelector("button[value=seleccionar],input[value=seleccionar]").closest("form").querySelector("button").click()');assert(lastStatus===405);console.log(cfg.context+' Administrar desde JSP: HTTP 405 reproducido');
  await go(base+'/institucional/panel');step='reproducir Crear';await submit('crear',targetData);assert(lastStatus===405);console.log(cfg.context+' Crear desde JSP: HTTP 405 reproducido');
 }else{
  assert(landing===('/'+cfg.context+'/institucional/it/panel'));
  step='alias previo';await go(base+'/institucional/panel');assert((await ev('location.pathname')).endsWith('/institucional/it/panel'));
  step='acciones explícitas';assert(await ev(`Array.from(document.forms).every(f=>f.method==='post'&&(new URL(f.action).pathname.endsWith('/institucional/it/panel')||new URL(f.action).pathname.endsWith('/institucional/salir')))`));
  step='crear usuario desde JSP';await submit('crear',targetData);assert(lastStatus===200);console.log(cfg.context+' Crear desde JSP: HTTP 200 tras POST/redirect');
  step='buscar QA';await submit('filtrar',{buscar:cfg.target,rol:'DOCENTE',estado:'',pagina:'1'});assert(lastStatus===200);
  step='administrar QA desde tabla';await click('document.querySelector("input[name=op][value=seleccionar]").closest("form").querySelector("button").click()');assert(lastStatus===200);console.log(cfg.context+' Administrar desde JSP: HTTP 200');
  step='editar ficha QA';await submit('persona',{correo:'actualizado@example.invalid',motivo:'TEST BUG-IT-001 editar ficha'});assert(lastStatus===200);
  step='cambiar nombre QA';await submit('usuario',{usuario:cfg.target+'r',motivo:'TEST BUG-IT-001 renombrar QA'});assert(lastStatus===200);
  for(const [op,fields] of [['estado',{activo:'0'}],['estado',{activo:'1'}],['bloquear',{}],['desbloquear',{}],['sesiones',{}]]){step=op+' QA';await submit(op,{...fields,motivo:'TEST BUG-IT-001 '+op},'button[name="op"][value="'+op+'"]');assert(lastStatus===200);}
  step='restablecer solo QA';await submit('restablecer',{password:cfg.reset,confirmar:cfg.reset,motivo:'TEST BUG-IT-001 restablecer QA'});assert(lastStatus===200);
  step='CSRF preservado';await ev(`(${formExpr('filtrar')}).querySelector('[name="csrf"]').value=''`);await submit('filtrar',{buscar:cfg.target+'r'});assert(lastStatus===403);await go(base+'/institucional/it/panel');
  step='cuenta personal';await submit('personal');assert(lastStatus===200);assert(await ev('Boolean(document.querySelector("input[name=actual]"))'));
  step='auditoría desde menú';await click('document.querySelector("a[href$=\\"/institucional/it/auditoria\\"]").click()');assert(lastStatus===200);await submit('filtrar',{paginaAuditoria:'1'});assert(lastStatus===200);
  step='salir IT';await click('document.querySelector("form[action$=\\"/institucional/salir\\"]").querySelector("button").click()');assert(lastStatus===200);
  step='login QA subordinado';await ev(`(()=>{document.querySelector('input[name="usuario"]').value=${JSON.stringify(cfg.target+'r')};document.querySelector('input[name="password"]').value=${JSON.stringify(cfg.reset)};})()`);await click('document.querySelector("form").querySelector("button").click()');assert((await ev('location.pathname')).endsWith('/clave'));
  await ev(`(()=>{for(const [k,v] of Object.entries(${JSON.stringify({actual:cfg.reset,nueva:cfg.docPersonal,confirmar:cfg.docPersonal})})){document.querySelector('input[name="'+k+'"]').value=v;}})()`);await click('document.querySelector("input[name=actual]").closest("form").querySelector("button").click()');assert(lastStatus===200);
  step='permiso IT subordinado';await go(base+'/institucional/it/panel');assert(lastStatus===403);
  console.log(cfg.context+' formularios, redirecciones, CSRF y permisos: '+checks+' comprobaciones DOM/navegación correctas');
 }
 await cmd('Browser.close',{},undefined);ws.close();
 }catch(e){console.error(cfg.context+' QA navegador falló en: '+step);process.exitCode=1;if(ws){try{ws.send(JSON.stringify({id:++seq,method:'Browser.close'}));ws.close();}catch(e){}}child.kill();}
})().catch(()=>{console.error('No se completó QA navegador; detalles omitidos para proteger secretos.');process.exitCode=1;});
