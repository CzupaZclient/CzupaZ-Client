using System;
using System.IO;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Windows.Forms;
using System.Linq;
using System.Globalization;
using System.Text;
partial class Window{
 int first=0x8555ed,second=0xad80ff,wallId=-1,studioTab,studioDrag,endpoint,uiRate=120,gameRate=120;
 bool sync;
 Bitmap custom;
 string studioPath{get{return Path.Combine(Pack.root,"studio2.txt");}}
 string customPath{get{return Path.Combine(Pack.root,"studio-wall.png");}}
 int IntervalMs{get{return Math.Max(4,(int)Math.Round(1000d/uiRate));}}
 int WallIndex{get{return wallId<0?index%3:wallId;}}
 Bitmap Wall{get{if(WallIndex==3&&custom!=null)return custom;int n=WallIndex%3;
 if(scenes[n]==null)try{scenes[n]=Sky(n);}catch(Exception err){Boot.Note(err.ToString());scenes[n]=new Bitmap(winter);}
 return scenes[n];}}
 string WallTitle{get{return new[]{"Polarna dolina","Bursztynowy las","Fioletowy zmierzch","Moja tapeta"}[WallIndex];}}
 int SafeColor(int c){Color t=C(c);return t.R*.3+t.G*.59+t.B*.11<139?Blend(c,white,.58):c;}
 readonly int[] rates={30,60,90,120,144,165,240};
 readonly int[] caps={30,60,90,120,140,160,180,240,260};
 void ReadStudio(){
 Directory.CreateDirectory(Pack.root);
 try{
 if(File.Exists(customPath))using(var orig=new Bitmap(customPath))custom=new Bitmap(orig);
 if(File.Exists(studioPath)){
 var t=File.ReadAllLines(studioPath).Select(int.Parse).ToArray();
 if(t.Length!=6||!rates.Contains(t[3])||!caps.Contains(t[4]))return;
 first=t[0]&0xffffff;second=t[1]&0xffffff;wallId=Math.Max(-1,Math.Min(custom==null?2:3,t[2]));uiRate=t[3];gameRate=t[4];sync=t[5]==1;
 }}catch(Exception){status="Nie udało się odczytać motywu.";}
 }
 void WriteTheme(){Directory.CreateDirectory(Game.Home(index));File.WriteAllLines(Path.Combine(Game.Home(index),"czupaz-theme.txt"),new[]{green.ToString("X6"),SafeColor(second).ToString("X6")});}
 void SaveStudio(){
 heroIndex=-1;
 try{File.WriteAllLines(studioPath,new[]{first,second,wallId,uiRate,gameRate,sync?1:0}.Select(t=>t.ToString()));WriteTheme();}
 catch(Exception e){Error(e);}Invalidate();
 }
 void Gradient(int x,int y,int w,int h,int a,int b,int r){
 using(var shape=Shape(x,y,w,h,r))using(var brush=new LinearGradientBrush(new Rectangle(x,y,w,h),C(a),C(b),20f))g.FillPath(brush,shape);
 }
 void StudioTabs(){
 for(int i=0;i<3;i++){int n=i;Btn(new[]{"Paleta","Tapeta","FPS"}[i],634+i*141,22,133,40,()=>{studioTab=n;transition=1;status="";},studioTab==i);}
 }
 int SelectedColor{get{return endpoint==0?first:second;}set{if(endpoint==0)first=value;else second=value;}}
 static int Hue(double t){
 int[] stops={0xff0000,0xffff00,0x00ff00,0x00ffff,0x0000ff,0xff00ff,0xff0000};
 t=Math.Min(.999999,Math.Max(0,t))*6;int ix=(int)t;int result=0;
 for(int shift=0;shift<24;shift+=8)result|=(int)Math.Round(((stops[ix]>>shift)&255)*(1-t+ix)+((stops[ix+1]>>shift)&255)*(t-ix))<<shift;
 return result;
 }
 double hue=.47;
 void Pick(){
 if(studioDrag==1){
 double s=Math.Max(0,Math.Min(1,(mouse.X-254)/354d)),v=Math.Max(0,Math.Min(1,1-(mouse.Y-165)/161d));
 SelectedColor=Blend(0,Blend(0xffffff,Hue(hue),s),v);
 }else if(studioDrag==2){
 hue=Math.Min(1,Math.Max(0,(mouse.X-254)/354d));SelectedColor=Hue(hue);
 }Invalidate();
 }
 void SelectStop(int k){endpoint=k;hue=C(SelectedColor).GetHue()/360.0;}
 void Paste(){
 string s=Clipboard.GetText().Trim().TrimStart('#');int val;
 if(s.Length!=6||!int.TryParse(s,NumberStyles.HexNumber,CultureInfo.InvariantCulture,out val)){status="Skopiuj kod HEX, np. #A580FF.";return;}
 SelectedColor=val;SelectStop(endpoint);SaveStudio();
 }
 void Palette(){
 Box(234,84,394,489,panel,18,stroke);Box(644,84,406,489,panel,18,stroke);
 T("Własny gradient",254,96,330,43,20,white,true);
 T("Przeciągnij kursor po palecie",254,132,340,23,13,gray);
 using(var brush=new LinearGradientBrush(new Rectangle(254,165,354,161),Color.White,C(Hue(hue)),0f))g.FillRectangle(brush,254,165,354,161);
 using(var brush=new LinearGradientBrush(new Rectangle(254,165,354,161),Color.FromArgb(0,0,0,0),Color.Black,90f))g.FillRectangle(brush,254,165,354,161);
 Color z=C(SelectedColor);int hi=Math.Max(z.R,Math.Max(z.G,z.B)),lo=Math.Min(z.R,Math.Min(z.G,z.B));
 float cx=254+354*(hi==0?0:1-lo/(float)hi),cy=326-161*hi/255f;
 using(var p=new Pen(Color.Black,4))g.DrawEllipse(p,cx-6,cy-6,12,12);
 using(var p=new Pen(Color.White,2))g.DrawEllipse(p,cx-6,cy-6,12,12);
 for(int i=0;i<6;i++)using(var brush=new LinearGradientBrush(new Rectangle(254+59*i,340,59,15),C(Hue(i/6d)),C(Hue((i+1)/6d)),0f))g.FillRectangle(brush,254+59*i,340,59,15);
 Box(252+(int)(354*hue),337,4,21,white,2);
 Hit(254,165,355,162,()=>{studioDrag=1;Capture=true;Pick();});
 Hit(254,337,355,22,()=>{studioDrag=2;Capture=true;Pick();});
 for(int j=0;j<2;j++){int n=j,x=254+j*181,c=j==0?first:second;
 Hit(x,375,173,44,()=>SelectStop(n));Box(x,375,173,44,bg,10,j==endpoint?green:stroke);Box(x+11,385,24,24,c,6,stroke);T((j==0?"A":"B")+"   #"+c.ToString("X6"),x+45,375,126,44,15,white,true);}
 Gradient(254,432,354,37,first,second,10);
 Btn("Wklej HEX",254,486,171,43,Paste);
 Btn("Jeden kolor",437,486,171,43,()=>{first=second=SelectedColor;SaveStudio();});
 T("Motyw zapisuje się automatycznie",255,533,350,29,13,gray);
 T("Gotowe motywy",664,96,357,43,20,white,true);
 string[] names={"Midnight","Sakura","Żabka","Lava","Vaporwave","Barbiecore","Limonka","Cotton candy","Synthwave","Matcha","Wojak","Peach"};
 int[] a={0x8555ed,0xff9bc9,0x9dfa31,0xff4a37,0x21e4fe,0xff2f91,0xfaff29,0xffc7eb,0xb671ff,0xb1de9a,0x787e85,0xfba673};
 int[] b={0xad80ff,0x9086ff,0x0e9676,0xffce52,0xc64dff,0xfb87d7,0x20ee64,0x91ceff,0xfa4978,0xffecd4,0xffffff,0xff90b6};
 for(int j=0;j<12;j++){int n=j,x=664+j%2*187,y=151+j/2*67;bool over=Hit(x,y,178,58,()=>{first=a[n];second=b[n];SelectStop(0);SaveStudio();});
 Box(x,y,178,58,over?stroke:bg,10,first==a[j]&&second==b[j]?green:stroke);Gradient(x+8,y+8,162,16,a[j],b[j],6);T(names[j],x+10,y+26,158,26,14,white,true);}
 }
 void LoadWall(){
 using(var dlg=new OpenFileDialog{Filter="Grafika|*.jpg;*.jpeg;*.png;*.bmp"}){
 if(dlg.ShowDialog()!=DialogResult.OK)return;
 using(var img=Image.FromFile(dlg.FileName)){
 var bm=new Bitmap(2448,882);using(var draw=Graphics.FromImage(bm)){
 draw.InterpolationMode=InterpolationMode.HighQualityBicubic;double d=Math.Max(2448d/img.Width,882d/img.Height);int w=(int)Math.Ceiling(img.Width*d),h=(int)Math.Ceiling(img.Height*d);draw.DrawImage(img,(2448-w)/2,(882-h)/2,w,h);}
 bm.Save(customPath,System.Drawing.Imaging.ImageFormat.Png);if(custom!=null)custom.Dispose();custom=bm;wallId=3;SaveStudio();
 }}}
 void Wallpaper(){
 DrawSky(green);T(WallTitle,264,248,730,66,34,white,true);
 T("PODGLĄD  /  STRONA GŁÓWNA",266,308,703,33,13,green,true);
 for(int j=0;j<4;j++){int n=j,x=234+j*206;Btn(new[]{"Polarna dolina","Bursztynowy las","Fioletowy zmierzch","Własna"}[j],x,403,198,49,()=>{if(n==3&&custom==null)LoadWall();else{wallId=n;SaveStudio();}},wallId==j);}
 Btn("Wczytaj PNG lub JPG",234,480,280,52,LoadWall,true);Btn("Dopasuj do wersji",525,480,244,52,()=>{wallId=-1;SaveStudio();},wallId<0);
 T("Obraz zostanie przycięty do proporcji banera.",235,540,799,35,14,gray);
 }
 public static void SetGameFps(int i,int rate,bool vsync){
 string dir=Game.Home(i);Directory.CreateDirectory(dir);string p=Path.Combine(dir,"options.txt");
 var lines=File.Exists(p)?File.ReadAllLines(p).ToList():new System.Collections.Generic.List<string>();
 lines.RemoveAll(t=>t.StartsWith("maxFps:")||t.StartsWith("enableVsync:"));
 lines.Add("maxFps:"+rate);lines.Add("enableVsync:"+(vsync?"true":"false"));
 string tmp=p+".czupaz-"+Guid.NewGuid().ToString("N");File.WriteAllLines(tmp,lines,new UTF8Encoding(false));
 if(File.Exists(p))File.Replace(tmp,p,p+".czupaz.bak");else File.Move(tmp,p);
 }
 void Performance(){
 Box(234,84,816,188,panel,18,stroke);Box(234,292,816,281,panel,18,stroke);
 T("Animacje launchera",260,99,670,44,22,white,true);
 T("Docelowe FPS interfejsu. Ustawienie działa od razu.",261,141,760,36,15,gray);
 for(int i=0;i<rates.Length;i++){int r=rates[i];Btn(""+r,260+i*110,193,101,48,()=>{uiRate=r;if(ticker!=null)ticker.Change(0,IntervalMs);SaveStudio();},uiRate==r);}
 T("Limit FPS w grze   /   "+version,260,307,740,43,21,white,true);
 T("Wybierz profil na stronie głównej. Limit zapiszesz tylko dla wybranej wersji.",261,350,766,35,15,gray);
 for(int i=0;i<caps.Length;i++){int r=caps[i];Btn(r==260?"MAX":""+r,260+i*85,400,77,43,()=>{gameRate=r;SaveStudio();},gameRate==r);}
 Btn("VSync   /   "+(sync?"Wł.":"Wył."),260,478,182,52,()=>{sync=!sync;SaveStudio();},sync);
 Btn("Zapisz dla "+version,747,478,274,52,()=>{if(active){status="Zamknij grę przed zapisaniem limitu.";return;}SetGameFps(index,gameRate,sync);status="Zapisano limit FPS dla "+version+".";},true);
 T("VSync może ograniczyć FPS do częstotliwości monitora.",261,535,754,26,13,gray);
 }
 void Studio(){if(studioTab==0)Palette();else if(studioTab==1)Wallpaper();else Performance();}
}
