using System;
using System.IO;
using System.IO.Compression;
class FirstTests{
 static void Test(bool ok,string name){if(!ok)throw new Exception(name);Console.WriteLine("OK "+name);}
 static void Jar(string file,string json){using(var f=File.Create(file))using(var z=new ZipArchive(f,ZipArchiveMode.Create))using(var w=new StreamWriter(z.CreateEntry("fabric.mod.json").Open()))w.Write(json);}
 static void Error(Action f,string match){try{f();throw new Exception("accepted "+match);}catch(IOException e){Test(e.Message.Contains(match),match);}}
 static void Main(string[] args){
  var path=Path.Combine(Path.GetTempPath(),"Łódź ąę "+Guid.NewGuid());Pack.root=path;
  try{
   Test(First.Budget(8192)==3072&&First.Budget(4000)==2048&&First.Budget(32768)==6144,"RAM");
   for(int i=0;i<5;i++){
    First.Mode=i;Bridge.Instance(0);First.Seed(0);
    var meta=File.ReadAllText(Path.Combine(Pack.Dir(0),"mmc-pack.json"));
    Test(meta.Contains("fabric-loader")==(i!=4)&&File.Exists(Path.Combine(Game.Home(0),"czupaz-hud.properties"))==(i>0&&i!=4),First.Label(0));
   }
   Test(Directory.GetDirectories(Path.Combine(path,"data","instances")).Length==5,"isolated");
   First.Mode=1;var dir=Mods.Folder(0);var a=Path.Combine(dir,"a.jar");var b=Path.Combine(dir,"b.jar");
   Jar(a,"{\"id\":\"a\",\"breaks\":{\"b\":\"*\"}}");First.Scan(dir);
   Jar(b,"{\"id\":\"a\"}");Error(()=>First.Scan(dir),"Dwa mody");
   Jar(b,"{\"id\":\"b\"}");Error(()=>First.Scan(dir),"Konflikt");
   File.WriteAllText(b,"broken");Error(()=>First.Scan(dir),"Uszkodzone");
   File.Move(b,b+".disabled");First.Scan(dir);
   Test(First.Host("mc.example.org:25565")=="mc.example.org:25565","server");Error(()=>First.Host("-d wrong"),"domenę");Error(()=>First.Host("mc.net:99999"),"domenę");
   Game.Hud(0);var hud=Path.Combine(dir,"CzupaZ-HUD-1.0.0-rc1.jar");var hash=Pack.Hash(hud,64);File.WriteAllText(hud,"broken");First.Recover(0);Test(Pack.Hash(hud,64)==hash&&Directory.GetFiles(dir,"*.bak").Length==1,"backup & restore");
   First.Record(DateTime.UtcNow,Pack.Id(0),0);Test(First.Read("sessions100.txt").Contains("PvP"),"history");
   if(args.Length>0){
    First.Mode=0;var old=Path.Combine(Mods.Folder(0),"CzupaZ-HUD-2.7.2.jar");File.Copy(args[0],old);
    Game.Hud(0);Test(!File.Exists(old),"2.8.3 migration");First.Rollback();Test(Pack.Hash(old,64)==Pack.Hash(args[0],64),"verified rollback");
   }
  }finally{if(Directory.Exists(path))Directory.Delete(path,true);}
 }
}
