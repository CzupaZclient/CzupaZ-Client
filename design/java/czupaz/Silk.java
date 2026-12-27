package czupaz;
// Fixed-step articulated chain. Angles are integrated rather than positions so the
// length of each link stays exactly one pixel, including between simulation ticks.
final class Silk {
 boolean gliding,preview;int sample=-1;
 final float[] a=new float[16],v=new float[16],prev=new float[16],side=new float[16],before=new float[16],sv=new float[16];
 float speed,up,turn,yaw,landing,lift,clock,kick,lean,wind;boolean ground=true,init;double carry;long last;
 static float clamp(float x,float min,float max){return Math.max(min,Math.min(x,max));}
 void input(float horiz,float vertical,float heading,boolean floor){
  float diff=(heading-yaw)%360;if(diff>180)diff-=360;if(diff< -180)diff+=360;
  turn=init?clamp(diff/33,-1,1):0;init=true;yaw=heading;
  speed=clamp(horiz*3.4f,0,1);
  if(!ground&&floor)landing=clamp(-up*.66f,0,.54f);
  if(ground&&!floor&&vertical>.04f)kick=.39f;
  ground=floor;up=clamp(vertical,-1,1);
 }
 void step(boolean sprint,boolean crouch){
  clock+=1/120f;
  float air=ground?0:Math.max(0,-up)*1.25f;
  float travel=gliding?1:sprint?Math.max(.7f,speed):speed*.58f;
  float goal=gliding?1.27f+.055f*Vanity.sin(clock*5):clamp(.15f+travel*.94f+air+kick-landing,.08f,1.42f);
  lift+=(goal-lift)*.055f;lean+=((crouch?.55f:0)-lean)*.114f;
  wind+=(turn-wind)*.09f;landing*=.953f;kick*=.974f;
  System.arraycopy(a,0,prev,0,16);System.arraycopy(side,0,before,0,16);
  for(int j=0;j<16;j++){
   float u=j/15f,osc=(.028f+.05f*u+.04f*travel)*Vanity.sin(clock*(3.4f+travel*2)-u*4.9f);
   float goalAngle=lift*(1+.12f*u)+osc;
   float parent=j==0?goalAngle:prev[j-1],child=j==15?prev[j]:prev[j+1];
   float accel=360*(parent-prev[j])+75*(child-prev[j])+46*(goalAngle-prev[j])-17*Vanity.sin(prev[j]);
   v[j]=clamp(v[j]+(accel-(23-6*u)*v[j])/120,-5,5);
   float bend=clamp(prev[j]+v[j]/120,.055f,1.48f);
   if(j>0)bend=clamp(bend,a[j-1]-.135f,a[j-1]+.135f);
   if(bend==.055f||bend==1.48f)v[j]*=-.12f;
   a[j]=bend;
   float follow=j==0?0:before[j-1];
   sv[j]+=(220*(follow-before[j])-42*before[j]-wind*(13+25*u)-18*sv[j])/120;
   side[j]=clamp(before[j]+sv[j]/120,-.37f,.37f);
  }
 }
 void draw(long now,boolean crouch,boolean run,boolean anim,Vanity.Pose p,Vanity.Box out){
  if(last==0||now-last>500000000L||now<last){
   carry=0;last=now;lift=.16f;lean=crouch?.55f:0;wind=0;
   for(int i=0;i<16;i++){prev[i]=a[i]=.16f;side[i]=before[i]=v[i]=sv[i]=0;}
  }
  carry+=Math.min(.075,Math.max(0,(now-last)*1e-9));last=now;
  while(carry>=1./120){if(anim)step(run,crouch);carry-=1./120;}
  float f=(float)(carry*120),x=0,y=crouch?3:0,z=3.7f;
  for(int j=0;j<16;j++){
   float bend=anim?prev[j]+(a[j]-prev[j])*f:.2f;
   float floor=(crouch?.59f:anim?lean:0)*clamp((15-j)/4f,0,1);
   if(j>=8)floor=Math.max(floor,.065f+speed*.19f);
   bend=Math.max(floor,bend);
   float twist=anim?before[j]+(side[j]-before[j])*f:0;
   // Follow the same Y-X rotation as the cuboid renderer.
   float dx=Vanity.sin(bend)*Vanity.sin(twist),dy=(float)Math.cos(bend),dz=Vanity.sin(bend)*(float)Math.cos(twist);
   p.start(x+dx/2,y+dy/2,z+dz/2,bend,twist);
   out.draw(0,0,0,10,1.075f,.32f,-j-1);p.end();
   x+=dx;y+=dy;z+=dz;
  }
 }
}
