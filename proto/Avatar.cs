using System;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Imaging;
using System.Collections.Generic;
using System.Linq;
class Avatar:IDisposable{
 class Face{public Bitmap tex;public PointF[] pts; public double depth;}
 Dictionary<string,Bitmap> images=new Dictionary<string,Bitmap>();
 List<Face> faces=new List<Face>();Bitmap bmp;
 double yaw,bounce,sway;
 public Avatar(Bitmap b){bmp=b;}
 public void Dispose(){foreach(var im in images.Values)im.Dispose();bmp.Dispose();}
 public static Bitmap HomeSkin(){
 var vanilla=System.IO.Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData),".minecraft");
 foreach(string version in new[]{"1.21.11","1.21.8","1.21.5","1.21.4","1.21.1","1.20.1"})
 foreach(string file in new[]{System.IO.Path.Combine(Bridge.Data,"versions",version,version+".jar"),System.IO.Path.Combine(vanilla,"versions",version,version+".jar"),System.IO.Path.Combine(Bridge.Data,"libraries","com","mojang","minecraft",version,"minecraft-"+version+"-client.jar")})try{
 if(!System.IO.File.Exists(file))continue;
 using(var input=System.IO.File.OpenRead(file))using(var jar=new System.IO.Compression.ZipArchive(input)){
 var entry=jar.GetEntry("assets/minecraft/textures/entity/player/wide/steve.png");
 if(entry==null||entry.Length>65536)continue;
 using(var stream=entry.Open())using(var bytes=new System.IO.MemoryStream()){
 stream.CopyTo(bytes);bytes.Position=0;using(var raw=new Bitmap(bytes))if(raw.Width==64&&raw.Height==64)return Relief(new Bitmap(raw));}
 }
 }catch(Exception){}
 // Offline preview based on the outfit in the supplied reference.
 Bitmap b=new Bitmap(64,64);
 using(var d=Graphics.FromImage(b)){
 Action<int,int,int,int,int> paint=(x,y,w,h,rgb)=>{using(var brush=new SolidBrush(Scene.C(rgb)))d.FillRectangle(brush,x,y,w,h);};
 paint(0,0,32,16,0x362319);paint(0,11,24,5,0xb87c58);paint(9,10,6,2,0xbb815c);
 paint(9,12,6,1,0xf2eee6);paint(11,12,2,1,0xbe8055);paint(10,12,1,1,0x493da2);paint(13,12,1,1,0x493da2);
 paint(11,13,2,1,0x924632);paint(10,14,4,2,0x512d1d);paint(11,14,2,1,0x9c5037);
 paint(16,16,24,16,0x00a9a9);paint(22,20,4,1,0xb67a59);paint(23,21,2,1,0xb87c58);paint(21,24,1,6,0x009699);paint(25,23,1,6,0x0db7b7);
 for(int j=0;j<2;j++){int x=j==0?40:32,y=j==0?16:48;paint(x,y,16,16,0xb57b58);paint(x,y,16,8,0x00aaaa);paint(j*16,y,16,16,0x4337a4);paint(j*16,y+14,16,2,0x4a4240);paint(j*16+4,y+10,4,1,0x382e92);}
 }
 var rng=new Random(14);
 for(int x=0;x<64;x++)for(int y=0;y<64;y++){Color c=b.GetPixel(x,y);if(c.A==0)continue;int n=rng.Next(-10,11);b.SetPixel(x,y,Color.FromArgb(Math.Max(0,c.R+n),Math.Max(0,c.G+n),Math.Max(0,c.B+n)));}
 return Relief(b);
 }
 static Bitmap Relief(Bitmap b){
 // Give the classic skin a raised hairline, cuffs, seams and boots.
 Action<int,int,int,int> copy=(x,y,dx,dy)=>{if(b.GetPixel(x+dx,y+dy).A==0)b.SetPixel(x+dx,y+dy,b.GetPixel(x,y));};
 for(int x=0;x<32;x++)for(int y=0;y<16;y++)if(y<10||x>=24||((x<8||x>=16)&&y<11)||(y==10&&(x==8||x==15)))copy(x,y,32,0);
 for(int x=0;x<24;x++)copy(16+x,31,0,16);
 for(int j=0;j<2;j++)for(int x=0;x<16;x++){
 copy((j==0?40:32)+x,j==0?23:55,j==0?0:16,j==0?16:0);
 for(int k=0;k<2;k++)copy(j*16+x,(j==0?30:62)+k,j==0?0:-16,j==0?16:0);}
 return b;
 }
 public static Bitmap Example(Image logo){
 var b=new Bitmap(64,64);
 using(var g=Graphics.FromImage(b)){
 g.Clear(Color.Transparent);
 Action<int,int,int,int,int> fill=(x,y,w,h,c)=>{using(var br=new SolidBrush(Scene.C(c)))g.FillRectangle(br,x,y,w,h);};
 fill(0,0,32,16,0x23663c);fill(0,8,32,8,0x362d2f);fill(0,8,32,4,0x278f28);
 for(int y=0;y<8;y++)for(int x=0;x<8;x++)b.SetPixel(8+x,8+y,((Bitmap)logo).GetPixel(57+x*56,57+y*56));
 fill(16,16,24,16,0x1b2537);fill(20,20,8,2,0x51dd76);fill(21,22,6,1,0x309754);
 fill(22,23,1,3,0xe0fff3);fill(25,23,1,3,0xe0fff3);fill(20,30,8,1,0x344256);
 fill(21,27,6,2,0x33415b);fill(33,22,6,5,0x5fda62);fill(34,23,1,1,0x13182d);fill(37,23,1,1,0x13182d);fill(35,25,2,1,0x13182d);
 for(int i=0;i<2;i++){
 int u=i==0?40:32,v=i==0?16:48;
 fill(u,v,16,16,0x26374a);fill(u,v+4,16,2,0x57da7b);fill(u,v+11,16,1,0x65ef99);fill(u,v+13,16,3,0xd19367);
 u=i*16;fill(u,v,16,16,0x161b2b);fill(u,v+7,16,3,0x232e48);fill(u,v+13,16,2,0x71da78);fill(u,v+15,16,1,0xe6f4f1);
 }
 }
 var rand=new Random(128);
 for(int y=0;y<64;y++)for(int x=0;x<64;x++){
 var c=b.GetPixel(x,y);if(c.A==0)continue;int v=rand.Next(-6,7);
 b.SetPixel(x,y,Color.FromArgb(Math.Max(0,Math.Min(255,c.R+v)),Math.Max(0,Math.Min(255,c.G+v)),Math.Max(0,Math.Min(255,c.B+v))));
 }return b;
 }
 Bitmap Texture(int u,int v,int w,int h,int du,int dv,int shade){
 string key=u+"."+v+"."+w+"."+h+"."+shade;
 if(images.ContainsKey(key))return images[key];
 Bitmap tex=new Bitmap(w*8,h*8);
 using(var g=Graphics.FromImage(tex)){
 for(int a=0;a<w;a++)for(int b=0;b<h;b++){
 var c=bmp.GetPixel(u+a,v+b);if(c.A==0)continue;
 double f=shade/100.0;
 var color=Color.FromArgb(c.A,(int)(c.R*f),(int)(c.G*f),(int)(c.B*f));
 using(var brush=new SolidBrush(color))g.FillRectangle(brush,a*8,b*8,8,8);
 }}
 images[key]=tex;return tex;
 }
 void Part(float x,float y,int w,int h,int d,int u,int v,int du,int dv,double angle,double swivel=0){
 double cs=Math.Cos(yaw+swivel),sn=Math.Sin(yaw+swivel),ca=Math.Cos(angle),sa=Math.Sin(angle);
 for(int layer=0;layer<=1;layer++){double extra=layer*(w==8&&h==8?.54:.3);int tu=u+layer*du,tv=v+layer*dv;
 PointF[] p=new PointF[8];double[] depths=new double[8];
 for(int j=0;j<8;j++){
 double xx=((j&1)-.5)*(w+extra*2),yy=((j>>1)&1)*(h+extra*2)-extra,zz=((j>>2)-.5)*(d+extra*2);
 double z=zz*ca+yy*sa,dy=y+yy*ca-zz*sa;
 double X=x*Math.Cos(yaw)+xx*cs+z*sn,Z=-x*Math.Sin(yaw)-xx*sn+z*cs;
 p[j]=new PointF((float)(410+sway+X*10.15),(float)(151+bounce+(dy*.989+Z*.148)*10.15));depths[j]=Z*.989-dy*.148;
 }
 Action<int,int,int,int,int,int,int,int> quad=(a,b,c,tx,ty,tw,th,dark)=>{
 var l=p[a];var r=p[b];var k=p[c];
 if((r.X-l.X)*(k.Y-l.Y)-(r.Y-l.Y)*(k.X-l.X)<.02)return;
 faces.Add(new Face{tex=Texture(tu+tx,tv+ty,tw,th,du,dv,dark),pts=new[]{l,r,k},depth=(depths[b]+depths[c])/2});
 };
 quad(4,5,6,d,d,w,h,100);quad(1,0,3,2*d+w,d,w,h,88);
 quad(0,4,2,0,d,d,h,76);quad(5,1,7,d+w,d,d,h,85);
 quad(0,1,4,d,0,w,d,96);quad(6,7,2,d+w,0,w,d,64);}
 }
 public void Draw(Graphics g,double turn,double time,bool slim,bool walk){
 faces.Clear();yaw=turn;double step=.414*Math.Sin(time)+.029*Math.Sin(3*time);
 double swing=.34*Math.Sin(time-.17)+.038*Math.Sin(2*time);
 double twist=.085*Math.Sin(time+.26);sway=2.65*Math.Cos(time-.25);
 bounce=4.8-4.1*Math.Cos(2*time)+.45*Math.Sin(4*time);
 int arm=slim?3:4;
 Part(0,0,8,8,8,0,0,32,0,.018*Math.Cos(2*time),.07*Math.Sin(time*.5)-twist*.32);
 Part(0,8,8,12,4,16,16,0,16,0,twist);
 Part(-4-arm*.5f,8,arm,12,4,40,16,0,16,-swing-.025,twist);
 Part(4+arm*.5f,8,arm,12,4,32,48,16,0,swing-.025,twist);
 Part(-2,20,4,12,4,0,16,0,16,step,-twist*.5);Part(2,20,4,12,4,16,48,-16,0,-step,-twist*.5);
 var state=g.Save();using(var mat=g.Transform)foreach(var face in faces)mat.TransformPoints(face.pts);g.ResetTransform();g.InterpolationMode=InterpolationMode.NearestNeighbor;g.PixelOffsetMode=PixelOffsetMode.Half;
 foreach(var f in faces.OrderBy(a=>a.depth))g.DrawImage(f.tex,f.pts,new RectangleF(0,0,f.tex.Width,f.tex.Height),GraphicsUnit.Pixel);
 g.Restore(state);
 }
}
