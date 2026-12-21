const base = "api";
const login = document.getElementById("login"), dashboard = document.getElementById("dashboard");
const tokenKey = "jwt_token";
function showApp(user){login.hidden=true;dashboard.hidden=false;document.getElementById("welcome").textContent="Sesión iniciada como "+user;}
document.getElementById("formLogin").addEventListener("submit",async e=>{
 e.preventDefault(); const msg=document.getElementById("loginMsg"); msg.textContent="Validando...";
 try{
  const r=await fetch(base+"/auth/login",{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify({username:document.getElementById("username").value,password:document.getElementById("password").value})});
  const d=await r.json(); if(!r.ok) throw new Error(d.error||"No fue posible iniciar sesión");
  sessionStorage.setItem(tokenKey,d.token); showApp(d.usuario); msg.textContent="";
 }catch(err){msg.textContent=err.message;}
});
document.getElementById("consultar").addEventListener("click",async()=>{
 const msg=document.getElementById("resultMsg"), tbody=document.getElementById("rows"); msg.textContent="Consultando...";
 try{
  const r=await fetch(base+"/secure/saldos",{headers:{Authorization:"Bearer "+sessionStorage.getItem(tokenKey)}});
  const d=await r.json(); if(!r.ok) throw new Error(d.error||"Acceso denegado");
  tbody.innerHTML="";
  if(!d.saldos.length){tbody.innerHTML='<tr><td colspan="4">No existen saldos para este usuario.</td></tr>';}
  d.saldos.forEach(x=>{const tr=document.createElement("tr"); [x.titular,x.cuenta,x.saldo,x.moneda].forEach(v=>{const td=document.createElement("td");td.textContent=v??"";tr.appendChild(td)});tbody.appendChild(tr);});
  msg.textContent="Consulta realizada correctamente.";
 }catch(err){msg.textContent=err.message;}
});
document.getElementById("logout").addEventListener("click",()=>{sessionStorage.removeItem(tokenKey);location.reload();});