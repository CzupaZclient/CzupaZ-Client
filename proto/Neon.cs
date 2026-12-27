using System;
using System.IO;
using System.IO.Compression;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Linq;
using System.Collections.Generic;
using System.Text.RegularExpressions;
using System.Threading.Tasks;
using System.Windows.Forms;
public class Roster { public Entry[] accounts; }
public class Entry { public bool active;public ProfileView profile; }
public class ProfileView { public string name;public TextureView skin; }
public class TextureView { public string data,url,variant; }
partial class Window {
 string nickname;Bitmap head;Avatar player;bool reading;
 DateTime stamp=DateTime.MinValue;
 double seconds,nextRead,frame,transition,look=-.4;
 Dictionary<int,double> fades=new Dictionary<int,double>();bool easing;
 static Bitmap Sky(int i){
 using(var jar=new ZipArchive(Pack.Resource("hud"+Pack.versions[i]+".jar")))
 using(var src=jar.GetEntry("assets/czupazhud/textures/sky.png").Open())
 using(var buf=new MemoryStream()){src.CopyTo(buf);buf.Position=0;using(var im=new Bitmap(buf))return im.Clone(new Rectangle(0,160,2048,738),System.Drawing.Imaging.PixelFormat.Format32bppPArgb);}
 }
 static ProfileView Current(string file){
 using(var r=new FileStream(file,FileMode.Open,FileAccess.Read,FileShare.ReadWrite|FileShare.Delete)){
 if(r.Length>16000000)return null;
 var entries=Mods.Parse<Roster>(r).accounts;
 if(entries==null)return null;
 var a=entries.FirstOrDefault(e=>e!=null&&e.active)??(entries.Length==1?entries[0]:null);
 return a!=null&&a.profile!=null&&Regex.IsMatch(a.profile.name??"",@"\A[A-Za-z0-9_]{1,16}\z")?a.profile:null;
 }}
 static Bitmap Texture(TextureView t){
 if(t==null)return null;
 byte[] bytes;
 if(!string.IsNullOrEmpty(t.data)&&t.data.Length<300000)bytes=Convert.FromBase64String(t.data);
 else if(Regex.IsMatch(t.url??"",@"\Ahttps?://textures\.minecraft\.net/texture/[a-fA-F0-9]{32,64}\z"))bytes=DownloadBytes(t.url.Replace("http:","https:"));
 else return null;
 if(bytes.Length<24||bytes[0]!=137||BitConverter.ToInt32(bytes,16)!=0x40000000||BitConverter.ToInt32(bytes,20)!=0x40000000)return null;
 using(var mem=new MemoryStream(bytes))using(var b=new Bitmap(mem))return new Bitmap(b);
 }
 bool homeSlim,customHome,editingSkin;
 DateTime gameStamp=DateTime.MinValue;
 string SkinFolder{get{return Path.Combine(Game.Home(0),"config","czupaz","skins");}}
 string SkinBase{get{return Path.Combine(SkinFolder,"skin-"+(nickname??"_local_"));}}
 void ShowPlayer(Bitmap image,bool small,bool local,bool editor){
 if(player!=null)player.Dispose();player=null;if(head!=null)head.Dispose();head=null;
 homeSlim=small;customHome=local;
 if(image==null){Invalidate();return;}
 player=new Avatar(image);head=new Bitmap(8,8);
 using(var d=Graphics.FromImage(head)){d.DrawImageUnscaled(image,-8,-8);d.DrawImageUnscaled(image,-40,-8);}
 if(editor){if(skin!=null)skin.Dispose();skin=new Bitmap(image);demo=false;slim=small;string old=status;Render(0);status=old;editingSkin=false;}
 Invalidate();
 }
 void UseLocal(){
 Directory.CreateDirectory(SkinFolder);
 string dest=SkinBase+".png";
 using(var im=Pack.Dress(skin,style)){
 string tmp=dest+".tmp";
 im.Save(tmp,System.Drawing.Imaging.ImageFormat.Png);
 if(File.Exists(dest))File.Replace(tmp,dest,null);else File.Move(tmp,dest);
 if(slim)File.WriteAllText(SkinBase+".slim","1");else File.Delete(SkinBase+".slim");
 ShowPlayer(new Bitmap(im),slim,true,false);}
 status=nickname==null?"Zapisano podgląd. Po zalogowaniu kliknij Ustaw lokalnie ponownie.":"Skin lokalny dla "+nickname+" • wejdź ponownie do świata 1.21.11.";
 }
 void UseOriginal(){
 if(customHome){File.Delete(SkinBase+".png");File.Delete(SkinBase+".slim");}
 editingSkin=false;stamp=gameStamp=DateTime.MinValue;nextRead=0;
 ShowPlayer(null,false,false,false);status="Przywrócono wygląd z konta.";
 }
 static ProfileView LastGame(string path){
 if(!File.Exists(path)||new FileInfo(path).Length>1024)return null;
 var a=File.ReadAllLines(path);
 if(a.Length<3||!Regex.IsMatch(a[0],@"\A[A-Za-z0-9_]{1,16}\z"))return null;
 return new ProfileView{name=a[0],skin=new TextureView{url=a[1],variant=a[2]}};
 }
 async void RefreshPlayer(){
 if(reading)return;
 string file=Path.Combine(Bridge.Data,"accounts.json"),last=Path.Combine(Game.Home(0),"config","czupaz","last-player.txt");
 reading=true;
 try{
 var now=File.GetLastWriteTimeUtc(file);var played=File.GetLastWriteTimeUtc(last);
 if(now==stamp&&played==gameStamp)return;
 var view=File.Exists(file)?await Task.Run(()=>Current(file)):null;
 var game=LastGame(last);
 if(game!=null&&(view==null||played>now)&&(view==null||view.name!=game.name||view.skin==null||string.IsNullOrEmpty(view.skin.data)))view=game;
 nickname=view==null?null:view.name;
 var id=nickname;stamp=now;gameStamp=played;
 if(File.Exists(SkinBase+".png")){
 using(var image=new Bitmap(SkinBase+".png"))if(image.Width==64&&image.Height==64){ShowPlayer(new Bitmap(image),File.Exists(SkinBase+".slim"),true,!editingSkin);return;}
 }
 ShowPlayer(null,false,false,false);
 if(view==null||view.skin==null)return;
 var skinView=await Task.Run(()=>Texture(view.skin));if(skinView==null)return;
 if(IsDisposed||customHome||nickname!=id||stamp!=now){skinView.Dispose();return;}
 ShowPlayer(skinView,string.Equals(view.skin.variant,"SLIM",StringComparison.OrdinalIgnoreCase),false,!editingSkin);
 }catch(Exception problem){Boot.Note("Profil: "+problem.GetType().Name);stamp=DateTime.MinValue;nextRead=seconds+15;}finally{reading=false;}
 }
 void Head(int x,int y,int size){
 if(head==null){Art(logo,x,y,size,size,6);return;}
 var state=g.Save();g.InterpolationMode=InterpolationMode.NearestNeighbor;g.PixelOffsetMode=PixelOffsetMode.Half;
 for(int a=0;a<8;a++)for(int b=0;b<8;b++)using(var brush=new SolidBrush(head.GetPixel(a,b)))g.FillRectangle(brush,x+a*size/8f,y+b*size/8f,size/8f+.1f,size/8f+.1f);g.Restore(state);
 }
 int Blend(int a,int b,double t){
 int n=0;for(int i=0;i<24;i+=8)n|=(int)Math.Round(((a>>i)&255)*(1-t)+((b>>i)&255)*t)<<i;return n;
 }
 double Fade(int x,int y,bool on){
 int key=page*2000000+x*1000+y;double v;fades.TryGetValue(key,out v);
 v+=((on?1:0)-v)*.36;if(v>.985)v=1;if(v<.015)v=0;
 fades[key]=v;if(v>0&&v<1)easing=true;return v;
 }
 void Animate(double dt){
 seconds+=dt;if(!eco&&seconds<.7)Invalidate();if(WindowState==FormWindowState.Minimized||(!ContainsFocus&&Environment.OSVersion.Platform==PlatformID.Win32NT))return;
 if((page==0||page==2)&&seconds>=nextRead){nextRead=seconds+5;RefreshPlayer();}
 look+=(-.4+.34*Math.Min(1,Math.Max(-1,(mouse.X-650)/420.0))-look)*(1-Math.Exp(-dt*5));
 if(easing||transition>0){transition=Math.Max(0,transition-dt*3.6);easing=false;Invalidate();}
 else if(page==0&&busy){if(seconds-frame>=.05){frame=seconds;Invalidate(new Rectangle((int)(px+434*zoom),(int)(py+364*zoom),(int)(213*zoom),(int)(9*zoom)));}}
 else if(page==0&&!hub&&!eco&&!versionsOpen&&!active&&seconds-frame>=.019){frame=seconds;Invalidate(new Rectangle((int)(px+752*zoom),(int)(py+117*zoom),(int)(176*zoom),(int)(276*zoom)));}
 }
 Bitmap heroCache;float heroZoom;int heroIndex=-1;
 void DrawSky(int accent){
 var next=new Rectangle((int)(px+234*zoom),(int)(py+82*zoom),(int)Math.Ceiling(816*zoom),(int)Math.Ceiling(294*zoom));
 if(heroCache==null||heroZoom!=zoom||heroIndex!=index){
 if(heroCache!=null)heroCache.Dispose();heroCache=new Bitmap(next.Width,next.Height,System.Drawing.Imaging.PixelFormat.Format32bppPArgb);
 var original=g;
 using(var surface=Graphics.FromImage(heroCache)){
 g=surface;try{g.SmoothingMode=SmoothingMode.AntiAlias;g.ScaleTransform(zoom,zoom);g.TranslateTransform(-234,-82);Landscape(accent);}finally{g=original;}}
 heroZoom=zoom;heroIndex=index;}
 g.DrawImage(heroCache,new Rectangle(234,82,816,294),0,0,next.Width,next.Height,GraphicsUnit.Pixel);
 }
 void Landscape(int accent){
 var state=g.Save();
 using(var p=Shape(234,82,816,294,19)){
 g.SetClip(p);g.InterpolationMode=InterpolationMode.Bilinear;
 g.DrawImage(Wall,new Rectangle(234,82,816,294),0,0,Wall.Width,Wall.Height,GraphicsUnit.Pixel);
 using(var tint=new LinearGradientBrush(new Rectangle(234,82,816,294),Color.FromArgb(60,C(first)),Color.FromArgb(51,C(second)),15f))g.FillRectangle(tint,234,82,816,294);
 using(var b=new LinearGradientBrush(new Rectangle(234,82,546,294),Color.FromArgb(245,7,14,30),Color.FromArgb(0,7,14,30),0f))g.FillRectangle(b,234,82,546,294);
 for(int j=1;j<=9;j++)using(var pen=new Pen(Color.FromArgb((int)(13),C(accent)),j*3))using(var shape=Shape(266,281,210,58,15))g.DrawPath(pen,shape);
 using(var pen=new Pen(Color.FromArgb(140,C(accent)),1.6f))g.DrawPath(pen,p);
 }g.Restore(state);
 }
}
