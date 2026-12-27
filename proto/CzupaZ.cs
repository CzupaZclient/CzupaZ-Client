using System.Collections.Generic;
using System.Runtime.Serialization.Json;
using System.Drawing.Drawing2D;
using System.Text.RegularExpressions;
using System;
using System.IO;
using System.IO.Compression;
using System.Reflection;
using System.Net;
using System.Security.Cryptography;
using System.Diagnostics;
using System.Drawing;
using System.Drawing.Imaging;
using System.Windows.Forms;
using System.Threading.Tasks;
using System.Linq;

[assembly: AssemblyVersion("1.0.0.0")]
[assembly: AssemblyInformationalVersion("1.0.0-rc1")]
class Pack {
 public static string root=Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),"CzupaZ");
 public static string[] versions={"1.21.11"};
 public static string[] loaders={"0.20.1","11.15.1.2318","14.23.5.2860","0.20.1","0.20.1","0.20.1","0.20.1","0.20.1"};
 public static bool Fabric(int i){return i!=1&&i!=2;}
 public static void RequireLatest(Action<string> report){
 int i=7;Prepare(i);report("Sprawdzam IAS dla "+versions[i]);
 var known=Mods.Local(i);
 var old=known.FirstOrDefault(x=>x.id=="cudtvDnd");
 if(old!=null&&old.State(i)==1)return;
 if(old!=null&&old.State(i)==2)throw new IOException("Włącz IAS przed uruchomieniem.");
 var plan=new List<Item>();
 try{Mods.Resolve(i,new Item{id="cudtvDnd"},known,plan);}
 catch(WebException){throw new IOException("Nie udało się sprawdzić IAS na Modrinth. Sprawdź połączenie.");}
 catch(Exception){throw new IOException("Brak zgodnego IAS lub jego zależności dla "+versions[i]+". Wybierz 26.3.");}
 if(!plan.Any(t=>t.id=="cudtvDnd"))throw new IOException("Brak wymaganego IAS.");
 Mods.Install(i,plan,report);
 }
 public static Stream Resource(string n){
 var stream=Assembly.GetExecutingAssembly().GetManifestResourceStream(n);
 if(stream!=null)return stream;
 return File.OpenRead(Path.Combine(AppDomain.CurrentDomain.BaseDirectory,"Dane",n));}
 public static string Id(int i){return "CzupaZ-"+versions[i]+First.Suffix(i);}
 public static string Dir(int i){return Path.Combine(root,"data","instances",Id(i));}
 public static string Hash(string path,int len){
 using(HashAlgorithm alg=len==40?(HashAlgorithm)SHA1.Create():len==64?(HashAlgorithm)SHA256.Create():SHA512.Create())
 using(var file=File.OpenRead(path))return BitConverter.ToString(alg.ComputeHash(file)).Replace("-","").ToLowerInvariant();
 }
 public static void Get(string url,string path,string hash){
 Uri parsedUrl; if(!Uri.TryCreate(url,UriKind.Absolute,out parsedUrl)||parsedUrl.Scheme!="https"||!Regex.IsMatch(hash,@"\A(?:[a-fA-F0-9]{40}|[a-fA-F0-9]{64}|[a-fA-F0-9]{128})\z"))throw new IOException("Nieprawidłowy adres lub suma kontrolna.");
 if(File.Exists(path)&&Hash(path,hash.Length)==hash)return;
 string tmp=path+".part";
 using(var wc=new WebClient()){
 wc.Headers["User-Agent"]="CzupaZClient/1.0.0 (Windows)";
 wc.DownloadFile(url,tmp);
 }
 if(Hash(tmp,hash.Length)!=hash){File.Delete(tmp);throw new IOException("Niepoprawna suma kontrolna "+Path.GetFileName(path));}
 if(File.Exists(path))File.Replace(tmp,path,path+"."+DateTime.UtcNow.Ticks+".bak");else File.Move(tmp,path);
 }
 public static void Prepare(int i){Directory.CreateDirectory(Mods.Folder(i));}
 public static void Profile(int i,Action<string> report){
 Prepare(i);string v=versions[i],mods=Path.Combine(Dir(i),"minecraft","mods");
 using(var reader=new StreamReader(Resource("mods.txt"))){
 string line;
 while((line=reader.ReadLine())!=null){
 var m=line.Split(new char[] { '|' });if(m[0]!=v)continue;
 if(File.Exists(Path.Combine(mods,m[1]+".disabled"))){
 if(m[2].Contains("/cudtvDnd/"))throw new IOException("IAS jest wymagany. Przywróć plik IAS w folderze mods lub przenieś kopię .disabled.");
 if(m[2].Contains("/P7dR8mSH/"))throw new IOException("Włącz Fabric API dla IAS.");
 continue;}
 if(m[2].Contains("/cudtvDnd/")){
 foreach(var jar in Directory.GetFiles(mods,"*.jar")){
 string n=Path.GetFileName(jar);
 if(!n.Equals(m[1],StringComparison.OrdinalIgnoreCase)&&Regex.IsMatch(n,@"^(IAS-|InGameAccountSwitcher-)",RegexOptions.IgnoreCase))throw new IOException("Druga wersja IAS w mods. Przenieś poza folder: "+n);
 }}
 report("Sprawdzanie • "+m[1]);Get(m[2],Path.Combine(mods,m[1]),m[3]);
 }}
 }
 public static Bitmap Dress(Bitmap src,int style){
 Bitmap b=src.Clone(new Rectangle(0,0,64,64),PixelFormat.Format32bppArgb);
 if(style==0)return b;
 string[][] faces={
 new[]{"WGGGGGGW","KGGGGGGK","GGKKKKGG","G......G"},
 new[]{"Y..Y...Y","YYRYRYYY","OOOOOOOO"},
 new[]{"KKKKKKKK","A......A","K......K","A......A","A......A"}};
 string[] rows=faces[style-1];
 string keys="WGKYROA";int[] rgb={0xffffff,0x39bd42,0x10181b,0xffdb46,0xff3759,0xc17b18,0x42ebdb};
 for(int x=0;x<8;x++)for(int y=0;y<8;y++){
 int k=y<rows.Length?keys.IndexOf(rows[y][x]):-1;
 if(k>=0)b.SetPixel(40+x,8+y,Color.FromArgb(rgb[k]|unchecked((int)0xff000000)));
 if(style==1||style==3&&(x==3||x==4))b.SetPixel(40+x,y,style==1?Color.ForestGreen:Color.Black);
 foreach(int offset in new[]{32,48,56}){
 if(style<=2&&y<3)b.SetPixel(offset+x,8+y,style==1?Color.ForestGreen:Color.Gold);
 if(style==3&&offset!=56&&x>=2&&x<=5&&y<=5)b.SetPixel(offset+x,8+y,y>=3&&x>=3&&x<=4?Color.Turquoise:Color.Black);
 }}
 return b;
 }
}
public class Hit{public string title,project_id,author,icon_url;}
public class Results{public Hit[] hits;}
public class Digest{public string sha512;}
public class Jar{public string filename,url; public Digest hashes; public bool primary;}
public class Dep{public string project_id,dependency_type,version_id;}
public class Release{public string id,project_id,version_type;public string[] loaders,game_versions;public Jar[] files;public Dep[] dependencies;}
class Item{
 public string name,info,id,file,url,hash,icon;
 public bool preset;
 public string PathAt(int i){return Path.Combine(Mods.Folder(i),file);}
 public int State(int i){if(file==null)return 0;return File.Exists(PathAt(i))?1:File.Exists(PathAt(i)+".disabled")?2:0;}
}
class Mods {
 public static string Folder(int i){return Path.Combine(Pack.Dir(i),"minecraft","mods");}
 public static string Loader(int i){return Pack.Fabric(i)?"Fabric":"Forge";}
 public static T Parse<T>(Stream stream){return (T)new DataContractJsonSerializer(typeof(T)).ReadObject(stream);}
 public static T Fetch<T>(string route){
 var req=(HttpWebRequest)WebRequest.Create("https://api.modrinth.com/v2/"+route);
 req.UserAgent="CzupaZClient/1.0.0 (Windows)";req.Timeout=20000;req.ReadWriteTimeout=20000;
 using(var r=req.GetResponse())using(var stream=r.GetResponseStream())return Parse<T>(stream);
 }
 public static List<Item> Search(int i,string q){
 string facets="[[\"project_type:mod\"],[\"versions:"+Pack.versions[i]+"\"],[\"categories:"+Loader(i).ToLowerInvariant()+"\"],[\"client_side:required\",\"client_side:optional\"]]";
 return Fetch<Results>("search?limit=40&query="+Uri.EscapeDataString(q)+"&facets="+Uri.EscapeDataString(facets)).hits.Select(h=>new Item{name=h.title,icon=h.icon_url,id=h.project_id,info="Modrinth   /   "+h.author}).ToList();
 }
 static string Id(string s){if(s==null||!Regex.IsMatch(s,"^[a-zA-Z0-9_-]+$"))throw new Exception("Brak identyfikatora zależności.");return s;}
 public static List<Item> Local(int i){
 var list=new List<Item>();Directory.CreateDirectory(Folder(i));
 foreach(var res in new[]{"mods.txt","catalog.txt"})using(var rd=new StreamReader(Pack.Resource(res))){
 string row;while((row=rd.ReadLine())!=null){
 var m=row.Split(new char[] { '|' });if(m[0]!=Pack.versions[i])continue;
 list.Add(new Item{file=m[1],url=m[2],hash=m[3],id=m[2].Split(new char[] { '/' })[4],preset=m.Length==4,name=m.Length==4?m[1].Split(new char[] { '-' })[0]:m[4],info=m.Length==4?"Pakiet startowy":m[5]});
 }}
 foreach(var a in list)if(a.id=="cudtvDnd"){a.name="In-Game Account Switcher";a.info="Wymagany  •  Zmiana konta w menu gry";}
 foreach(var f in Directory.GetFiles(Folder(i))){
 string n=Path.GetFileName(f);if(n.EndsWith(".disabled"))n=n.Substring(0,n.Length-9);
 if(!n.EndsWith(".jar",StringComparison.OrdinalIgnoreCase)||list.Any(a=>a.file==n))continue;
 string meta=Path.Combine(Pack.Dir(i),n+".czid");
 list.Add(new Item{file=n,name=n.Substring(0,n.Length-4),info="Plik lokalny",id=File.Exists(meta)?File.ReadAllText(meta):null});
 }return list;
 }
 public static void Resolve(int i,Item it,List<Item> known,List<Item> plan,string exact=null){
 var existing=known.Concat(plan).FirstOrDefault(a=>a.id==it.id);
 if(existing!=null){
 if(existing.State(i)==2)throw new Exception("Włącz najpierw: "+existing.name);
 if(exact!=null&&(existing.url==null||!existing.url.Contains("/"+Id(exact)+"/")))throw new Exception("Sprawdź wymaganą wersję zależności na Modrinth: "+existing.name);
 if(existing.State(i)==1||plan.Contains(existing))return;
 it=existing;
 }
 if(plan.Count>=20)throw new Exception("Za dużo zależności.");
 if(it.url!=null){plan.Add(it);if(Pack.Fabric(i)&&!it.preset)Resolve(i,new Item{id="P7dR8mSH"},known,plan);return;}
 string v=Pack.versions[i],l=Loader(i).ToLowerInvariant();
 var all=exact==null?Fetch<Release[]>("project/"+Id(it.id)+"/version?loaders="+Uri.EscapeDataString("[\""+l+"\"]")+"&game_versions="+Uri.EscapeDataString("[\""+v+"\"]")+"&include_changelog=false"):new[]{Fetch<Release>("version/"+Id(exact))};
 var r=all.FirstOrDefault(x=>x.project_id==it.id&&x.game_versions.Contains(v)&&x.loaders.Contains(l)&&x.version_type=="release");
 if(r==null)throw new Exception("Brak stabilnego wydania dla "+v+" "+l+" • "+it.id);
 var f=r.files.OrderByDescending(x=>x.primary).First(x=>x.filename.EndsWith(".jar"));
 plan.Add(new Item{id=it.id,file=f.filename,url=f.url,hash=f.hashes.sha512,name=it.name??f.filename});
 foreach(var dep in r.dependencies??new Dep[0])if(dep.dependency_type=="required")Resolve(i,new Item{id=Id(dep.project_id)},known,plan,dep.version_id);
 }
 public static void Install(int i,List<Item> plan,Action<string> progress){
 var stage=Directory.CreateDirectory(Path.Combine(Pack.Dir(i),"download-"+Guid.NewGuid().ToString("N"))).FullName;
 try{
 foreach(var m in plan){
 var uri=new Uri(m.url);
 if(uri.Scheme!="https"||uri.Host!="cdn.modrinth.com"||!uri.AbsolutePath.StartsWith("/data/"+Id(m.id)+"/")||!Regex.IsMatch(m.hash,"^[a-f0-9]{128}$")||!Regex.IsMatch(m.file,@"^[a-zA-Z0-9_+\[\] .()-]+\.jar$")||m.State(i)!=0)throw new Exception("Nie można dodać pliku "+m.file);
 progress("Pobieranie  •  "+m.file);
 Pack.Get(m.url,Path.Combine(stage,m.file),m.hash);
 }
 foreach(var m in plan){
 File.WriteAllText(Path.Combine(Pack.Dir(i),m.file+".czid"),m.id);
 File.Move(Path.Combine(stage,m.file),m.PathAt(i));
 }
 }finally{Directory.Delete(stage,true);}
 }
}
partial class Window:Form{
 const int bg=0x0d0f15,panel=0x191c25,stroke=0x2a3040,white=0xf6f8fc,gray=0x9eaabe;
 int green{get{return SafeColor(first);}} int deep{get{return Blend(bg,green,.17);}}
 int index,style,page,tab,offset;
 string status="";
 bool busy;
 readonly string[] styles={"Oryginał","Żabka","Korona","Słuchawki"};
 Bitmap skin;Image logo;
 Bitmap[] scenes=new Bitmap[3];
 Graphics g;Point mouse=new Point(-1,-1);
 List<Tuple<Rectangle,Action>> clicks=new List<Tuple<Rectangle,Action>>();
 List<Item> local,remote=new List<Item>();
 TextBox search=new TextBox();
 string version{get{return Pack.versions[index];}}
 string loader{get{return Mods.Loader(index);}}
 Color C(int n){return Scene.C(n);}
 GraphicsPath Shape(int x,int y,int w,int h,int r){
 var p=new GraphicsPath();int d=r*2;
 p.AddArc(x,y,d,d,180,90);p.AddArc(x+w-d,y,d,d,270,90);p.AddArc(x+w-d,y+h-d,d,d,0,90);p.AddArc(x,y+h-d,d,d,90,90);p.CloseFigure();return p;
 }
 void Box(int x,int y,int w,int h,int c,int r=12,int border=-1){
 using(var path=Shape(x,y,w,h,r))using(var br=new SolidBrush(C(c))){
 g.FillPath(br,path);if(border>=0)using(var pen=new Pen(C(border)))g.DrawPath(pen,path);}
 }
 void T(string t,int x,int y,int w,int h,int size,int c=white,bool bold=false,bool center=false){
 using(var f=new Font("Segoe UI",size,bold?FontStyle.Bold:FontStyle.Regular,GraphicsUnit.Pixel))
 using(var b=new SolidBrush(C(c)))using(var sf=new StringFormat{Alignment=center?StringAlignment.Center:StringAlignment.Near,LineAlignment=StringAlignment.Center,FormatFlags=StringFormatFlags.NoWrap,Trimming=StringTrimming.EllipsisCharacter})
 g.DrawString(t,f,b,new RectangleF(x,y,w,h),sf);
 }
 void Line(int color,params int[] pts){
 var p=new Point[pts.Length/2];for(int i=0;i<p.Length;i++)p[i]=new Point(pts[i*2],pts[2*i+1]);
 using(var pen=new Pen(C(color),2){LineJoin=LineJoin.Round})g.DrawLines(pen,p);
 }
 void IconAt(int type,int x,int y,int c){
 var s=g.Save();g.TranslateTransform(x,y);
 if(type==7){using(var pen=new Pen(C(c),2)){g.DrawEllipse(pen,0,4,12,12);g.DrawEllipse(pen,8,4,12,12);}}
 if(type==6)Line(c,1,19,3,13,15,1,19,5,7,17,1,19);
 if(type==0)Line(c,0,9,10,1,20,9,18,9,18,19,12,19,12,13,8,13,8,19,2,19,2,9,0,9);
 if(type==1)for(int j=0;j<4;j++)Box(j%2*11,j/2*11,7,7,c,2);
 if(type==2)Line(c,0,5,6,1,9,4,12,4,15,1,21,5,18,10,16,9,16,19,5,19,5,9,3,10,0,5);
 if(type==3)Line(c,0,3,8,3,10,6,20,6,20,18,0,18,0,3);
 if(type==5)for(int row=0;row<3;row++){int cy=3+7*row;Line(c,0,cy,20,cy);Box(row==1?11:3,cy-3,6,6,c,3);}
 if(type==4){using(var pen=new Pen(C(c),2)){g.DrawEllipse(pen,0,0,19,19);g.DrawEllipse(pen,6,6,7,7);}}
 g.Restore(s);
 }
 bool Hit(int x,int y,int w,int h,Action a){var rect=new Rectangle(x,y,w,h);clicks.Add(Tuple.Create(rect,a));return rect.Contains(mouse)&&!busy;}
 void Btn(string t,int x,int y,int w,int h,Action a,bool on=false){
 bool hover=Hit(x,y,w,h,a);double k=Fade(x,y,hover);Box(x,y,w,h,Blend(on?green:0x24252d,on?0xebe4ff:0x383740,k),11,on?green:Blend(stroke,green,k));
 T(t,x,y,w,h,14,on?bg:white,true,true);
 }
 void Art(Image im,int x,int y,int w,int h,int r){
 var s=g.Save();using(var p=Shape(x,y,w,h,r))g.SetClip(p);
 g.InterpolationMode=InterpolationMode.HighQualityBicubic;g.PixelOffsetMode=PixelOffsetMode.Half;
 g.DrawImage(im,new Rectangle(x,y,w,h),0,0,im.Width,im.Height,GraphicsUnit.Pixel);g.Restore(s);
 }
 bool recovering;
 protected override void OnPaint(PaintEventArgs e){
 if(basic||recovering){base.OnPaint(e);return;}
 try{DrawWindow(e);}catch(Exception ex){Recover(ex);}
 }
 public void Recover(Exception ex){
 if(recovering)return;
 recovering=true;Boot.Note("Błąd interfejsu "+ex.ToString());
 BeginInvoke(new Action(()=>{
 if(IsDisposed)return;
 if(ticker!=null)ticker.Dispose();
 basic=true;search.Visible=false;clicks.Clear();MinimumSize=Size.Empty;
 WindowState=FormWindowState.Normal;BasicMode();CenterToScreen();
 status="Tryb prosty. "+ex.Message+Environment.NewLine+Boot.LogPath;
 Invalidate();
 }));
 }
 void DrawWindow(PaintEventArgs e){
 g=e.Graphics;
 if(page==0&&!hub&&!busy&&!versionsOpen&&banner!=null&&bannerZoom==zoom&&e.ClipRectangle.Left>=px+732*zoom&&e.ClipRectangle.Right<=px+947*zoom&&e.ClipRectangle.Top>=py+100*zoom&&e.ClipRectangle.Bottom<=py+400*zoom){
 var src=e.ClipRectangle;src.Offset(-(int)Math.Round(px+234*zoom),-(int)Math.Round(py+76*zoom));
 g.DrawImage(banner,e.ClipRectangle,src,GraphicsUnit.Pixel);
 g.TranslateTransform(px,py);g.ScaleTransform(zoom,zoom);Actor();return;}
  g.Clear(C(bg));g.TranslateTransform(px,py);g.ScaleTransform(zoom,zoom);g.SmoothingMode=SmoothingMode.AntiAlias;g.TextRenderingHint=System.Drawing.Text.TextRenderingHint.AntiAliasGridFit;clicks.Clear();if(page==0&&busy){Landing();return;}
 using(var b=new LinearGradientBrush(new Rectangle(0,0,204,650),C(0x151721),C(0x101119),90f))g.FillRectangle(b,0,0,204,650);Line(stroke,203,0,203,650);
 int lift=eco?0:(int)(12*Math.Pow(Math.Max(0,1-seconds*1.6),3)); Art(logo,17,18+lift,53,53,14);T("CzupaZ",80,18,118,32,22,white,true);T("CLIENT",81,49,60,17,11,gray,true);
 Box(142,47,38,21,deep,6);T("1.0.0",142,47,38,21,12,green,true,true);Line(stroke,20,83,182,83);
 Spotify();T("NAWIGACJA",27,94,130,20,11,gray,true);
 string[] nav={"Start","Mody","Garderoba","Folder gry","Studio","Moduły","Tekstury","Partnerstwa"};
 for(int j=0;j<8;j++){
 int n=j,y=j<3?122+j*52:j==3?500:j==4?452:j==6?548:j==7?596:278;
 bool hover=Hit(14,y,176,46,()=>Navigate(n));
 int col=page==n?green:hover?white:gray;
 double k=Fade(14,y,hover||page==n);if(k>0)Box(14,y,176,46,Blend(0x18191f,page==n?deep:stroke,k),11);if(page==n){Box(14,y+12,3,22,green,1);Line(green,169,y+19,173,y+23,169,y+27);}
 IconAt(n,30,y+13,col);T(nav[n],62,y,125,46,15,col,true);
 }
 if(page==0){Landing();return;}var motion=g.Save();g.TranslateTransform(0,(float)(transition*transition*10));T(page==0?"Centrum gry":nav[page],234,18,320,49,26,white,true);
 if(page==6)PackTabs();else if(page!=4&&page!=7)for(int j=0;j<Pack.versions.Length;j++){int n=j;Btn(Pack.versions[j],430+j*78,24,74,36,()=>Version(n),j==index);}else if(page==4)StudioTabs();
 if(page==1)Catalog();else if(page==2)Wardrobe();else if(page==5)HudPanel();else if(page==4)Studio();else if(page==6)TexturePage();else if(page==7)Partners();
 g.Restore(motion);Box(236,606,8,8,busy?0xffbe56:green,4);
 T(picking?"Szukaj po polsku lub po ID Minecraft. Enter wybiera pierwszy wynik, Esc wraca do edytora.":busy?status:status==""?loader+" "+Pack.loaders[index]+"    /    "+version+"      •      "+(Bridge.Installed?"Prism Portable":"Pierwszy start pobierze Prism Portable"):status,254,588,download==null?796:640,44,13,gray);
 if(download!=null){Box(904,587,144,42,stroke,10);T("Anuluj",904,587,144,42,14,white,true,true);}
 }
 void Catalog(){
 for(int j=0;j<3;j++){int n=j;Btn(new[]{"Polecane","Moje mody","Modrinth"}[j],234+j*135,84,125,42,()=>{tab=n;offset=0;Navigate(1);},j==tab);}
 if(tab==2){Box(646,84,280,42,panel,10,stroke);Btn("Szukaj",936,84,114,42,Search);}
 else T(loader+"    /    "+version,828,84,222,42,14,gray,true,true);
 var items=tab==2?remote:local.Where(a=>tab==0?!a.preset&&a.url!=null:a.State(index)>0||a.preset).ToList();
 if(items.Count==0)T(tab==2?"Wpisz nazwę moda i kliknij Szukaj.":"Brak modów",234,240,816,100,18,gray,true,true);
 for(int j=0;j<5&&j+offset<items.Count;j++){
 var it=items[j+offset];var m=local.FirstOrDefault(a=>a.id!=null&&a.id==it.id)??it;int st=m.State(index),y=145+j*78;
 Box(234,y,816,69,panel,12,stroke);
 int accent=new[]{green,0x71ddff,0xd7aeff,0xffcb76,0xff919d}[j];
 ModIcon(it,y,accent);
 T(it.name,307,y+6,508,30,16,white,true);T(it.info,308,y+33,511,28,13,gray);
 if(it.id!=null)Btn("Opis",823,y+15,70,39,()=>Process.Start("https://modrinth.com/mod/"+it.id));
 if(m.id=="cudtvDnd"&&st==1){Box(904,y+15,128,39,deep,11);T("Wymagany",904,y+15,128,39,14,green,true,true);}
 else Btn(st==1?"Wyłącz":st==2?"Włącz":"Pobierz",904,y+15,128,39,()=>Change(m),st!=1);
 }
 T(items.Count+" pozycji    /    "+loader+" "+version,234,540,470,39,14,gray);
 if(offset>0)Btn("Wstecz",810,541,109,38,()=>offset-=5);
 if(offset+5<items.Count)Btn("Dalej",931,541,119,38,()=>offset+=5);
 }

 protected override void OnMouseMove(MouseEventArgs e){if(basic)return;
 var old=mouse;mouse=Logical(e.Location);if(painting){PaintCell();return;}
 if(studioDrag!=0){Pick();return;}if(drag&&page==0){spin+=(mouse.X-lastX)*.022;lastX=mouse.X;actorWidth=0;Invalidate();return;}if(drag){targetTurn+=(mouse.X-lastX)*.016;lastX=mouse.X;}
 bool any=false,change=false;foreach(var control in clicks){bool over=control.Item1.Contains(mouse);any|=over;change|=over!=control.Item1.Contains(old);}
 var nextCursor=busy?Cursors.WaitCursor:drag||any?Cursors.Hand:Cursors.Default;if(Cursor!=nextCursor)Cursor=nextCursor;if(change)Invalidate();
 }
 protected override void OnMouseUp(MouseEventArgs e){painting=false;if(studioDrag!=0){studioDrag=0;SaveStudio();}drag=false;Capture=false;}
 protected override void OnMouseDown(MouseEventArgs e){if(basic)return;if(!busy&&page==6&&!picking&&packTab==0){mouse=Logical(e.Location);if(BeginPixel(e.Button))return;}
 if(e.Button!=MouseButtons.Left)return;
 if(busy){if(download!=null&&new Rectangle(904,587,144,42).Contains(Logical(e.Location))){download.Cancel();status="Anulowanie…";Invalidate();}return;}
 
 mouse=Logical(e.Location);
 if(page==0&&!hub&&!versionsOpen&&new Rectangle(759,120,176,269).Contains(mouse)){drag=true;lastX=mouse.X;Capture=true;return;}
 if(page==2&&new Rectangle(234,84,350,415).Contains(mouse)){drag=true;lastX=mouse.X;Capture=true;return;}
 var a=clicks.LastOrDefault(x=>x.Item1.Contains(mouse));
 if(a!=null)try{a.Item2();}catch(Exception err){Error(err);}Invalidate();
 }
 void Error(Exception err){status=err.Message;Invalidate();}
 void Progress(string s){BeginInvoke(new Action(()=>{status=s;Invalidate();}));}
 void Lock(bool b){busy=b;search.Enabled=!b;Cursor=b?Cursors.WaitCursor:Cursors.Default;Invalidate();}
 void Navigate(int n){if(First.Pure(index)&&(n==1||n==5)){status="Vanilla • wybierz profil Fabric w Centrum.";Invalidate();return;} hub=false;if(picking)ClosePicker();
 
 if(n==5)ReadHud();
 if(n==3){Process.Start("explorer.exe","\""+Path.GetDirectoryName(Mods.Folder(index))+"\"");return;}
 
 transition=n==0?0:1;page=n;offset=0;status="";search.Visible=n==1&&tab==2||n==6&&packTab==1;if(search.Visible)search.Focus();
 if(n!=0)Pack.Prepare(index);if(n==1)local=Mods.Local(index);Invalidate();
 }
 void Version(int n){
 index=n;remote.Clear();Navigate(First.Pure(n)?0:page);
 try{File.WriteAllText(Path.Combine(Pack.root,"version"),n.ToString());}catch(IOException){}catch(UnauthorizedAccessException){}
 }
 async void Search(){
 if(busy)return;
 Lock(true);status="Modrinth";remote.Clear();offset=0;
 try{var q=search.Text.Trim();remote=await Task.Run(()=>Mods.Search(index,q));status=remote.Count==0?"Brak wyników dla tej wersji.":"Przed instalacją sprawdź opis i autora moda.";}
 catch(Exception e){Error(e);}finally{Lock(false);}
 }
 async void Change(Item m){
 if(busy)return;if(active){status="Zamknij grę przed zmianą modów.";Invalidate();return;}Lock(true);status="Sprawdzam pliki";
 try{
 local=Mods.Local(index);int st=m.State(index);
 if(m.id=="cudtvDnd"&&st==1){status="IAS jest wymagany przez profil.";return;}if(st>0){
 string path=m.PathAt(index);File.Move(st==1?path:path+".disabled",st==1?path+".disabled":path);
 status=st==1?"Wyłączono • "+m.name:"Włączono • "+m.name;
 }else{
 var plan=new List<Item>();await Task.Run(()=>Mods.Resolve(index,m,local,plan));
 if(plan.Count==0){status="Mod już jest w folderze.";return;}
 await Task.Run(()=>Mods.Install(index,plan,Progress));status="Dodano • "+m.name;
 }
 }catch(Exception e){Error(e);}finally{Lock(false);local=Mods.Local(index);}
 }
 void Render(int n){
 style=n;if(model!=null)model.Dispose();model=new Avatar(Pack.Dress(skin,n));
 status=styles[n];Invalidate();
 }
 void LoadSkin(){
 using(var dlg=new OpenFileDialog{Filter="Skin PNG|*.png"}){
 if(dlg.ShowDialog()!=DialogResult.OK)return;
 using(var im=new Bitmap(dlg.FileName)){
 if(im.Width!=64||im.Height!=64||im.RawFormat.Guid!=ImageFormat.Png.Guid)throw new Exception("Wybierz skin PNG o wymiarach 64 × 64.");
 var next=new Bitmap(64,64);using(var g=Graphics.FromImage(next))g.DrawImageUnscaled(im,0,0);
 if(skin!=null)skin.Dispose();skin=next;demo=false;editingSkin=true;skin.Save(Path.Combine(Pack.root,"preview.png"),ImageFormat.Png);Render(style);
 }}}
 void SaveSkin(){
 
 using(var dlg=new SaveFileDialog{Filter="Skin PNG|*.png",FileName="CzupaZ-"+styles[style]+".png"}){
 if(dlg.ShowDialog()!=DialogResult.OK)return;
 using(var im=Pack.Dress(skin,style))im.Save(dlg.FileName,ImageFormat.Png);
 status="Zapisano PNG. Kliknij Ustaw skin i wgraj plik na Minecraft.net.";
 }}
 public bool CanRecover{get{return !basic&&!recovering&&!busy&&IsHandleCreated&&!IsDisposed;}}
 bool basic;
 void BasicMode(){
 basic=true;Text="CzupaZ 1.0.0 • Tryb prosty";ClientSize=new Size(525,244);StartPosition=FormStartPosition.CenterScreen;
 var list=new ComboBox{Left=22,Top=57,Width=215,DropDownStyle=ComboBoxStyle.DropDownList};
 list.Items.AddRange(Pack.versions);list.SelectedIndex=0;
 list.SelectedIndexChanged+=(s,e)=>index=list.SelectedIndex;
 var play=new Button{Text="Graj",Left=248,Top=54,Width=115,Height=30};
 var stop=new Button{Text="Anuluj",Left=375,Top=54,Width=125,Height=30,Enabled=false};
 var note=new Label{Left=22,Top=105,Width=476,Height=120,Text="Wybierz wersję i kliknij Graj. Przy pierwszym starcie skonfiguruj Prism."};
 play.Click+=(s,e)=>Run(true);stop.Click+=(s,e)=>{if(download!=null)download.Cancel();};
 Controls.AddRange(new Control[]{new Label{Text="CzupaZ Client    /    Minecraft Java",Left=22,Top=19,Width=470},list,play,stop,note});
 var timer=new System.Windows.Forms.Timer{Interval=150};timer.Tick+=(s,e)=>{play.Enabled=list.Enabled=!busy&&!active;stop.Enabled=busy;if(status!="")note.Text=status;};
 Boot.Note("Tryb prosty otwarty");timer.Start();
 FormClosed+=(s,e)=>timer.Dispose();FormClosing+=(s,e)=>{if(busy){e.Cancel=true;if(download!=null)download.Cancel();}};
 }
 protected override void OnShown(EventArgs e){base.OnShown(e);WindowState=FormWindowState.Normal;CenterToScreen();Activate();if(!basic)LoadCamera();if(!basic&&First.Auto)Updates(false);}
 void ApplyBrandIcon(){
  try{
   using(var data=Assembly.GetExecutingAssembly().GetManifestResourceStream("CzupaZ.ico")){
    Icon=new System.Drawing.Icon(data,64,64);
   }
  }catch(Exception err){
   Boot.Note("Ikona: "+err.Message);
   try{Icon=System.Drawing.Icon.ExtractAssociatedIcon(Application.ExecutablePath);}catch(Exception ex){Boot.Note(ex.Message);}
  }
  ShowIcon=true;ShowInTaskbar=true;
  if(Icon!=null)Boot.Note("Ikona okna "+Icon.Width+"x"+Icon.Height);
 }
 Window(bool simple){
 ApplyBrandIcon();
 if(simple){BasicMode();return;}
 Boot.Note("Grafika");Artwork();
 Text="CzupaZ Client   /   1.0.0";AutoScaleMode=AutoScaleMode.None;var bounds=Screen.PrimaryScreen.WorkingArea;double scale=Math.Min(3,Math.Min(bounds.Width/1210.0,(bounds.Height-42)/720.0));ClientSize=new Size((int)(1080*scale),(int)(650*scale));MinimumSize=new Size(820,525);DoubleBuffered=true;StartPosition=FormStartPosition.CenterScreen;FormBorderStyle=FormBorderStyle.Sizable;MaximizeBox=true;
 logo=Image.FromStream(Pack.Resource("mono.png"));
 
 // Do not decode every optional background during startup.
 Boot.Note("Załadowano zasoby okna");
 search.SetBounds(660,95,250,24);search.Font=new Font("Segoe UI",15,GraphicsUnit.Pixel);search.BorderStyle=BorderStyle.None;search.BackColor=C(panel);search.ForeColor=Color.White;Controls.Add(search);
 search.TextChanged+=(s,e)=>{if(picking)Invalidate();};
 search.KeyDown+=(s,e)=>{if(picking){
 if(e.KeyCode==Keys.Escape){e.SuppressKeyPress=true;ClosePicker();}
 if(e.KeyCode==Keys.Enter){e.SuppressKeyPress=true;var found=Matching();if(found.Length>0)ChooseItem(found[0]);}return;}
 if(e.KeyCode==Keys.Enter){e.SuppressKeyPress=true;if(page==6)SearchPacks(0);else Search();}};
 int v=0;string file=Path.Combine(Pack.root,"version");try{if(File.Exists(file))int.TryParse(File.ReadAllText(file),out v);}catch(IOException){}catch(UnauthorizedAccessException){}
 Boot.Note("Ustawienia");eco=File.Exists(ecoPath);ReadStudio();Boot.Note("Interfejs");InitExtra();Shown+=(s,e)=>Boot.Note("Okno otwarte");Version(v>=0&&v<Pack.versions.Length?v:0);
 FormClosing+=(s,e)=>{if(busy){if(download!=null)download.Cancel();e.Cancel=true;}};
 }
 public static void Start(){try{Application.EnableVisualStyles();}catch(Exception ex){Boot.Note(ex.ToString());}Window app;
 bool simple=Environment.GetCommandLineArgs().Contains("--simple")||(Control.ModifierKeys&Keys.Shift)!=0;
 try{app=new Window(simple);}catch(Exception ex){if(simple)throw;Boot.Note("Tryb zapasowy "+ex.ToString());app=new Window(true);app.status="Tryb prosty. "+ex.Message+Environment.NewLine+Boot.LogPath;}
 Boot.Current=app;using(app)Application.Run(app);Boot.Current=null;}
}
class Boot {
 public static Window Current; public static string LogPath;
 public static void Note(string stage){
 try{
 if(string.IsNullOrEmpty(LogPath)){
 string dir=Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),"CzupaZ");
 Directory.CreateDirectory(dir);LogPath=Path.Combine(dir,"start-100.log");}
 File.AppendAllText(LogPath,DateTime.Now.ToString("s")+"  "+stage+Environment.NewLine);
 }catch{try{LogPath=Path.Combine(Path.GetTempPath(),"CzupaZ-233.log");File.AppendAllText(LogPath,stage+Environment.NewLine);}catch{LogPath=null;}}}
 static void Fail(Exception ex){
 Note(ex.ToString());
 MessageBox.Show(ex.Message+Environment.NewLine+(LogPath??"Zapis dziennika niedostępny.")+Environment.NewLine+"Tryb prosty otworzysz przytrzymując Shift przy starcie.","CzupaZ 1.0.0");
 Environment.ExitCode=1;}
 [STAThread] static void Main(){
 Note("Start 1.0.0"); AppDomain.CurrentDomain.UnhandledException+=(sender,e)=>Note("Unhandled "+e.ExceptionObject);
 try{RunApp();}catch(Exception ex){Fail(ex);}}
 [System.Runtime.CompilerServices.MethodImpl(System.Runtime.CompilerServices.MethodImplOptions.NoInlining)]
 static void RunApp(){
 
 Application.SetUnhandledExceptionMode(UnhandledExceptionMode.CatchException);try{Window.Dpi();}catch(Exception error){Note(error.ToString());}ServicePointManager.DefaultConnectionLimit=16;
 Application.ThreadException+=(sender,e)=>{if(Current!=null&&Current.CanRecover)Current.Recover(e.Exception);else Fail(e.Exception);};
 using(var mutex=new System.Threading.Mutex(false,"CzupaZClientLocal")){
 try{if(!mutex.WaitOne(0)){MessageBox.Show("CzupaZ jest już uruchomiony. Sprawdź pasek zadań lub Menedżera zadań.","CzupaZ Client");return;}}catch(System.Threading.AbandonedMutexException){}
 try{try{ServicePointManager.SecurityProtocol=SecurityProtocolType.Tls12;}catch(Exception error){Note(error.ToString());}Window.Start();}
 finally{mutex.ReleaseMutex();}
 }
 }
}

partial class Window {
 static readonly string[] partnerGlyphs={
 "11111/00010/00100/01000/11111","10001/10001/10001/01010/00100",
 "01110/10001/11111/10001/10001","10001/11001/10101/10011/10001",
 "01111/10000/10000/10000/01111","10001/10001/10001/10001/01110",
 "01111/10000/01110/00001/11110","11111/00100/00100/00100/00100",
 "01110/10001/10001/10001/01110","10001/11011/10101/10001/10001",
 "10001/01010/00100/01010/10001"};
 void PartnerText(string word,int x,int y,int size,int color){
 using(var b=new SolidBrush(C(color))){
 foreach(char letter in word){
 string glyph=partnerGlyphs["ZVANCUSTOMX".IndexOf(letter)];
 for(int row=0;row<5;row++)for(int col=0;col<5;col++)
 if(glyph[row*6+col]=='1')g.FillRectangle(b,x+size*col,y+size*row,size+.28f,size+.28f);
 x+=7*size;
 }}}
 void Partners(){
 Box(234,91,816,425,0x151820,19,0x2a3447);
 var state=g.Save();
 using(var path=Shape(235,92,814,306,18))g.SetClip(path);
 using(var grad=new LinearGradientBrush(new Rectangle(234,91,816,308),C(0x0d203d),C(0x050914),26f))g.FillRectangle(grad,234,91,816,308);
 for(int i=0;i<11;i++)for(int j=0;j<5;j++){
 int x=1000-i*14,y=123+j*14;
 if(i+j<10)Box(x,y,4,4,Blend(0x0b1528,0x3364ad,(10-i-j)*.067),1);
 }
 for(int i=0;i<28;i++)Box(344+i*2,131+i*2,228-i*4,228-i*4,Blend(0x0c1c37,0x113978,Math.Pow(i/28.0,3)),66-i*2);
 Box(395,182,126,126,0x0d1d39,26,0x457ce3);
 Box(400,187,116,116,0x0b172b,23);
 PartnerText("Z",443,230,6,0xe2f3ff);
 PartnerText("ZVAN",553,235,4,0xe0eeff);
 PartnerText("CUSTOMTXT",665,235,4,0x4689ff);
 g.Restore(state);
 T("ZVAN CUSTOM TXT",262,419,330,32,19,white,true);
 T("Tekstury do Minecraft Java",262,452,310,30,14,gray);
 Btn("Kopiuj nazwę",646,435,155,44,()=>{Clipboard.SetText("ZVAN CUSTOM TXT");status="Skopiowano nazwę partnera.";});
 Btn("Edytor tekstur",814,435,207,44,()=>{packTab=0;Navigate(6);},true);
 }
}
