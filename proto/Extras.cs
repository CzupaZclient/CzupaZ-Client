using System;
using System.IO;
using System.Linq;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Net;
using System.Collections.Generic;
using System.Threading.Tasks;
using System.Text.RegularExpressions;
using System.Diagnostics;
using System.Windows.Forms;
using System.Windows.Media.Imaging;
using System.Runtime.InteropServices;
public class Playlist{public string title,thumbnail_url;}
class WicImage{
 public static Bitmap Read(Stream stream){
 var frame=BitmapFrame.Create(stream,BitmapCreateOptions.IgnoreColorProfile,BitmapCacheOption.OnLoad);
 var codec=new PngBitmapEncoder();codec.Frames.Add(frame);
 using(var mem=new MemoryStream()){codec.Save(mem);mem.Position=0;using(var image=new Bitmap(mem))return new Bitmap(image);}
 }
}
partial class Window {
 [DllImport("user32.dll")]static extern bool SetProcessDpiAwarenessContext(IntPtr context);
 public static void Dpi(){if(Environment.OSVersion.Platform==PlatformID.Win32NT)try{SetProcessDpiAwarenessContext(new IntPtr(-4));}catch(EntryPointNotFoundException){}}
 float zoom=1,px,py;
 Point Logical(Point pt){return new Point((int)((pt.X-px)/zoom),(int)((pt.Y-py)/zoom));}
 void Fit(){
 if(ClientSize.Width<10||ClientSize.Height<10)return;
 zoom=Math.Min(ClientSize.Width/1080f,ClientSize.Height/650f);px=(ClientSize.Width-1080*zoom)/2;py=(ClientSize.Height-650*zoom)/2;
 search.SetBounds((int)(px+660*zoom),(int)(py+95*zoom),(int)(250*zoom),(int)(24*zoom));
 if(Math.Abs(search.Font.Size-15*zoom)>.01)search.Font=new Font("Segoe UI",15*zoom,GraphicsUnit.Pixel);
 Invalidate();
 }
 Avatar model;bool walking=true,slim=false,demo=true,drag=false;double targetTurn=-.53,turn=-.53,phase=0,speed=1;int lastX;
 System.Threading.Timer ticker;int waiting,lastDelay;
 [DllImport("winmm.dll")]static extern uint timeBeginPeriod(uint period);
 [DllImport("winmm.dll")]static extern uint timeEndPeriod(uint period);
 bool precise;
 void StartFrames(Action tick){
 Shown+=(o,e)=>{
 if(basic||recovering)return;try{if(Environment.OSVersion.Platform==PlatformID.Win32NT)precise=timeBeginPeriod(1)==0;}catch(Exception error){Boot.Note(error.Message);}
 ticker=new System.Threading.Timer(_=>{
 if(System.Threading.Interlocked.Exchange(ref waiting,1)!=0)return;
 try{BeginInvoke(new Action(()=>{try{if(!IsDisposed&&!basic&&!recovering){int delay=active&&!ContainsFocus?950:WindowState==FormWindowState.Minimized?400:!ContainsFocus&&Environment.OSVersion.Platform==PlatformID.Win32NT?250:easing||transition>0?IntervalMs:page==0?(busy?50:active||eco||versionsOpen?125:Math.Max(20,IntervalMs)):page==2?IntervalMs:90;
 if(delay!=lastDelay&&ticker!=null){ticker.Change(delay,delay);lastDelay=delay;}tick();}}finally{System.Threading.Interlocked.Exchange(ref waiting,0);}}));}
 catch(InvalidOperationException){System.Threading.Interlocked.Exchange(ref waiting,0);}
 },null,0,IntervalMs);};
 FormClosed+=(o,e)=>{if(ticker!=null)ticker.Dispose();if(precise)timeEndPeriod(1);};
 }
 Stopwatch clock=Stopwatch.StartNew();
 Dictionary<string,string> urls=new Dictionary<string,string>();
 Dictionary<string,Bitmap> images=new Dictionary<string,Bitmap>();
 HashSet<string> tried=new HashSet<string>();
 string playlist="",title="Dodaj playlistę";Bitmap cover;
 string pref{get{return Path.Combine(Pack.root,"spotify.txt");}}
 static byte[] DownloadBytes(string url){
 var req=(HttpWebRequest)WebRequest.Create(url);req.UserAgent="CzupaZClient/0.4";req.Timeout=12000;req.ReadWriteTimeout=12000;
 using(var r=req.GetResponse())using(var stream=r.GetResponseStream())using(var mem=new MemoryStream()){
 var buf=new byte[16384];int n;while((n=stream.Read(buf,0,buf.Length))>0){if(mem.Length+n>4000000)throw new IOException();mem.Write(buf,0,n);}return mem.ToArray();}
 }
 static Bitmap Picture(string url){
 var bytes=DownloadBytes(url);
 using(var stream=new MemoryStream(bytes)){
 if(bytes.Length>12&&bytes[0]=='R'&&bytes[1]=='I')return WicImage.Read(stream);
 using(var img=new Bitmap(stream))return new Bitmap(img);
 }}
 async void IconLoad(string id,string url){
 if(!Regex.IsMatch(id,"^[a-zA-Z0-9_-]+$")||!tried.Add(id))return;
 try{
 var b=await Task.Run(()=>{
 string cache=Directory.CreateDirectory(Path.Combine(Pack.root,"icons")).FullName;
 string path=Path.Combine(cache,id+".png");
 if(File.Exists(path))using(var old=new Bitmap(path))return new Bitmap(old);
 if(string.IsNullOrEmpty(url))url=Mods.Fetch<Hit>("project/"+id).icon_url;
 if(url==null||!url.StartsWith("https://cdn.modrinth.com/"))return null;
 var icon=Picture(url);try{icon.Save(path,System.Drawing.Imaging.ImageFormat.Png);}catch(IOException){}return icon;
 });
 if(b!=null&&!IsDisposed){images[id]=b;Invalidate();}
 }catch{}
 }
 void ModIcon(Item item,int y,int accent){
 string id=item.id??"";Bitmap art;string url;
 if(images.TryGetValue(id,out art)){Art(art,248,y+11,47,47,11);return;}
 urls.TryGetValue(id,out url);
 if(id.Length>0)IconLoad(id,item.icon??url);
 Box(248,y+11,47,47,0x252f44,10);
 var s=g.Save();g.TranslateTransform(271,y+34);
 using(var pen=new Pen(C(accent),2.3f)){
 switch(id){
 case "EsAfCjCV": Box(-12,-7,14,19,0xff5264,6);Box(-2,-7,14,19,0xf73a54,6);Line(0xffc7b9,-8,0,-8,-3,-5,-3);Line(0x74f899,0,-6,0,-10,5,-13,9,-13,6,-10,1,-9);break;
 case "nvQzSEkH":Line(0x52f5bf,-13,-5,-6,-12,6,-12,13,-5,0,13,-13,-5,13,-5);Line(0x88ffec,-5,-5,0,12,5,-5,1,-11,-5,-5);break;
 case "LQ3K71Q1":g.DrawArc(pen,-13,-11,26,26,140,260);Line(accent,0,3,7,-6);Box(-2,1,5,5,accent,2);break;
 case "aC3cM3Vq":Box(-9,-14,18,28,0x293449,9,accent);Line(accent,-9,-3,9,-3);Line(accent,0,-13,0,-3);break;
 case "u6dRKJwZ":Line(accent,-12,-11,-4,-11,0,-8,4,-11,12,-11,12,9,4,9,0,12,-4,9,-12,9,-12,-11);Line(accent,0,-8,0,12);Line(accent,-8,-5,-4,-5);Line(accent,4,-5,8,-5);break;
 case "G2Hmyf0G":for(int i=0;i<4;i++)Box(i==0?-4:(i-2)*10-4,i==0?-10:1,8,8,accent,2);break;
 case "xT45UG5o":g.DrawEllipse(pen,-13,-8,16,16);g.DrawEllipse(pen,-3,-8,16,16);break;
 case "AANobbMI":Line(accent,-11,10,0,-12,11,10,-11,10,0,0,11,10);break;
 case "gvQqBUqZ":Line(accent,2,-14,-9,2,0,2,-2,14,10,-4,2,-4,2,-14);break;
 case "NNAgCjsB":g.DrawEllipse(pen,-14,-8,28,16);g.DrawEllipse(pen,-4,-4,8,8);Line(accent,-12,12,12,-12);break;
 case "uXXizFIs":case "jupr7Bf5":Box(-9,-9,18,18,0x202838,2,accent);for(int i=-5;i<=5;i+=5){Line(accent,i,-13,i,-9);Line(accent,i,9,i,13);Line(accent,-13,i,-9,i);Line(accent,9,i,13,i);}break;
 default:Line(accent,-13,-6,0,-13,13,-6,13,7,0,14,-13,7,-13,-6,0,1,13,-6);Line(accent,0,1,0,14);break;
 }}
 g.Restore(s);
 }
 async void SetPlaylist(string link){
 var m=Regex.Match(link.Trim(),@"^https://open\.spotify\.com/(?:intl-[a-zA-Z-]+/)?playlist/([A-Za-z0-9]{22})(?:[/?#].*)?$");
 if(!m.Success){status="Skopiuj link do publicznej playlisty Spotify i kliknij +.";Invalidate();return;}
 string clean="https://open.spotify.com/playlist/"+m.Groups[1].Value;
 string previous=title;title="Ładowanie…";Invalidate();
 try{
 var data=await Task.Run(()=>{using(var r=new MemoryStream(DownloadBytes("https://open.spotify.com/oembed?url="+Uri.EscapeDataString(clean))))return Mods.Parse<Playlist>(r);});
 if(string.IsNullOrWhiteSpace(data.title))throw new IOException();
 Bitmap photo=null;try{if(data.thumbnail_url!=null&&new Uri(data.thumbnail_url).Host.EndsWith(".scdn.co")&&data.thumbnail_url.StartsWith("https://"))photo=await Task.Run(()=>Picture(data.thumbnail_url));}catch{}
 if(title!="Ładowanie…")return;
 File.WriteAllText(pref,clean);playlist=clean;title=data.title;if(cover!=null)cover.Dispose();cover=photo;
 }catch{title=previous;status="Spotify nie zwróciło playlisty. Sprawdź link i połączenie.";}Invalidate();
 }
 void Spotify(){
 Box(14,335,176,112,0x1e1f26,15,0x2b2c36);
 if(cover!=null)Art(cover,27,349,32,32,7);
 else{Box(27,349,32,32,0x47e488,16);using(var p=new Pen(C(bg),2.1f))for(int j=0;j<3;j++)g.DrawArc(p,31+j,358+j*5,24-j*2,10,205,127);}
 T("Spotify",65,348,97,32,15,white,true);
 if(playlist.Length>0){T("×",157,348,23,30,18,gray,true,true);Hit(157,348,25,30,()=>{if(File.Exists(pref))File.Delete(pref);title="Dodaj playlistę";playlist="";if(cover!=null)cover.Dispose();cover=null;});}
 T(title,26,384,154,25,13,white,true);
 T(playlist==""?"+  Wklej link":"Otwórz playlistę  ↗",26,409,154,25,13,0x61e89c,true);
 Hit(17,381,169,61,()=>{if(playlist=="")SetPlaylist(Clipboard.GetText());else Process.Start(playlist);});
 }
 void InitExtra(){
 using(var r=new StreamReader(Pack.Resource("icons.txt"))){string s;while((s=r.ReadLine())!=null){var p=s.Split(new[]{'|'});if(p.Length>=2)urls[p[0]]=p[1];}}
 using(var original=Image.FromStream(Pack.Resource("logo.png")))skin=Avatar.Example(original);
 string recent=Path.Combine(Pack.root,"preview.png");
 if(File.Exists(recent))try{using(var b=new Bitmap(recent))if(b.Width==64&&b.Height==64){skin.Dispose();skin=new Bitmap(b);demo=false;}}catch{}
 Render(0);status="";
 StartFrames(()=>{double dt=clock.Elapsed.TotalSeconds;clock.Restart();Animate(dt);if((!ContainsFocus&&Environment.OSVersion.Platform==PlatformID.Win32NT)||page!=2||WindowState==FormWindowState.Minimized)return;
 if(!walking&&Math.Abs(targetTurn-turn)<.0002&&speed<.001)return;
 dt=Math.Min(.075,dt);turn+=(targetTurn-turn)*(1-Math.Exp(-dt*(drag?28:12)));
 speed+=((walking?1:0)-speed)*(1-Math.Exp(-dt*12));phase+=dt*4.85*speed;Invalidate(new Rectangle((int)(px+237*zoom),(int)(py+91*zoom),(int)(344*zoom),(int)(415*zoom)));});
 Shown+=(s,e)=>{try{if(File.Exists(pref))SetPlaylist(File.ReadAllText(pref));}catch(IOException){}catch(UnauthorizedAccessException){}};
 Resize+=(s,e)=>{if(!basic)Fit();};Fit();
 }
 void Wardrobe(){
 Box(234,84,350,487,panel,18,stroke);
 using(var p=Shape(235,85,348,484,17))using(var b=new LinearGradientBrush(new Rectangle(235,85,348,484),C(0x203b42),C(0x121727),65f))g.FillPath(b,p);
 for(int j=0;j<10;j++)using(var p=new Pen(Color.FromArgb(25,C(0x74ffce)),.8f))g.DrawEllipse(p,270+j*8,448+j*3,280-j*16,60-j*6);
 using(var b=new SolidBrush(Color.FromArgb(100,Color.Black)))g.FillEllipse(b,343,462,135,25);
 T(demo?"MODEL DEMO":customHome?"LOKALNY":"TWÓJ SKIN",253,98,173,27,11,green,true);
 T("3D",521,98,42,27,13,white,true,true);
 if(model!=null)model.Draw(g,turn,phase,slim,walking);
 Btn("‹",253,512,50,40,()=>targetTurn-=.52);Btn(walking?"Pauza":"Chód",314,512,190,40,()=>walking=!walking,true);
 Btn("›",515,512,50,40,()=>targetTurn+=.52);
 T("Studio skina",612,82,438,48,28,white,true);
 T("Skin lokalny widzisz tylko Ty w wersji 1.21.11.",614,129,442,33,15,gray);
 T("MODEL",614,175,300,25,12,green,true);
 Btn("Classic",615,206,210,43,()=>{slim=false;editingSkin=true;},!slim);Btn("Slim",838,206,210,43,()=>{slim=true;editingSkin=true;},slim);
 T("DODATKI",614,264,300,25,12,green,true);
 for(int j=0;j<4;j++){int n=j;Btn(styles[j],615+j%2*223,296+j/2*56,210,46,()=>{editingSkin=true;Render(n);},style==j);}
 Btn("Wczytaj PNG",615,432,210,51,LoadSkin,true);Btn("Zapisz jako…",838,432,210,51,SaveSkin);
 Btn("Ustaw lokalnie",615,491,210,41,UseLocal,true);Btn("Skin z konta",838,491,210,41,UseOriginal);
 Btn("Zmień dla wszystkich na Minecraft.net  ↗",615,540,433,38,()=>Process.Start("https://www.minecraft.net/msaprofile/mygames/editskin"));
 }
}
partial class Window {

 int[] hud;int group;
 int[] order={0,1,8,9,10,41,42,43,44,46,11,12,13,14,15,16,17,18,19,20,2,23,24,25,26,27,28,29,30,51,21,22,33,34,35,36,37,38,39,40,3,4,5,31,32,45,47,48,49,50,53,54,55,56,57,58,59,60,61,62,63,64,65,66,67,68,69,70,71,72,73,74,75,76,77,78,79,80,81,82,83,84,85,86,87,88,89,90,91,92,93,94,95,96,97,98,99,100,101,102,103,104,105,106,107,108,109,110,111};
 string[] labels="FPS|Lewy CPS|Pozycja XYZ|Klawisze WASD|Zegar|Czas sesji|Kolor|Róg startowy|Prawy CPS|Ping|Gracze online|Nick|Zdrowie|Pancerz|Głód|Nasycenie|Tlen|Poziom XP|Postęp XP|Przedmiot|Trwałość|Liczba w ręce|Slot|Kierunek|Obrót|Nachylenie|Prędkość|Ruch pionowy|Dystans|Koord. Nether|Chunk|Czas świata|Dzień|Pogoda|Sprint|Skradanie|Woda|Ogień|Mało życia|Mało jedzenia|Alert trwałości|Pamięć RAM|Wykres FPS|Rekord FPS|Średnia FPS|Stoper (J)|Kliknięcia|LPM i PPM|Skok|Celownik|Freelook (Alt)|Punkt (H)|Viewmodel|Czas klatki|Zużycie RAM|Skoki|Szczyt CPS|Sesja · km/h|Czas do nocy|Pozycja w chunku|Dystans od zera|Alert pingu|Alarm FPS|Panorama (F6)|Kompas HUD|AFK Timer|Limit wysokości|CPS L / P|Kąty widoku|PvP Info|Utrata HP|Granica chunka|Namiar (H)|Zoom|Licznik przedmiotu|Totemy|Mikstury|Perły|Złote jabłka|Strzały|Adres serwera|Dystans do celu|Efekty|Player Tracker|Gotowość ataku|Tarcza|Wskazany blok|Poziom światła|Elytra|Watermark|Wolne sloty|Odnowienie|Sesja|Fullbright|Low Fire|Shulker|Clean F3|Rakiety|Bloki|Jedzenie|Shulkery|Wymiar|Bez chmur|Bez opadów|Bez cieni postaci|Proste światło|Mniej cząstek|Zasięg przedmiotów|Zasięg cząstek|Bez rozmycia|Proste niebo|Bez winiety".Split(new char[]{'|'});
 string HudFile{get{return Path.Combine(Game.Home(index),"czupaz-hud.properties");}}
 void ReadHud(){
 if(index!=0&&group>=8)group=0;hud=new int[index==0?112:83];if(index==0)hud[95]=hud[96]=1;hud[0]=hud[50]=hud[63]=hud[73]=1;
 if(File.Exists(HudFile))foreach(var line in File.ReadAllLines(HudFile)){
 var m=Regex.Match(line,@"^item([0-9]{1,3})=([0-3])$");if(m.Success){var i=int.Parse(m.Groups[1].Value);if(i<hud.Length)hud[i]=int.Parse(m.Groups[2].Value)%(i==6||i==7?4:2);}
 }}
 void ChangeHud(int j){
 if(active){status="Zmień ustawienia w grze pod prawym Shiftem.";return;}
 ReadHud();hud[j]=(hud[j]+1)%(j==6||j==7?4:2);
 SaveHud();}
 void Preset(bool reset){
 if(active){status="Zmień moduły w grze pod prawym Shiftem.";return;}
 ReadHud();for(int i=102;i<112;i++)hud[i]=!reset&&(i==102||i==104||i==109||i==111)?1:0;SaveHud();}
 void SaveHud(){
 var extra=File.Exists(HudFile)?File.ReadAllLines(HudFile).Where(l=>!Regex.IsMatch(l,index==0?@"^item([0-9]|[1-8][0-9]|9[0-9]|10[0-9]|11[01])=":@"^item([0-9]|[1-7][0-9]|8[0-2])=")&&!l.StartsWith("#")):Enumerable.Empty<string>();
 File.WriteAllLines(HudFile,extra.Concat(Enumerable.Range(0,hud.Length).Select(k=>"item"+k+"="+hud[k])));status="Zapisano ustawienia HUD dla "+version;Invalidate();
 }
 void HudPanel(){
 T((index==0?"110":"81")+" modułów   /   Prawy Shift w grze otwiera ustawienia i suwaki.",234,74,614,41,15,gray);Btn("Viewmodel   "+(hud[52]>0?"ON":"OFF"),860,76,190,36,()=>ChangeHud(52),hud[52]>0);
 int accent=new[]{green,0x7acaff,0xe6a3ff,0xffb36a}[hud[6]];
 for(int i=0;i<(index==0?11:8);i++){int k=i;Btn(new[]{"Pomiary","Postać","Świat","Stan","Sprzęt","Plus","Widok","Gra","Nowe","Efekty","FPS"}[i],234+i*(index==0?74:102),127,index==0?71:98,40,()=>{group=k;transition=1;},group==k);}
 for(int j=0;j<(group==9?9:10);j++){
 int n=order[(group==10?99:group*10)+j],x=234+j%2*416,y=184+j/2*65;bool over=Hit(x,y,400,55,()=>ChangeHud(n)),on=hud[n]>0;
 Box(x,y,400,55,Blend(panel,stroke,Fade(x,y,over)),13,on?accent:stroke);
 if(n>=102){
 string[] hints={"Usuwa warstwę chmur","Ukrywa deszcz i śnieg","Wyłącza cienie bytów","Bez cieni w narożnikach","Mniejsza gęstość efektów","Limit dla przedmiotów na ziemi","Limit odległości efektów","Menu bez filtra rozmycia","Bez nieba i gwiazd","Bez ciemnych brzegów"};
 T(labels[n],x+18,y+4,301,26,15,on?white:gray,true);
 T(hints[n-102],x+18,y+28,301,20,12,gray);
 }else T(labels[n],x+19,y,301,55,16,on?white:gray,true);
 double amount=Fade(1200+n,group,on);Box(x+329,y+14,52,27,Blend(stroke,accent,amount),13);Box(x+333+(int)(24*amount),y+18,19,19,on?bg:gray,9);
 }
 if(group==10){
 Btn("Profil lekki",234,524,258,46,()=>Preset(false),false);
 Btn("Wyłącz optymalizacje",504,524,258,46,()=>Preset(true),false);
 T(hud.Skip(102).Sum()+" / 10 aktywnych",780,524,266,46,14,green,true,true);return;}
 Btn("Kolor   /   "+new[]{"Studio","Błękit","Lila","Mango"}[hud[6]],234,524,400,46,()=>ChangeHud(6));
 Btn("Róg startowy   /   "+new[]{"Lewy górny","Prawy górny","Lewy dolny","Prawy dolny"}[hud[7]],650,524,400,46,()=>ChangeHud(7));
 }
 protected override void WndProc(ref Message m){
 if(!basic&&m.Msg==0x100&&m.WParam.ToInt32()==16&&((m.LParam.ToInt64()>>16)&255)==54&&!busy&&!search.Focused){
 if((m.LParam.ToInt64()&0x40000000)==0)Navigate(page==5?0:5);return;
 }base.WndProc(ref m);
 }
}
