using System;
using System.IO;
using System.IO.Compression;
using System.Windows.Forms;
using System.Threading;
using System.Threading.Tasks;
using System.Diagnostics;
using System.Drawing;
using System.Linq;
using System.Net;
class Bridge {
 const string sha="5bbcca31731ec5e267e8492899f51f983b4ee2ba79e220d1ba467c651073e593";
 const string release="https://github.com/PrismLauncher/PrismLauncher/releases/download/12.0.0/PrismLauncher-Windows-MinGW-w64-Portable-12.0.0.zip";
 public static string Data{get{return Path.Combine(Pack.root,"data");}}
 static string Folder{get{return Path.Combine(Pack.root,"Prism");}}
 public static string Exe{get{return Path.Combine(Folder,"prismlauncher.exe");}}
 public static bool Installed{get{return File.Exists(Exe);}}
 static void Extract(string archive,string dir,CancellationToken cancel){
 string stage=dir+"-"+Guid.NewGuid().ToString("N");Directory.CreateDirectory(stage);
 try{
 using(var zip=new ZipArchive(File.OpenRead(archive),ZipArchiveMode.Read)){
 foreach(var e in zip.Entries){
 cancel.ThrowIfCancellationRequested();
 var dest=Path.GetFullPath(Path.Combine(stage,e.FullName));
 if(!dest.StartsWith(Path.GetFullPath(stage)+Path.DirectorySeparatorChar,StringComparison.OrdinalIgnoreCase))throw new IOException("Nieprawidłowa ścieżka archiwum.");
 if(e.Name.Length==0){Directory.CreateDirectory(dest);continue;}
 Directory.CreateDirectory(Path.GetDirectoryName(dest));
 using(var input=e.Open())using(var output=File.Create(dest))input.CopyTo(output);
 }}
 if(!File.Exists(Path.Combine(stage,"prismlauncher.exe")))throw new IOException("Brak komponentu uruchamiania.");
 Directory.Move(stage,dir);
 }finally{if(Directory.Exists(stage))Directory.Delete(stage,true);}
 }
 public static void Install(Action<string> report,CancellationToken cancel,bool repair=false){
 Directory.CreateDirectory(Data);
 if(!Installed){
 if(repair&&Directory.Exists(Folder))Directory.Move(Folder,Folder+"."+DateTime.UtcNow.Ticks+".bak");
 if(Directory.Exists(Folder))throw new IOException("Niepełny folder Prism. Zmień jego nazwę w %LOCALAPPDATA%\\CzupaZ i ponów próbę.");
 string zip=Path.Combine(Pack.root,"prism-12.zip"),part=zip+".part";
 if(!File.Exists(zip)||Pack.Hash(zip,64)!=sha){
 report("Pobieranie Prism Portable z GitHub…");
 var req=(HttpWebRequest)WebRequest.Create(release);req.UserAgent="CzupaZClient/1.0.0";req.Timeout=30000;req.ReadWriteTimeout=30000;
 using(var response=req.GetResponse())using(var s=response.GetResponseStream())using(var file=File.Create(part)){
 var buf=new byte[81920];int n;long total=0,last=0;
 while((n=s.Read(buf,0,buf.Length))>0){
 cancel.ThrowIfCancellationRequested();file.Write(buf,0,n);total+=n;
 if(total-last>=524288){last=total;report("Prism Portable  /  "+(total/1048576.0).ToString("0.0")+" MB");}
 }}
 if(Pack.Hash(part,64)!=sha)throw new IOException("Nieprawidłowa suma SHA-256 pakietu Prism.");
 if(File.Exists(zip))File.Delete(zip);File.Move(part,zip);
 }
 report("Rozpakowywanie plików startowych…");Extract(zip,Folder,cancel);File.Delete(zip);
 }
 string settings=Path.Combine(Data,"prismlauncher.cfg");
 if(!File.Exists(settings))File.WriteAllText(settings,"[General]\nLanguage=pl_PL\nApplicationTheme=dark\nIconTheme=flat_white\nAutomaticJavaSwitch=true\nAutomaticJavaDownload=true\nShowConsole=false\nShowConsoleOnError=true\nCloseAfterLaunch=false\nQuitAfterGameStop=true\n");
 for(int i=0;i<Pack.versions.Length;i++)Instance(i);
 }
 public static void Instance(int i){
 var dir=Pack.Dir(i);var v=Pack.versions[i];Pack.Prepare(i);
 string cfg=Path.Combine(dir,"instance.cfg"),meta=Path.Combine(dir,"mmc-pack.json");
 string intermediate=Pack.Fabric(i)?"{\"uid\":\"net.fabricmc.intermediary\",\"version\":\""+v+"\"},":"";
 string loader=Pack.Fabric(i)?"net.fabricmc.fabric-loader":"net.minecraftforge";
 if(First.Pure(i)&&!File.Exists(meta)) File.WriteAllText(meta,"{\"formatVersion\":1,\"components\":[{\"uid\":\"net.minecraft\",\"version\":\""+v+"\"}]}");
 if(!File.Exists(meta))File.WriteAllText(meta,"{\"formatVersion\":1,\"components\":[{\"uid\":\"net.minecraft\",\"version\":\""+v+"\"},"+intermediate+"{\"uid\":\""+loader+"\",\"version\":\""+Pack.loaders[i]+"\"}]}");
 if(!File.Exists(cfg))File.WriteAllText(cfg,"[General]\nInstanceType=OneSix\nname=CzupaZ "+v+" "+First.Label(i)+"\nOverrideMemory=true\nMinMemAlloc=512\nMaxMemAlloc="+First.Memory(i)+"\n");
 }
 public static ProcessStartInfo Command(int i){
 string args="-d \""+Data+"\""+" --launch "+Pack.Id(i);
 return new ProcessStartInfo(Exe,args){UseShellExecute=false,WorkingDirectory=Folder};
 }
}
partial class Window {
 bool active{get{return running!=null&&!running.HasExited;}}
 System.Threading.CancellationTokenSource download;
 Process running;
 async void Run(bool launch,string server=null,bool repair=false){
 if(busy)return;
 if(active){status="Trwa sesja. Zamknij grę lub ustawienia Prism przed kolejnym startem.";Invalidate();return;}
 download=new CancellationTokenSource();var ct=download.Token;
 Boot.Note("Przygotowanie "+version);Lock(true);status="Przygotowuję profil "+version+"…";Invalidate();
 try{
 await Task.Run(()=>{
 if(index==7)try{Pack.RequireLatest(Progress);}catch(IOException ex){Boot.Note("IAS: "+ex.Message);Progress("IAS niedostępny • używam konta Prism");}
 Bridge.Install(Progress,ct,repair);ct.ThrowIfCancellationRequested();

 if(First.Pure(index))return;
 First.Seed(index);
 if(repair)First.Recover(index);
 if(!launch&&!repair){Game.Setup(index,Progress,ct);First.Check(index);return;}
 Game.Hud(index);
 if(index==0&&File.Exists(Path.Combine(Mods.Folder(index),"fabric-api-0.141.7+1.21.11.jar.disabled"))&&File.Exists(Path.Combine(Mods.Folder(index),"CzupaZ-HUD-1.0.0-rc1.jar")))throw new Exception("Włącz Fabric API w Moje mody, aby uruchomić HUD.");
 Pack.Profile(index,t=>{ct.ThrowIfCancellationRequested();Progress(t);});
 First.Check(index);
 });ct.ThrowIfCancellationRequested();
 local=Mods.Local(index);
 if(!launch){status=repair?"Naprawa zakończona • pliki profilu sprawdzone.":First.Pure(index)?"Profil Vanilla gotowy.":index>=3?"Mody gotowe. Graj pobierze grę i środowisko Java.":"Pliki przygotowane. Kliknij Graj, aby uruchomić profil.";return;}
 Boot.Note("Start Prism");if(!First.Pure(index))WriteTheme();OpenEvents(true);var cmd=Bridge.Command(index);if(server!=null)cmd.Arguments+=" --server "+First.Host(server);running=Process.Start(cmd);var started=DateTime.UtcNow;var profile=Pack.Id(index);
 status="Start Minecraft "+version+"   /   Prism wymaga konta Microsoft z Minecraft Java.";
 running.Exited+=(sender,e)=>{
 if(!IsDisposed&&IsHandleCreated)BeginInvoke(new Action(()=>{
 First.Record(started,profile,((Process)sender).ExitCode);if(sender!=running)return;Boot.Note("Kod Prism "+((Process)sender).ExitCode);
 if(eventsView!=null&&!eventsView.IsDisposed)eventsView.Ended(running.ExitCode);
 status=((Process)sender).ExitCode!=0?"Błąd startu. Sprawdź konto i logi Prism.":"Proces startowy zakończony.";
 Invalidate();
 }));};
 running.EnableRaisingEvents=true;
 }catch(OperationCanceledException){status="Anulowano. Możesz wznowić pobieranie.";}catch(Exception e){Boot.Note("Błąd gry "+e.GetType().Name);Error(e);MessageBox.Show(this,e.Message,"CzupaZ • Uruchamianie gry");}finally{download.Dispose();download=null;Lock(false);}
 }
}
