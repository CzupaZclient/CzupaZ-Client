using System;
using System.IO;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Imaging;
partial class Window {
 
 
 bool eco;
 string ecoPath{get{return Path.Combine(Pack.root,"eco.flag");}}
 void ToggleEco(){
 if(eco)File.Delete(ecoPath);else File.WriteAllText(ecoPath,"1");
 eco=!eco;
 if(eco){foreach(var image in steps)if(image!=null)image.Dispose();Array.Clear(steps,0,steps.Length);}
 status=eco?"Tryb Eco • animacja na stronie głównej zatrzymana.":"Animacja włączona.";
 }
 Avatar homeActor; Bitmap[] steps=new Bitmap[48];Avatar previousActor;int actorWidth;
 void Actor(){
 if(player==null&&homeActor==null)homeActor=new Avatar(Avatar.HomeSkin());Avatar actor=player??homeActor;if(actor==null)return;
 int w=(int)Math.Min(224,Math.Ceiling(168*zoom));
 if(actor!=previousActor||actorWidth!=w){
 foreach(var f in steps)if(f!=null)f.Dispose();Array.Clear(steps,0,steps.Length);previousActor=actor;actorWidth=w;}
 double phaseNow=eco?0:seconds*3.35;int frameId=(int)(phaseNow*steps.Length/(2*Math.PI))%steps.Length;
 if(steps[frameId]==null){
 var bmp=new Bitmap(w,(int)Math.Ceiling(w*298/168.0),PixelFormat.Format32bppPArgb);
 using(var d=Graphics.FromImage(bmp)){
 float sc=w/168f;d.ScaleTransform(sc,sc);d.TranslateTransform(84,13);d.ScaleTransform(.83f,.83f);d.TranslateTransform(-410,-141);
 double p=frameId*(2*Math.PI/steps.Length);actor.Draw(d,spin-.43+.13*Math.Sin(p),p,actor==player&&homeSlim,true);}
 steps[frameId]=bmp;
 }
 var state=g.Save();g.InterpolationMode=InterpolationMode.NearestNeighbor;g.PixelOffsetMode=PixelOffsetMode.Half;
 int dx=(int)Math.Round((look+.4)*18);g.DrawImage(steps[frameId],new Rectangle(764+dx,121,151,268),0,0,w,steps[frameId].Height,GraphicsUnit.Pixel);g.Restore(state);
 }
 Image atlas,winter;
 void Artwork(){atlas=Image.FromStream(Pack.Resource("atlas.png"));winter=Image.FromStream(Pack.Resource("winter.png"));}
 void Cover(Image img,int x,int y,int w,int h,int r,int tile=-1){
 var bounds=new Rectangle(x,y,w,h);int iw=img.Width,ih=img.Height,sx=0,sy=0;
 if(tile>=0){iw/=3;ih/=2;sx=tile%3*iw+3;sy=tile/3*ih+3;iw-=6;ih-=6;}
 double z=Math.Min(iw/(double)w,ih/(double)h);int sw=(int)(w*z),sh=(int)(h*z);
 var state=g.Save();using(var mask=Shape(x,y,w,h,r))g.SetClip(mask);
 g.InterpolationMode=InterpolationMode.HighQualityBilinear;g.DrawImage(img,bounds,sx+(iw-sw)/2,sy+(ih-sh)/2,sw,sh,GraphicsUnit.Pixel);
 if(tile>=0||img==winter)using(var b=new LinearGradientBrush(bounds,Color.FromArgb(tile>=0?0:85,5,8,18),Color.FromArgb(240,5,8,18),90f)){
 b.Blend=new Blend{Positions=new float[]{0,.4f,.8f,1},Factors=new float[]{0,.03f,.81f,1}};g.FillRectangle(b,bounds);}
 g.Restore(state);
 }
 void Landing(){
 if(hub&&!busy){Hub();return;}
 if(busy){
 Cover(winter,0,0,1080,650,1);using(var b=new SolidBrush(Color.FromArgb(98,0,8,20)))g.FillRectangle(b,0,0,1080,650);
 Art(logo,501,244,78,78,6);T("CZUPAZ   /   "+version,260,329,560,26,15,white,true,true);
 Box(436,366,208,4,0x394252,2);Box(436+(int)(146*(.5+.5*Math.Sin(seconds*3))),366,62,4,white,2);
 T(status,68,380,944,35,14,white,false,true);
 if(download!=null){Box(904,587,144,42,stroke,10);T("Anuluj",904,587,144,42,14,white,true,true);}return;}
 T("Graj",234,11,86,50,26,white,true);
 Line(stroke,318,25,318,51);
 T("Minecraft  /  Java Edition",337,17,184,42,14,gray,true);
 bool logs=Hit(525,16,130,43,()=>OpenEvents(false));Box(525,16,130,43,logs?deep:panel,12,stroke);T(">_   Konsola",525,16,130,43,15,white,true,true);
 bool power=Hit(668,16,151,43,ToggleEco);
 Box(668,16,151,43,power?0x292f3c:panel,12,eco?0x3f896f:stroke);
 Box(684,34,8,8,eco?0x54e6ad:green,4);
 T(eco?"Eco":"Animacja",701,16,81,43,14,white,true);
 Box(777,30,30,16,eco?0x39785d:deep,8);Box(eco?793:779,32,12,12,eco?0x5fffc3:green,6);
 bool user=Hit(837,14,213,47,()=>Navigate(2));
 Box(837,14,213,47,user?0x292a33:panel,13,stroke);
 Head(849,21,33);T(nickname??"Profil gracza",893,16,128,23,14,white,true);T("Garderoba",893,37,128,19,11,gray);
 Line(gray,1022,35,1027,40,1032,35);
 PaintBanner();Actor();
 Box(270,113,170,28,0x191c2d,8,0x504366);
 Box(283,124,7,7,green,3);T("CZUPAZ   /   1.0.0",301,113,134,28,12,0xe5dcff,true);
 T("Minecraft",265,143,470,76,57,white,true);
 T((First.Pure(index)?"Vanilla":loader+" "+Pack.loaders[index])+"   /   "+First.Label(index),272,219,480,32,17,0xd8d6ed,true);
 bool play=Hit(271,294,190,57,()=>Run(true));double ease=Fade(271,294,play);
 Gradient(271,294,190,57,Blend(first,white,ease*.15),Blend(second,first,.47),13);
 using(var b=new SolidBrush(C(white)))g.FillPolygon(b,new[]{new Point(311,313),new Point(311,332),new Point(326,322)});
 T(active?"W grze":"GRAJ",341,293,118,57,19,white,true);
 bool pick=Hit(473,294,158,57,()=>versionsOpen=true);
 Box(473,294,158,57,pick?0x302941:0x1d1b2c,13,pick?green:0x514b63);
 T(version,489,295,110,32,17,white,true);T(First.Pure(index)?"Vanilla":index==0?loader:"Beta",490,320,100,24,12,0xcac1df);
 Line(white,597,320,603,326,609,320);
 Btn("Centrum",643,294,112,57,()=>{hub=true;status="";});
 bool wall=Hit(998,92,36,36,()=>{studioTab=1;Navigate(4);});
 Box(998,92,36,36,wall?deep:0x171827,10);IconAt(5,1006,100,white);
 T("Biblioteka",233,401,140,49,20,white,true);Btn("Profile",370,408,108,36,()=>hub=true);Btn("Konto",486,408,100,36,Account);Btn("Napraw",594,408,102,36,Repair);Btn("Serwer",704,408,106,36,Server);
 bool files=Hit(829,409,221,34,()=>Run(false));
 T(index>=3?"Pobierz mody":"Przygotuj pliki gry",847,409,180,34,13,files?white:green,true,true);
 Line(files?white:green,1031,427,1036,432,1041,427);Line(files?white:green,1036,418,1036,431);
 string[] titles={"Odkryj mody",index==0?"Wydajność":"Moduły HUD","Studio tekstur"};
 string[] sub={"MODRINTH",index==0?"10 MODUŁÓW":"PRAWY SHIFT","16 × 16 PX"};
 for(int j=0;j<3;j++){
 int k=j,x=234+j*276;
 bool hot=Hit(x,453,264,129,()=>{if(k==0)tab=2;if(k==1)group=index==0?10:6;if(k==2)packTab=0;Navigate(new[]{1,5,6}[k]);});
 double t=Fade(x,453,hot);int y=453-(int)(3*t);
 Cover(atlas,x,y,264,129,12,j);
 Box(x+13,y+12,107,22,0x121623,7);T(sub[j],x+13,y+12,107,22,10,0xded7ff,true,true);
 Box(x+218,y+81,34,34,hot?deep:0x151821,10);
 T(titles[j],x+15,y+86,225,31,18,white,true);
 Line(white,x+232,y+107,x+242,y+97,x+233,y+97,x+242,y+97,x+242,y+106);
 using(var pen=new Pen(C(Blend(stroke,green,t)),1.3f))using(var path=Shape(x,y,264,129,12))g.DrawPath(pen,path);
 }
 Box(234,613,7,7,green,3);
 T(status!=""?status:First.Pure(index)?"Vanilla • bez modów":index==7?"Konto Prism • IAS, jeśli dostępny.":Bridge.Installed?"Prism Portable   /   "+loader+" "+Pack.loaders[index]:"Pierwszy start pobierze Prism Portable.",251,593,641,44,13,gray);
 bool fpsHover=Hit(864,597,186,37,()=>{studioTab=2;Navigate(4);});Box(864,597,186,37,fpsHover?deep:panel,10,stroke);
 T("GUI "+uiRate+"   /   Gra "+(gameRate==260?"MAX":""+gameRate)+" FPS",864,597,186,37,13,white,true,true);
 if(versionsOpen){
 Hit(0,0,1080,650,()=>versionsOpen=false);
 using(var b=new SolidBrush(Color.FromArgb(153,4,4,10)))g.FillRectangle(b,0,0,1080,650);
 Box(345,99,480,451,panel,18,stroke);T("Wersja Minecraft",369,113,390,48,21,white,true);
 if(Hit(345,99,480,451,()=>{})){} Hit(766,112,42,44,()=>versionsOpen=false);T("×",766,112,42,44,24,gray,true,true);
 for(int j=0;j<Pack.versions.Length;j++){
 int n=j,y=164+j*46;bool hot=Hit(365,y,440,41,()=>{versionsOpen=false;Version(n);});
 Box(365,y,440,41,index==n?deep:hot?0x32313f:0x23242c,9,index==n?green:stroke);
 T(Pack.versions[j]+(j==0?"":"   Beta"),385,y,155,41,16,white,true);
 T(Mods.Loader(j)+(j==7?"  /  IAS opcjonalny":""),563,y,200,41,13,gray);
 if(index==j)Line(green,766,y+20,772,y+26,783,y+14);
 }}
 }
 bool versionsOpen;
 Bitmap banner;float bannerZoom;Image currentArt;
 void PaintBanner(){
 Image art=wallId<0?winter:Wall;
 if(banner==null||bannerZoom!=zoom||currentArt!=art){
 if(banner!=null)banner.Dispose();currentArt=art;bannerZoom=zoom;
 banner=new Bitmap((int)Math.Ceiling(816*zoom),(int)Math.Ceiling(320*zoom),PixelFormat.Format32bppPArgb);
 using(var d=Graphics.FromImage(banner)){
 d.ScaleTransform(zoom,zoom);d.SmoothingMode=SmoothingMode.AntiAlias;d.InterpolationMode=InterpolationMode.HighQualityBicubic;
 using(var mask=Shape(0,0,816,320,17))d.SetClip(mask);
 double scale=Math.Min(art.Width/816d,art.Height/320d);int sw=(int)(816*scale),sh=(int)(320*scale);
 d.DrawImage(art,new Rectangle(0,0,816,320),(art.Width-sw)/2,(art.Height-sh)/4,sw,sh,GraphicsUnit.Pixel);
 using(var shade=new LinearGradientBrush(new Rectangle(0,0,816,320),Color.FromArgb(246,14,11,33),Color.Transparent,0f)){
 shade.InterpolationColors=new ColorBlend{Colors=new[]{Color.FromArgb(245,15,12,34),Color.FromArgb(182,22,14,50),Color.FromArgb(0,15,11,28)},Positions=new[]{0f,.35f,1f}};d.FillRectangle(shade,0,0,816,320);}
 using(var shadow=new SolidBrush(Color.FromArgb(108,5,3,14)))d.FillEllipse(shadow,540,278,132,22);
 }}
 var saved=g.Save();g.ResetTransform();g.DrawImageUnscaled(banner,(int)Math.Round(px+234*zoom),(int)Math.Round(py+76*zoom));g.Restore(saved);
 }
}
