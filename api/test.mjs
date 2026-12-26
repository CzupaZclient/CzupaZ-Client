import {DatabaseSync} from "node:sqlite";
import {readFileSync} from "node:fs";
import assert from "node:assert/strict";
import worker,{handle,proof,valid} from "./worker.mjs";
const db=new DatabaseSync(":memory:");
const ok={limit:()=>({success:true})};
const env={READS:ok,WRITES:ok,DB:{prepare(q){const stmt={get:(...a)=>db.prepare(q).get(...a),run:(...a)=>db.prepare(q).run(...a),all:(...a)=>db.prepare(q).all(...a)};return {first:()=>stmt.get(),run:()=>stmt.run(),bind(...v){return {first:()=>stmt.get(...v),run:()=>stmt.run(...v),all:()=>({results:stmt.all(...v)})}}}},batch:a=>a.map(s=>s.run())}};
delete env.READS;delete env.WRITES;const ctx={waitUntil(p){p.catch(e=>{throw e})}};const req=new Request("https://test/health");assert.equal((await worker.fetch(req,{},ctx)).status,503);assert.deepEqual(await (await worker.fetch(req,env,ctx)).json(),{service:"CzupaZ",version:1});
const id="a".repeat(32),name="Tester",random="a".repeat(64),code="BABABABABA";
let profile={id,name};
let expected;
const post=async(path,payload)=>{
 const body=JSON.stringify(payload);
 return handle(new Request("https://test/"+path,{method:"POST",headers:{"content-type":"application/json","content-length":Buffer.byteLength(body)},body}),env,async url=>{
 assert.equal(url,"https://sessionserver.mojang.com/session/minecraft/hasJoined?username=Tester&serverId="+expected);
 return Response.json(profile);
 });
};
async function begin(code){
 const {challenge}=await (await post("begin",{id,name,code})).json();
 expected=await proof(challenge,random);
 return {challenge,random};
}
const look=async()=> (await (await post("lookup",{ids:[id]})).json()).outfits;
assert(!valid("iAAAAAAAAA"));assert(!valid("AAAAAAAAVA"));assert(valid(code));
assert.equal((await post("lookup",{ids:Array(65).fill(id)})).status,400);
assert.equal((await post("begin",{id,name,code:"../"})).status,400);
const once=await begin(code);assert.equal((await post("finish",once)).status,200);
assert.equal((await post("finish",once)).status,409);
assert.equal((await look())[id],code);
profile.id="b".repeat(32);assert.equal((await post("finish",await begin("delete"))).status,403);
assert.equal((await look())[id],code);profile.id=id;
assert.equal((await post("finish",await begin("delete"))).status,200);assert.deepEqual(await look(),{});
const late=await begin(code);db.exec("UPDATE pending SET expires=0");
assert.equal((await post("finish",late)).status,409);
await worker.scheduled({},env);assert.equal(db.prepare("SELECT count(*) n FROM pending").get().n,0);
console.log("OK SQLite publish/read/replay/wrong account/removal/limits/expiry");
