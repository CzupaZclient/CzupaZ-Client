using System;
using System.IO;
using System.Linq;
using System.Collections.Generic;
using System.IO.Compression;
using System.Net;
using System.Text.RegularExpressions;
using System.Windows.Forms;
using System.Threading.Tasks;
using System.Diagnostics;
using System.Runtime.InteropServices;
using System.Web.Script.Serialization;

static class First {
 public static string PathFor(string file){return Path.Combine(Pack.root,file);}
 public static string Read(string file){try{return File.ReadAllText(PathFor(file)).Trim();}catch{return "";}}
 public static void Write(string file,string data){Directory.CreateDirectory(Pack.root);File.WriteAllText(PathFor(file),data);}
 public static readonly string[] Names={"Standard","PvP","Survival","FPS Boost","Vanilla"};
 public static int Mode=Math.Max(0,Array.IndexOf(Names,Read("profile100.txt")));
 public static string Label(int i){return i==0?Names[Mode]:"Beta";}
 public static bool Pure(int i){return i==0&&Mode==4;}
 public static string Suffix(int i){return i!=0||Mode==0?"":"-"+Names[Mode].Replace(" ","");}
 public static bool Auto{get{return Read("updates100.txt")=="1";}}
 [StructLayout(LayoutKind.Sequential)] struct Mem{public uint size,load;public ulong total,available,page,unused,virt,free,extended;}
 [DllImport("kernel32.dll")]static extern bool GlobalMemoryStatusEx(ref Mem mem);
 static int total=Capacity();
 static int Capacity(){try{var m=new Mem{size=64};if(GlobalMemoryStatusEx(ref m))return (int)(m.total>>20);}catch{}return 8192;}
 public static int Budget(int mb){return mb<6000?2048:mb<11000?3072:mb<20000?4096:6144;}
 public static int Memory(int i){return Pack.Fabric(i)?Budget(total):2048;}
 public static void Seed(int i){
  if(i!=0||Mode==0||Pure(i))return;
  string file=Path.Combine(Game.Home(i),"czupaz-hud.properties");
  if(File.Exists(file))return;
  var ids=Mode==1?new[]{0,1,3,8,9,12,13,49}:Mode==2?new[]{2,4,12,15,20,29,31,40}:new[]{0,95,96,102,104,109,111};
  File.WriteAllLines(file,ids.Select(n=>"item"+n+"=1"));
 }
 public static string Host(string input){
  string value=input.Trim();var parts=value.Split(':');ushort port;
  if(value.Length>259||parts.Length>2||!Regex.IsMatch(parts[0],@"\A[a-zA-Z0-9][a-zA-Z0-9.\-]*\z")||Uri.CheckHostName(parts[0])==UriHostNameType.Unknown||
    (parts.Length==2&&(!Regex.IsMatch(parts[1],@"\A[0-9]{1,5}\z")||!ushort.TryParse(parts[1],out port)||port==0)))throw new IOException("Podaj domenę lub IPv4 i opcjonalnie port.");
  return value;
 }
 public static void Replace(string path,byte[] data){
  Directory.CreateDirectory(Path.GetDirectoryName(path));
  var tmp=path+"."+Guid.NewGuid()+".tmp";
  try{File.WriteAllBytes(tmp,data);if(File.Exists(path))File.Replace(tmp,path,path+"."+DateTime.UtcNow.Ticks+".bak");else File.Move(tmp,path);}
  finally{if(File.Exists(tmp))File.Delete(tmp);}
 }
 public static void Recover(int i){
  string path=Path.Combine(Mods.Folder(i),i==0?"CzupaZ-HUD-1.0.0-rc1.jar":"CzupaZ-HUD-2.7.2.jar");
  if(!File.Exists(path))return;
  using(var src=Pack.Resource("hud"+Pack.versions[i]+".jar"))using(var data=new MemoryStream()){
   src.CopyTo(data);var bytes=data.ToArray();
   if(new FileInfo(path).Length!=bytes.Length||!bytes.SequenceEqual(File.ReadAllBytes(path)))Replace(path,bytes);
  }
 }
 public static void Rollback(){
  if(Mode!=0)throw new IOException("Wybierz Standard.");
  var dir=Mods.Folder(0);
  var old=Path.Combine(dir,"CzupaZ-HUD-2.7.2.jar");
  var current=Path.Combine(dir,"CzupaZ-HUD-1.0.0-rc1.jar");
  if(File.Exists(current+".disabled"))current+=".disabled";
  if(!File.Exists(current)||File.Exists(old)||File.Exists(old+".disabled"))throw new IOException("Brak migracji do cofnięcia.");
  var backup=Directory.GetFiles(dir,"CzupaZ-HUD-2.7.2.jar.*.bak").OrderByDescending(x=>x).FirstOrDefault(x=>Pack.Hash(x,64)=="d62a1086a50099dde694f1efd0958251c40f28e39bf445aaa40af53e486d593f");
  if(backup==null)throw new IOException("Brak zweryfikowanej kopii modułu 2.8.3.");
  string archived=current+"."+DateTime.UtcNow.Ticks+".bak";
  File.Move(current,archived);
  try{File.Copy(backup,old+(backup.StartsWith(old+".disabled.")?".disabled":""));}
  catch{File.Move(archived,current);throw;}
 }
 public static void Check(int i){if(Pack.Fabric(i)&&!Pure(i))Scan(Mods.Folder(i));}
 public static void Scan(string dir){
  var files=new Dictionary<string,string>();var breaks=new List<Tuple<string,string>>();
  var json=new JavaScriptSerializer{MaxJsonLength=262144,RecursionLimit=48};
  foreach(string path in Directory.GetFiles(dir,"*.jar")){
   var name=Path.GetFileName(path);
   try{using(var f=File.OpenRead(path))using(var z=new ZipArchive(f,ZipArchiveMode.Read)){
    var entry=z.GetEntry("fabric.mod.json");if(entry==null||entry.Length>262144)continue;
    Dictionary<string,object> meta;
    using(var reader=new StreamReader(entry.Open()))meta=json.Deserialize<Dictionary<string,object>>(reader.ReadToEnd());
    object raw;if(meta==null||!meta.TryGetValue("id",out raw)||!(raw is string))continue;
    var id=(string)raw;
    if(files.ContainsKey(id))throw new IOException("Dwa mody o ID "+id+": "+files[id]+" i "+name+". Wyłącz jeden w Moje mody.");
    files.Add(id,name);
    if(meta.TryGetValue("breaks",out raw)&&raw is Dictionary<string,object>)
     foreach(var pair in (Dictionary<string,object>)raw)if((pair.Value as string)=="*")breaks.Add(Tuple.Create(name,pair.Key));
   }}catch(InvalidDataException){throw new IOException("Uszkodzone archiwum moda: "+name);}
   catch(ArgumentException){Boot.Note("Pominięto metadane "+name);}
   catch(InvalidOperationException){Boot.Note("Format metadanych "+name);}
  }
  foreach(var pair in breaks)if(files.ContainsKey(pair.Item2))throw new IOException("Konflikt Fabric: "+pair.Item1+" i "+files[pair.Item2]);
 }
 public static void Record(DateTime start,string id,int code){
  try{var log=Read("sessions100.txt").Split('\n').Where(x=>x.Trim()!="").Take(49);
  Write("sessions100.txt",start.ToLocalTime().ToString("dd.MM.yyyy HH:mm")+"    "+id+"    "+(int)(DateTime.UtcNow-start).TotalMinutes+" min    kod "+code+"\n"+string.Join("\n",log));}catch{Boot.Note("Brak zapisu statystyk");}
 }
}
partial class Window {
 bool hub,checking;double spin;
 string updateInfo="Sprawdzanie wydań w GitHub Releases";
 const string github="https://github.com/patrykstaniszewski112-collab/CzupaZ-Client/releases";
 void Hub(){
  T("Centrum",234,15,430,54,30,white,true);
  Btn("Wróć",917,23,130,38,()=>hub=false);
  Box(234,84,816,141,panel,16,stroke);
  T("PROFIL    /    "+version+"    •    "+First.Label(index),254,92,740,34,14,green,true);
  if(index==0){for(int i=0;i<5;i++){int k=i;Btn(First.Names[k],254+i*157,132,147,44,()=>{
   if(!Idle())return;First.Write("profile100.txt",First.Names[k]);First.Mode=k;LoadCamera();local=Mods.Local(index);ReadHud();status="Wybrano "+First.Label(index);},First.Mode==i);}}
  else T("Profile dostępne dla 1.21.11. Ta wersja jest w fazie Beta.",254,131,740,44,16,white);
  T("Oddzielne światy i ustawienia   /   Nowy profil • "+First.Memory(index)+" MB RAM   /   Standard zachowuje Twoje pliki",254,181,780,32,13,gray);
  Box(234,239,399,287,panel,16,stroke);Box(648,239,402,287,panel,16,stroke);
  T("Gra i narzędzia",254,249,351,40,19,white,true);
  Btn("Konto Microsoft",254,298,173,42,Account);Btn("Szybkie wejście",437,298,175,42,Server);
  Btn("Napraw profil",254,350,173,42,Repair);Btn("Sprawdź mody",437,350,175,42,ScanProfile);
  Btn("Import HUD",254,402,173,42,()=>Transfer(true));Btn("Eksport HUD",437,402,175,42,()=>Transfer(false));
  Btn("Zrzuty ekranu",254,454,173,42,Gallery);
  Btn("Historia Prism",437,454,175,42,()=>MessageBox.Show(this,First.Read("sessions100.txt")==""?"Brak sesji.":string.Join("\n",First.Read("sessions100.txt").Split('\n').Take(12)),"Czas procesu Prism • ostatnie sesje"));
  T("First Release    /    1.0.0 RC1",668,249,360,40,19,white,true);
  T("Profile, diagnostyka i peleryna premierowa",668,292,363,29,14,gray);
  T(updateInfo,668,330,363,42,14,green,true);
  Btn("Sprawdź",668,386,171,44,()=>Updates(true));Btn("Wydania",849,386,181,44,()=>Process.Start(github));
  Btn(First.Auto?"Sprawdzanie przy starcie • tak":"Sprawdzanie przy starcie • nie",668,442,362,44,()=>{First.Write("updates100.txt",First.Auto?"0":"1");if(First.Auto)Updates(false);},First.Auto);
  if(index==0&&!First.Pure(index)){
   Btn("Damage Tilt • "+camera[0]+"%",234,536,205,39,()=>Camera(0));
   Btn("Bobbing • "+camera[1]+"%",449,536,190,39,()=>Camera(1));
  }
  if(index==0&&!First.Pure(index))Btn(streamer?"Streamer HUD • tak":"Streamer HUD • nie",649,536,191,39,()=>{
   if(!Idle())return;Directory.CreateDirectory(Game.Home(0));if(streamer)File.Delete(PrivacyFile);else File.WriteAllText(PrivacyFile,"1");streamer=!streamer;
   MessageBox.Show(this,"Po restarcie gry ustawienie dotyczy nicku w menu, informacji CzupaZ na HUD i pozycji w Clean F3. Czat, TAB, serwery i zwykłe F3 mogą nadal ujawniać dane.","Streamer HUD");
  },streamer);
  if(index==0&&First.Mode==0)Btn("Powrót do 2.8.3",850,536,180,39,()=>{
   if(!Idle()||MessageBox.Show(this,"Przywrócić poprzedni moduł gry ze zweryfikowanej kopii? Po zakończeniu użyj starego skrótu CzupaZ 2.8.3. Graj w RC1 ponownie zaktualizuje moduł. Ustawienia pozostaną bez zmian.","Standard",MessageBoxButtons.YesNo)!=DialogResult.Yes)return;
   try{First.Rollback();MessageBox.Show(this,"Przywrócono moduł. Uruchom poprzednią instalację CzupaZ 2.8.3.");Close();}catch(Exception ex){MessageBox.Show(this,ex.Message);}
  });
  if(status!="")T(status,235,630,805,20,12,gray);
  Btn("Nagrywanie • ReplayMod",234,588,251,43,Replay);
  Btn("Przywróć HUD",498,588,195,43,Restore);
  Btn("GRAJ",806,588,244,43,()=>Run(true),true);
 }
 bool streamer;
 string PrivacyFile{get{return Path.Combine(Game.Home(0),"czupaz-streamer.on");}}
 int[] camera={100,100};
 string CameraFile{get{return Path.Combine(Game.Home(0),"czupaz-camera.txt");}}
 void LoadCamera(){streamer=File.Exists(PrivacyFile);
  camera=new[]{100,100};
  try{var lines=File.ReadAllLines(CameraFile);for(int i=0;i<2;i++)camera[i]=Math.Max(0,Math.Min(100,int.Parse(lines[i])));}catch{}
 }
 void Camera(int i){
  if(!Idle())return;camera[i]=(camera[i]+25)%125;
  Directory.CreateDirectory(Game.Home(0));File.WriteAllLines(CameraFile,camera.Select(x=>x.ToString()));
  status="Zapisano ustawienia kamery.";
 }
 bool Idle(){if(!active&&!busy)return true;MessageBox.Show(this,"Zamknij najpierw grę i Prism.");return false;}
 void Repair(){if(Idle()){
  if(First.Pure(index)){status="Vanilla • pliki gry obsługuje Prism.";return;}
  if(MessageBox.Show(this,"Sprawdzić pakiet i odtworzyć brakujące lub uszkodzone pliki CzupaZ? Zmienione pliki zachowam jako .bak.","Napraw profil",MessageBoxButtons.YesNo)!=DialogResult.Yes)return;
  hub=false;Navigate(0);Run(false,null,true);
 }}
 async void ScanProfile(){
  if(First.Pure(index)||!Pack.Fabric(index)){status="Skaner wymaga Fabric.";return;}
  Lock(true);try{Pack.Prepare(index);await Task.Run(()=>First.Check(index));status="Brak duplikatów ID i bezwarunkowych konfliktów w głównych plikach Fabric.";}
  catch(Exception e){MessageBox.Show(this,e.Message);}finally{Lock(false);}
 }
 async void Account(){
  if(!Idle())return;
  if(MessageBox.Show(this,"W Prism wybierz Konta → Zarządzaj kontami → Dodaj Microsoft. Po zalogowaniu zamknij Prism i wybierz GRAJ.","Konto Microsoft • Prism",MessageBoxButtons.OKCancel)!=DialogResult.OK)return;
  Lock(true);try{await Task.Run(()=>Bridge.Install(Progress,System.Threading.CancellationToken.None));Process.Start(new ProcessStartInfo(Bridge.Exe,"-d \""+Bridge.Data+"\""){WorkingDirectory=Path.GetDirectoryName(Bridge.Exe),UseShellExecute=false});status="Po zalogowaniu zamknij Prism.";}
  catch(Exception e){MessageBox.Show(this,e.Message);}finally{Lock(false);}
 }
 void Server(){
  if(!Idle())return;
  using(var dialog=new Form{Text="Ulubiony serwer • domena lub IP:port",StartPosition=FormStartPosition.CenterParent,ClientSize=new System.Drawing.Size(399,112),FormBorderStyle=FormBorderStyle.FixedDialog,MaximizeBox=false,MinimizeBox=false}){
   var field=new TextBox{Left=18,Top=18,Width=360,Text=First.Read("favorite100.txt")};
   var go=new Button{Text="Zapisz i graj",Left=212,Top=58,Width=166,Height=34,DialogResult=DialogResult.OK};
   dialog.Controls.Add(field);dialog.Controls.Add(go);dialog.AcceptButton=go;
   if(dialog.ShowDialog(this)!=DialogResult.OK)return;
   var host=First.Host(field.Text);First.Write("favorite100.txt",host);Run(true,host);
  }
 }
 void Restore(){
  if(!Idle()||First.Pure(index))return;var dir=Game.Home(index);
  var file=Directory.Exists(dir)?Directory.GetFiles(dir,"czupaz-hud.properties.*.bak").OrderByDescending(x=>x).FirstOrDefault():null;
  if(file==null){status="Brak kopii HUD.";return;}
  First.Replace(HudFile,File.ReadAllBytes(file));ReadHud();status="Przywrócono ostatnią kopię HUD.";
 }
 void Transfer(bool import){
  if(!Idle())return;if(First.Pure(index)){status="Vanilla nie używa HUD.";return;}
  using(FileDialog dialog=import?(FileDialog)new OpenFileDialog():new SaveFileDialog{FileName="HUD-"+version+".properties"}){
   dialog.Filter="CzupaZ HUD|*.properties";if(dialog.ShowDialog(this)!=DialogResult.OK)return;
   if(!import){if(!File.Exists(HudFile)){status="Najpierw zapisz HUD.";return;}File.Copy(HudFile,dialog.FileName,true);status="Wyeksportowano HUD.";return;}
   if(new FileInfo(dialog.FileName).Length>262144)throw new IOException("Za duży plik HUD.");
   var data=File.ReadAllLines(dialog.FileName);
   var pattern=@"^(item|scale|opacity|size|label|snap|rate|motion|style|alpha|x|y|aim)\d{1,3}=-?\d{1,5}$";
   var items=data.Where(s=>Regex.IsMatch(s,pattern)).ToArray();
   if(items.Length==0)throw new IOException("Brak ustawień HUD.");
   var keys=new HashSet<string>(items.Select(s=>s.Split('=')[0]));
   var old=File.Exists(HudFile)?File.ReadAllLines(HudFile):new string[0];
   First.Replace(HudFile,System.Text.Encoding.ASCII.GetBytes(string.Join("\n",old.Where(s=>!keys.Contains(s.Split('=')[0])).Concat(items))+"\n"));
   ReadHud();status="Zaimportowano HUD. Zachowano pozostałe ustawienia.";
  }
 }
 async void Updates(bool manual){
  if(checking)return;checking=true;updateInfo="Sprawdzam…";Invalidate();
  try{using(var client=new WebClient()){
   client.Headers["User-Agent"]="CzupaZ/1.0.0";
   var data=await client.DownloadStringTaskAsync("https://api.github.com/repos/patrykstaniszewski112-collab/CzupaZ-Client/releases/latest");
   var info=new JavaScriptSerializer().Deserialize<Dictionary<string,object>>(data);
   Version latest;if(!System.Version.TryParse(info["tag_name"].ToString().TrimStart('v'),out latest))throw new IOException();
   updateInfo="Ostatnie wydanie • "+latest;
   if(latest>=new Version(1,0,0)&&MessageBox.Show(this,"Dostępne wydanie "+latest+". Otworzyć GitHub Releases?","CzupaZ",MessageBoxButtons.YesNo)==DialogResult.Yes)Process.Start(github);
  }}catch(WebException e){var resp=e.Response as HttpWebResponse;updateInfo=resp!=null&&resp.StatusCode==HttpStatusCode.NotFound?"Brak publicznego wydania":"Brak połączenia z GitHub";}
  catch{updateInfo="Nie można odczytać wydania";}finally{checking=false;if(!IsDisposed){if(!hub&&manual)status=updateInfo;Invalidate();}}
 }
 void Gallery(){
  var dir=Path.Combine(Game.Home(index),"screenshots");Directory.CreateDirectory(dir);
  var files=new DirectoryInfo(dir).GetFiles("*.png").OrderByDescending(f=>f.LastWriteTimeUtc).ToArray();
  if(files.Length==0){MessageBox.Show(this,"Brak zrzutów w tym profilu. Zrób zdjęcie w grze klawiszem F2.");return;}
  using(var viewer=new Form{Text="CzupaZ  /  Zrzuty ekranu",Width=Math.Min(1060,Width),Height=Math.Min(680,Height),StartPosition=FormStartPosition.CenterParent,BackColor=System.Drawing.Color.FromArgb(16,24,39)}){
   var list=new ListBox{Dock=DockStyle.Left,Width=218,BackColor=System.Drawing.Color.FromArgb(24,26,31),ForeColor=System.Drawing.Color.White,BorderStyle=BorderStyle.None,IntegralHeight=false};
   var pic=new PictureBox{Dock=DockStyle.Fill,SizeMode=PictureBoxSizeMode.Zoom};
   var folder=new Button{Dock=DockStyle.Bottom,Height=40,Text="Otwórz folder",ForeColor=System.Drawing.Color.White,FlatStyle=FlatStyle.Flat};
   folder.Click+=(s,e)=>Process.Start("explorer.exe","\""+dir+"\"");
   viewer.Controls.Add(pic);viewer.Controls.Add(list);viewer.Controls.Add(folder);
   list.Items.AddRange(files.Select(f=>f.Name).ToArray());
   list.SelectedIndexChanged+=(s,e)=>{
    if(pic.Image!=null){pic.Image.Dispose();pic.Image=null;}
    if(list.SelectedIndex<0)return;
    var file=files[list.SelectedIndex];viewer.Text="CzupaZ  /  "+file.Name;
    try{if(file.Length>67108864)throw new IOException();
     using(var img=System.Drawing.Image.FromFile(file.FullName)){
      if((long)img.Width*img.Height>40000000)throw new IOException();
      pic.Image=new System.Drawing.Bitmap(img);
     }
    }catch{viewer.Text="Nie można wyświetlić pliku "+file.Name;}
   };
   list.SelectedIndex=0;viewer.ShowDialog(this);if(pic.Image!=null)pic.Image.Dispose();
  }
 }
 void Replay(){if(index!=0||First.Pure(index)){status="Wybierz 1.21.11 Fabric.";return;}tab=2;Navigate(1);search.Text="ReplayMod";Search();}
}
