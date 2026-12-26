// CzupaZ 2.8.2 - Cloudflare Worker. Attach one D1 database named DB.
let ready, cleanupAt=0, windowId=-1;
const hits=new Map();
// Approximate, per-isolate limits. No IPs persisted in D1.
function limiter(prefix,max){
 return {limit({key}){
  const minute=Math.floor(Date.now()/60000);
  if(minute!==windowId){windowId=minute;hits.clear()}
  const id=prefix+key;
  if(hits.size>=10000&&!hits.has(id))return {success:false};
  const n=(hits.get(id)||0)+1;
  hits.set(id,n);
  return {success:n<=max};
 }};
}
const reads=limiter('r',60),writes=limiter('w',20);
async function setup(db){
 const sql=["CREATE TABLE IF NOT EXISTS outfits (\n id TEXT PRIMARY KEY, code TEXT NOT NULL, expires INTEGER NOT NULL\n)", "CREATE INDEX IF NOT EXISTS outfits_exp ON outfits(expires)", "CREATE TABLE IF NOT EXISTS pending (\n challenge TEXT PRIMARY KEY, id TEXT NOT NULL, name TEXT NOT NULL, code TEXT NOT NULL, expires INTEGER NOT NULL\n)", "CREATE INDEX IF NOT EXISTS pending_exp ON pending(expires)"];
 await db.batch(sql.map(s=>db.prepare(s)));
}
const uuid=/^[a-f0-9]{32}$/;
const nonce=/^[a-f0-9]{64}$/;
export function valid(code){
 if(typeof code!=="string"||code.length!==10)return false;
 return [39,36,30,24,20].every((n,i)=>{
  const k=code.charCodeAt(2*i)-65,c=code.charCodeAt(2*i+1)-65;
  return k>=0&&k<=n&&c>=0&&c<=36;
 });
}
const reply=(body,status=200)=>Response.json(body,{status,headers:{"cache-control":"no-store"}});
const hex=b=>Array.from(new Uint8Array(b),v=>v.toString(16).padStart(2,"0")).join("");
export async function proof(challenge,random){
 const bytes=new TextEncoder().encode("CzupaZ-v1/"+challenge+"/"+random);
 return hex(await crypto.subtle.digest("SHA-256",bytes)).slice(0,40);
}
const bad=(status=400)=>reply({ok:false},status);
export async function handle(request,env,verify=fetch){
 const path=new URL(request.url).pathname;
 if(path==="/health"&&request.method==="GET"){
  await env.DB.prepare("SELECT id FROM outfits LIMIT 1").first();
  return reply({service:"CzupaZ",version:1});
 }
 if(request.method!=="POST"||!["/lookup","/begin","/finish"].includes(path))return bad(404);
 if(request.headers.get("content-type")!=="application/json")return bad(415);
 const limit=path==="/lookup"?(env.READS||reads):(env.WRITES||writes);
 if(!(await limit.limit({key:request.headers.get("cf-connecting-ip")||"unknown"})).success)return bad(429);
 const length=Number(request.headers.get("content-length"));
 if(!length||length>4096)return bad(413);
 const data=await request.json().catch(()=>null);
 if(!data||typeof data!=="object")return bad();
 const now=Math.floor(Date.now()/1000),db=env.DB;
 if(path==="/lookup"){
  const ids=data.ids;
  if(!Array.isArray(ids)||ids.length===0||ids.length>64||!ids.every(v=>typeof v==="string"&&uuid.test(v)))return bad();
  const sql="SELECT id,code FROM outfits WHERE expires>? AND id IN ("+ids.map(()=>"?").join(",")+")";
  const {results}=await db.prepare(sql).bind(now,...ids).all();
  return reply({outfits:Object.fromEntries(results.filter(r=>valid(r.code)).map(r=>[r.id,r.code]))});
 }
 if(path==="/begin"){
  const {name,id,code}=data;
  if(typeof name!=="string"||!/^[a-zA-Z0-9_]{1,16}$/.test(name)||typeof id!=="string"||!uuid.test(id)||!(code==="delete"||valid(code)))return bad();
  const challenge=hex(crypto.getRandomValues(new Uint8Array(32)));
  await db.prepare("INSERT INTO pending VALUES(?,?,?,?,?)").bind(challenge,id,name,code,now+90).run();
  return reply({challenge});
 }
 const {challenge,random}=data;
 if(typeof challenge!=="string"||typeof random!=="string"||!nonce.test(challenge)||!nonce.test(random))return bad();
 const item=await db.prepare("DELETE FROM pending WHERE challenge=? AND expires>? RETURNING id,name,code").bind(challenge,now).first();
 if(!item)return bad(409);
 const serverId=await proof(challenge,random);
 const res=await verify("https://sessionserver.mojang.com/session/minecraft/hasJoined?username="+item.name+"&serverId="+serverId,
   {redirect:"error",signal:AbortSignal.timeout(8000),headers:{"Cache-Control":"no-cache"}});
 if(res.status!==200)return bad(res.status===204?403:502);
 const user=await res.json();
 if(user.id!==item.id||typeof user.name!=="string"||user.name.toLowerCase()!==item.name.toLowerCase())return bad(403);
 if(item.code==="delete")await db.prepare("DELETE FROM outfits WHERE id=?").bind(item.id).run();
 else await db.prepare("INSERT OR REPLACE INTO outfits VALUES(?,?,?)").bind(item.id,item.code,now+2592000).run();
 return reply({ok:true});
}
const worker={
 async fetch(req,env,ctx){
  if(!env.DB)return reply({error:"Bind a D1 database as DB"},503);
  try{
   if(!ready)ready=setup(env.DB).catch(err=>{ready=null;throw err});
   await ready;
   const now=Date.now();
   if(now>=cleanupAt){
    cleanupAt=now+3600000;
    ctx.waitUntil(worker.scheduled(null,env));
   }
   const url=new URL(req.url);
   if(req.method==="GET"&&url.pathname==="/")return Response.redirect(url.origin+"/health",302);
   return await handle(req,env);
  }catch{return bad(503)}
 },
 async scheduled(event,env){
  const now=Math.floor(Date.now()/1000);
  await env.DB.batch(["pending","outfits"].map(t=>env.DB.prepare("DELETE FROM "+t+" WHERE expires<=?").bind(now)));
 }
};
export default worker;
