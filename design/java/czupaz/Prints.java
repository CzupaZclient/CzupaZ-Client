package czupaz;
import java.awt.*;
import java.awt.image.*;
import java.util.Random;
import java.io.*;
import javax.imageio.ImageIO;
public class Prints {
 static BufferedImage paint(int id,int rgb,float t,int width){
  int i=Vanity.type(id);
  BufferedImage pic=new BufferedImage(width,width/2,2);
  Graphics2D g=pic.createGraphics();g.scale(width/256.,width/256.);
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  Color col=new Color(rgb);
  g.setPaint(new GradientPaint(0,0,new Color(0x08091d),0,128,col.darker()));
  g.fillRect(0,0,256,128);Random r=new Random(31+i);
  int tick=(int)(t*30);
  for(int j=0;j<90;j++){g.setColor(new Color(255,255,255,75+(int)(70*Math.sin(j+t*3))));g.fillRect(r.nextInt(160),r.nextInt(128),2,1);}
  if(id==38){
   g.setStroke(new BasicStroke(1.5f));
   for(int layer=0;layer<4;layer++){
    g.setColor(new Color(rgb&0xffffff|(60+layer*35)<<24,true));
    for(int x=0;x<160;x+=2){
     double a=x*.055+t+layer*.51;
     int h=(int)(92+layer*6+Math.sin(a)*8+Math.cos(a*2-t)*3);
     g.drawLine(x,h,x+1,h+1);
    }
   }
   g.translate(80,54);g.scale(1.85,1);
   for(int j=0;j<4;j++){
    g.rotate(Math.PI/2);
    g.setColor(new Color(Vanity.light(rgb,.16f+.15f*(float)Math.sin(t+j))));
    g.fillRoundRect(1,1,25,25,17,17);
   }
   g.setStroke(new BasicStroke(6,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
   g.setColor(new Color(0x07192b));g.drawArc(-14,-14,28,28,45,270);
   g.setColor(Color.WHITE);
   for(int j=0;j<8;j++){
    double a=t+Math.PI*j/4;g.fillOval((int)(37*Math.cos(a))-1,(int)(37*Math.sin(a))-1,3,3);
   }
   g.scale(1/1.85,1);g.translate(-80,-54);
  }else if(i==3||i==6||i==17){
   for(int j=0;j<900;j++){
    double a=j*2.094+j*.005+t,rad=j*.09;int x=80+(int)(Math.cos(a)*rad)+r.nextInt(15)-7,y=62+(int)(Math.sin(a)*rad*.64)-x/5+16+r.nextInt(12);
    g.setColor(j%4==0?new Color(255,255,255,175):new Color(rgb&0xffffff|0x80000000,true));g.fillOval(x,y,j%6+1,2);
   }
   g.setColor(Color.WHITE);g.fillOval(53,50,54,34);g.setColor(i==6?Color.BLACK:col);g.fillOval(56,52,48,30);
  }else if(i==4||i==12||i==0||i==8){
   for(int j=0;j<12;j++){
    g.setColor(new Color(Vanity.tone(rgb,.35f+j*.07f)));int[] x=new int[83],y=new int[83];
    for(int a=0;a<=80;a++){x[a]=2*a;y[a]=30+j*7+(int)((i==4?23:10)*Math.sin(t*3+a*(i==4?.48:.12)+j*.34)+9*Math.cos(a*.21-t*2));}
    x[81]=160;y[81]=y[82]=128;g.fillPolygon(x,y,83);
   }
  }else if(i==1||i==13){
   g.setColor(col);g.fillOval(26,22,108,68);g.setColor(new Color(0x090b20));
   if(i==1)g.fillOval(36+(int)(6*Math.sin(t)),14,108,68);
   else{g.fillOval(44,55,72,48);g.fillRect(56,83,48,45);g.fillPolygon(new int[]{25,80,135,80},new int[]{75,52,75,82},4);}
  }else if(i==2||i==14||i==16||i==19){
   for(int a=0;a<8;a++)for(int j=0;j<16;j++){
    g.setColor(i==16?Color.getHSBColor((float)(t/6.283+j*.05+a*.04),.84f,1):((a+j)%2==0?col:col.darker().darker()));
    if(i==2||i==16||((r.nextInt(90)+tick)%40<10))g.fillRect(a*20,j*8,20,i==14?3:8);
   }
  }else if(i==5){r.setSeed((long)(t*5));g.setStroke(new BasicStroke(3));int x=80;
   for(int j=0;j<16;j++){int n=x+r.nextInt(48)-23;g.setColor(col);g.drawLine(x,j*8,n,j*8+8);g.setColor(Color.WHITE);g.drawLine(x+2,j*8,n+2,j*8+8);x=Math.max(24,Math.min(136,n));}
  }else if(i==10){for(int j=0;j<10;j++){int h=r.nextInt(65)+20;g.setColor(Color.BLACK);g.fillRect(j*16,h,15,128);g.setColor(col);for(int a=h+2;a<126;a+=6)g.fillRect(j*16+3,a,7,2);}}
  else if(i==9||i==11){for(int j=0;j<8;j++)for(int s:new int[]{-1,1}){g.setColor(j%2==0?col:Color.WHITE);g.fillOval(74+s*(j*9+8),46-j*4+(int)(7*Math.sin(t*2)),13,58-j*3);}if(i==11){g.setColor(Color.BLACK);g.fillRect(65,35,30,58);g.setColor(col);g.fillRect(68,45,24,4);}}
  else if(i==15){g.setColor(col);g.fillRoundRect(30,26,100,75,36,26);g.setColor(Color.WHITE);g.fillArc(43,37,77,51,40,280);g.setColor(col);g.fillOval(59,47,44,31);}
  for(int j=0;j<45;j++){int x=r.nextInt(160),y=(r.nextInt(128)+(int)(t*20.372))%128;g.setColor(i==7?new Color(0xffbbd9):new Color(255,255,255,140));
   if(i==7)g.fillOval(x+(int)(9*Math.sin(j+t)),y,9,4);else if(i==10)g.fillRect(x,y,1,7);else if(i==4||i==18||i==15)g.fillRect(x,128-y,3,2);}
  g.setColor(new Color(255,255,255,100));g.drawRect(3,2,153,123);g.dispose();return pic;
 }
 static BufferedImage wrap(BufferedImage src,int size){
  BufferedImage dst=new BufferedImage(size,size/2,2);Graphics2D g=dst.createGraphics();
  int h=size/2,w=size*10/32;
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  g.drawImage(src,size/32,0,w,h,null);g.drawImage(src,22*size/32,0,-w,h,null);g.dispose();return dst;
 }
 public static void main(String[] args)throws Exception{
  File out=new File(args[0]);BufferedImage atlas=new BufferedImage(2048,2048,2);Graphics2D g=atlas.createGraphics();
  for(int id=0;id<40;id++){
   BufferedImage raw=paint(id,Vanity.rgb(id),.58f,512);
   BufferedImage view=raw.getSubimage(0,0,320,256);
   g.drawImage(view,id%8*256+56,id/8*256+12,144,232,null);
   ImageIO.write(wrap(view,512),"png",new File(out,"silk"+id+".png"));
  }
  g.dispose();ImageIO.write(atlas,"png",new File(out,"prints.png"));
 }
}
