using System;
using System.IO;
using System.IO.Compression;
using System.Linq;
using System.Diagnostics;
using System.Web.Script.Serialization;
using Map=System.Collections.Generic.Dictionary<string,object>;
class Official {
 public static string root=Bridge.Data;
 static JavaScriptSerializer Json(){return new JavaScriptSerializer{MaxJsonLength=32000000};}
 static Map Read(string text){return Json().Deserialize<Map>(text);}
 static void Download(string url,string dest,string hash){
 Directory.CreateDirectory(Path.GetDirectoryName(dest));
 if(File.Exists(dest)){
 if(Pack.Hash(dest,64)==hash)return;
 throw new IOException("Inna wersja pliku na dysku. Nie nadpisano "+dest);
 }
 try{Pack.Get(url,dest,hash);}catch(System.Net.WebException){
 if(!url.StartsWith("https://maven.minecraftforge.net/"))throw;
 Pack.Get(url.Replace("https://maven.minecraftforge.net/","https://maven.creeperhost.net/"),dest,hash);
 }
 }
 public static string Prepare(int i,Action<string> report){
 string v=Pack.versions[i],ver=Path.Combine(root,"versions",v,v),lib=Path.Combine(root,"libraries");
 string[] jsonIds={"4d5135cf09ae5cffc9af649d7a5ab24934ebca7b","d546f1707a3f2b7d034eece5ea2e311eda875787","832d95b9f40699d4961394dcf6cf549e65f15dc5"};
 string[] metadata={"2064b6bf20c19f8360ca1e63aaf1c5e8f52b96a0a23267b76fb3a6199dd74bc3","341af5f47a6b5bc137bfe681f4f3533e081041290aabbf9d7ebeae9881de768f","56dac2e1caa872d7e37a7b5523056cd812dca94f912ad2bd652817bee60edca4"};
 string[] client={"1473c9489ac50fda3c435049a76a70d61a10b8610db27f5ba9d8756b686cd3bd","14f0d96d1a56fb4f5c3b2233d00699525893fe5ce3dcf181e7de59120595d298","8ada07da5ee77dad3527bd7278fbd05ee1fc8a597813b216a871a2d7d64cc64f"};
 report("Minecraft "+v+"  /  Pliki gry");
 string json=ver+".json";
 Download("https://piston-meta.mojang.com/v1/packages/"+jsonIds[i]+"/"+v+".json",json,metadata[i]);
 string[] cid={"ba2df812c2d12e0219c489c4cd9a5e1f0760f5bd","3870888a6c3d349d3771a3e9d16c9bf5e076b908","0f275bc1547d01fa5f56ba34bdc87d981ee12daf"};
 Download("https://piston-data.mojang.com/v1/objects/"+cid[i]+"/client.jar",ver+".jar",client[i]);
 Map profile;
 if(i==0){using(var r=new StreamReader(Pack.Resource("fabricprofile")))profile=Read(r.ReadToEnd());}
 else{
 string spec=v+"-"+Pack.loaders[i]+(i==1?"-1.8.9":""),prefix="net/minecraftforge/forge/"+spec+"/forge-"+spec;
 string installer=Path.Combine(Pack.root,spec+".jar"),hash=i==1?"f9fdf4945ca02d73ec6cc46300942f4e199e4add068877d517157b3677563656":"ea7c33ba95e3993a98d0e9e38168c0759ec323a18675a71d938e1f3f70e6e8e7";
 report("Forge  /  "+Pack.loaders[i]);
 Download("https://maven.minecraftforge.net/"+prefix+"-installer.jar",installer,hash);
 using(var z=new ZipArchive(File.OpenRead(installer),ZipArchiveMode.Read)){
 using(var r=new StreamReader(z.GetEntry(i==1?"install_profile.json":"version.json").Open())){
 var obj=Read(r.ReadToEnd());profile=i==1?(Map)obj["versionInfo"]:obj;
 }
 string target=Path.Combine(lib,prefix+".jar");Directory.CreateDirectory(Path.GetDirectoryName(target));
 if(!File.Exists(target)){
 string tmp=target+"."+Guid.NewGuid().ToString("N");
 using(var input=z.GetEntry(i==1?"forge-"+spec+"-universal.jar":"maven/"+prefix+".jar").Open())using(var output=File.Create(tmp))input.CopyTo(output);
 File.Move(tmp,target);
 }
 }}
 using(var r=new StreamReader(Pack.Resource("libraries.txt"))){
 string line;while((line=r.ReadLine())!=null){
 var m=line.Split(new[]{'|'});if(m[0]!=v)continue;
 report("Biblioteki  /  "+Path.GetFileName(m[1]));
 Download(m[2],Path.Combine(lib,m[1]),m[3]);
 }}
 var id="CzupaZ-"+v+"-"+Pack.loaders[i];profile["id"]=id;
 string file=Path.Combine(root,"versions",id,id+".json");
 Directory.CreateDirectory(Path.GetDirectoryName(file));
 if(!File.Exists(file))File.WriteAllText(file,Json().Serialize(profile));
 return id;
 }
}
