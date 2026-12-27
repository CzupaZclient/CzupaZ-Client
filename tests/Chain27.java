package czupaz;
public class Chain27 implements Vanity.Pose,Vanity.Box{
 int n;float ex,ey,ez,maxError;
 public void start(float x,float y,float z,float a,float b){
  float dx=(float)(Math.sin(a)*Math.sin(b)*.5),dz=(float)(Math.sin(a)*Math.cos(b)*.5),dy=(float)(Math.cos(a)*.5);
  if(n%16!=0)maxError=Math.max(maxError,Math.abs(x-dx-ex)+Math.abs(y-dy-ey)+Math.abs(z-dz-ez));
  ex=x+dx;ey=y+dy;ez=z+dz;n++;
 }
 public void end(){}
 public void draw(float x,float y,float z,float w,float h,float d,int c){}
 public static void main(String[] args){
  for(int hz:new int[]{30,60,144,240,360}){
   var s=new Silk();var c=new Chain27();
   for(int f=0;f<hz*10;f++){
    float t=f/(float)hz;
    s.input(.29f,t<3?.26f:-.49f,(t*300)%360,t<2||t>4);
    s.draw(1+(long)(1e9*f/hz),t>6&&t<7,t>1&&t<5,true,c,c);
   }
   assert c.n==hz*160&&c.maxError<.00001f;System.out.println(hz+" Hz: max joint delta "+c.maxError);
  }
 }
}
