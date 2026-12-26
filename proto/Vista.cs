using System;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Imaging;
class Scene{
 public static Color C(int n){return Color.FromArgb(n>>16,(n>>8)&255,n&255);}
 public static Bitmap Make(int theme){
 const int zoom=3;var bmp=new Bitmap(816*zoom,294*zoom,PixelFormat.Format32bppPArgb);
 using(var g=Graphics.FromImage(bmp)){
 g.ScaleTransform(zoom,zoom);g.SmoothingMode=SmoothingMode.AntiAlias;var rand=new Random(124+theme);
 Color midnight=C(0x0d1528),glow=C(new[]{0x74ffe2,0xffbb75,0xe39fff}[theme]),sky=C(new[]{0x165577,0xa44461,0x5638a1}[theme]);
 using(var bg=new LinearGradientBrush(new Rectangle(0,0,816,214),midnight,glow,90f)){
 bg.InterpolationColors=new ColorBlend{Colors=new[]{midnight,sky,glow},Positions=new[]{0f,.59f,1f}};g.FillRectangle(bg,0,0,816,294);
 }
 for(int j=0;j<90;j++){
 int x=rand.Next(300,820),y=rand.Next(145);float r=rand.Next(5,19)*.1f;
 using(var br=new SolidBrush(Color.FromArgb(rand.Next(70,240),Color.White)))g.FillEllipse(br,x,y,r,r);
 }
 for(int a=0;a<3;a++){
 for(int j=0;j<260;j++){
 double x=260+j*2.25, y=75+a*17+26*Math.Sin(x*.012+a*.4)+20*Math.Cos(x*.019+a*.2);
 using(var b=new LinearGradientBrush(new RectangleF((float)x,(float)y-96,3,102),Color.Transparent,Color.FromArgb((int)(7+Math.Sin(x*.04)*4+rand.Next(12)),glow),90f))g.FillRectangle(b,(float)x,(float)y-95,2.4f,94);
 }}
 for(int j=110;j>32;j-=2)using(var b=new SolidBrush(Color.FromArgb(4,glow)))g.FillEllipse(b,612-j,97-j,2*j,2*j);
 using(var b=new LinearGradientBrush(new Rectangle(572,56,80,82),C(0xfffce9),glow,90f))g.FillEllipse(b,574,59,76,76);
 for(int j=0;j<3;j++)using(var p=new Pen(Color.FromArgb(135-j*25,Color.White),.7f))g.DrawEllipse(p,558-j*21,43-j*21,108+j*42,108+j*42);
 for(int j=0;j<4;j++){
 int x=430+j*89,y=28+rand.Next(69);
 using(var p=new Pen(Color.FromArgb(127,Color.White),.65f))g.DrawLine(p,x,y,x+42,y-23);
 }
 for(int k=0;k<4;k++){
 var pts=new PointF[106];pts[104]=new PointF(824,224);pts[105]=new PointF(0,224);
 double jitter=0;
 for(int j=0;j<104;j++){
 int x=j*8;jitter=jitter*.77+rand.NextDouble()*11-5;
 pts[j]=new PointF(x,(float)(167+15*k-0.24*Math.Abs(x-610)-Math.Abs(21*Math.Cos(x*.024+k))+jitter));
 }
 using(var b=new SolidBrush(Color.FromArgb(85+40*k,midnight)))g.FillPolygon(b,pts);
 }
 using(var lake=new LinearGradientBrush(new Rectangle(0,208,816,86),sky,midnight,90f))g.FillRectangle(lake,0,208,816,86);
 for(int j=0;j<720;j++){
 int y=rand.Next(209,294),x=rand.Next(200,818);
 using(var p=new Pen(Color.FromArgb(rand.Next(8,Math.Abs(x-612)<rand.Next(12,44)?145:40),glow),.75f))g.DrawLine(p,x,y,x+rand.Next(5,33),y);
 }
 for(int k=0;k<3;k++){
 Color forest=C(new[]{0x132a3c,0x101e32,0x0b1120}[k]);
 using(var b=new SolidBrush(forest))for(int j=0;j<160;j++){
 float x=rand.Next(170,818),distance=Math.Abs(x-607);
 if(distance<56+k*34)continue;
 float y=204+k*18+distance*.09f+(float)Math.Cos(x*.03+k)*5;
 g.FillPolygon(b,new[]{new PointF(x-14,y),new PointF(x+14,y),new PointF(x+(x>607?210:-210),y+105),new PointF(x+(x>607?160:-160),y+105)});
 float height=(float)(rand.NextDouble()*.64+.3)*(distance-23)*(k+1)*.34f;
 if(height>210)height=195;
 g.FillRectangle(b,x-1,y-height,2,height+5);
 for(int a=0;a<9;a++){
 float w=height*(a+2)*.021f,h=y-height+height*a*.087f;
 g.FillPolygon(b,new[]{new PointF(x,h),new PointF(x-w,h+height*.3f),new PointF(x,h+height*.26f),new PointF(x+w,h+height*.3f)});
 }}}
 using(var b=new LinearGradientBrush(new Rectangle(0,0,816,294),midnight,Color.Transparent,0f)){
 b.InterpolationColors=new ColorBlend{Colors=new[]{C(0x11192c),Color.FromArgb(210,midnight),Color.FromArgb(0,midnight),Color.FromArgb(0,midnight)},Positions=new[]{0f,.29f,.65f,1f}};g.FillRectangle(b,0,0,816,294);
 }
 }
 return bmp;
 }
}
