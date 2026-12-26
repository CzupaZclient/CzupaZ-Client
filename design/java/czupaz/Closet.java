package czupaz;
import java.util.*;
import static czupaz.Vanity.*;
class Closet {
 int sel=-1,tab,filter=-1,page,col;float rot=.38f,target=.38f;String query="";boolean typing;
 static String keys="ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
 static final String[] tabs={"Peleryny","Głowa","Plecy","Pety","Efekty","Ulubione","Zestawy","Ustawienia"};
 static final String[] sizes={"64","256","512","1024","2048"},rates={"24","30","60"};
 static String label(int i){return i==39?"Custom • PNG":name(i);}
 int[] visible=new int[9];int count;
 Frost f;
 String fav(int id){return key(f.player)+".fav."+id;}
 String slot(int i){return key(f.player)+".slot."+i;}
 void button(int id,int x,int y,int w,int h,String label,boolean on){
  f.visible[id]=true;int[] a=f.hits[id];a[0]=x;a[1]=y;a[2]=w;a[3]=h;
  boolean hot=f.mx>=x&&f.mx<x+w&&f.my>=y&&f.my<y+h;
  float m=f.heat[id]=(float)Math.max(0,Math.min(1,f.anim?f.heat[id]+(hot?f.dt:-f.dt)*7:hot?1:0));
  f.glass(3,x,y,w,h,f.alpha);
  if(on||m>0)f.sprite(15,x,y,w,h,(int)(f.alpha*(on?.95:.65*m)));
  if(on)f.rect(x+3,y+8,3,h-16,0xff54c9ff);
  if(!label.isEmpty())f.text(label,x+w/2,y+h/2,18,w-16,f.alpha);
 }
 void click(Frost f,int n){
  if(n>=105&&n<=108){f.cloud(n);return;}
  this.f=f;
  if(n>=22&&n<30){tab=n-22;page=col=0;filter=-1;typing=false;query="";if(tab<5){sel=pick(f.player,tab);if(sel<0)sel=start[tab];else col=get(f.player).charAt(2*tab+1)-65;target=tab==0||tab==2?2.84f:.32f;}return;}
  if(n>=30&&n<39){sel=visible[n-30];col=pick(f.player,group(sel))==sel?get(f.player).charAt(2*group(sel)+1)-65:0;target=group(sel)==0||group(sel)==2?2.84f:.32f;return;}
  if(n==39)page=Math.max(0,page-1);
  if(n==40)page++;
  if(n==41){filter=filter==4?-1:filter+1;page=0;}
  if(n==42)typing=!typing;
  if(n==43)target-=.7853982f;
  if(n==44)target+=.7853982f;
  if(n==45){change(f.player,sel,col);f.tell(pick(f.player,group(sel))==sel?"Założono • "+title(sel):"Zdjęto • "+title(sel));}
  if(n==46){String k=fav(sel);Frost.cfg.setProperty(k,""+!Frost.on(k));Frost.save();}
  if(n==47){change(f.player,-1,0);sel=-1;col=0;}
  if(n==48){col=0;}
  if(n==49){int[] a=f.hits[n];col=1+Math.min(35,Math.max(0,(f.mx-a[0])*36/a[2]));}
  if(n>=50&&n<86&&query.length()<32){query+=keys.charAt(n-50);page=0;}
  if(n==86){query=query.isEmpty()?"":query.substring(0,query.length()-1);page=0;}
  if(n==87){query="";page=0;}
  if(n>=88&&n<98){
   String k=slot((n-88)/2);
   if(n%2==0){Frost.cfg.setProperty(k,get(f.player));f.tell("Zapisano zestaw");}
   else if(Frost.get(k).length()==10){Frost.cfg.setProperty(key(f.player),Frost.get(k));sel=-1;f.tell("Wczytano zestaw");}
   Frost.save();
  }
  if(n==98||n==99){String k=n==98?"stillWear":"shine";Frost.cfg.setProperty(k,""+!Frost.on(k));Frost.save();}
  if(n==100||n==101||n==103){String k=n==100?"res":n==101?"rate":"emoteKey";String[] list=n==100?sizes:n==101?rates:new String[]{"V","B","G","J","K","Y"};Frost.cfg.setProperty(k,list[(Arrays.asList(list).indexOf(opt(k,n==100?"512":n==101?"30":"V"))+1)%list.length]);Frost.save();}
  if(n==102)f.reload();
  if(n==104){Frost.cfg.setProperty("hidePeers",""+!Frost.on("hidePeers"));Frost.save();}
 }
 static String opt(String key,String def){String v=Frost.get(key);return v.isEmpty()?def:v;}
 String title(int id){return f.primary()?label(id):name(id);}
 int selected(int g){return sel>=0&&group(sel)==g?sel:pick(f.player,g);}
 void draw(Frost f,int cx,int cy){
  this.f=f;int width=Math.min(1520,f.W-48),left=cx-width/2,top=cy-412,side=width<1220?173:218,body=width<1220?278:360;
  int mid=left+side+16,grid=mid+body+16,gw=left+width-grid;
  f.rect(0,0,f.W,f.H,0x74071120);
  f.sprite(0,left+2,top,52,52,f.alpha);f.text("CZUPAZ",left+side/2+24,top+24,23,side-62,f.alpha);
  f.text("Garderoba",mid+body/2,top+24,26,body,f.alpha);
  for(int j=0;j<8;j++)button(22+j,left,top+81+j*68+(j>=5?20:0),side,56,tabs[j],tab==j);
  button(47,left,top+682,side,54,"Zdejmij wszystko",false);
  button(14,left,top+756,side,58,"Wróć",false);
  f.glass(3,mid,top+81,body,505,f.alpha);
  rot+=f.anim?(target-rot)*(1-(float)Math.exp(-12*f.dt)):target-rot;
  int x=mid+body/2;
  f.text(f.player,x,top+114,18,body-34,220);
  avatar(x,top+254,Math.min(10,body/34f));
  button(43,mid+16,top+517,54,49,"<",false);button(44,mid+body-70,top+517,54,49,">",false);
  f.text("PODGLĄD",x,top+542,14,body-152,195);
  if(sel>=0){
   f.text(title(sel),x,top+617,22,body-16,255);
   boolean active=pick(f.player,group(sel))==sel&&get(f.player).charAt(2*group(sel)+1)==65+col;
   if(group(sel)!=0||f.primary()&&sel!=39){
    int w=body-62;
    button(48,mid+w+6,top+651,56,40,"Auto",col==0);
    button(49,mid,top+651,w,40,"",false);
    for(int j=0;j<36;j++)f.rect(mid+j*w/36,top+658,w/36+1,26,hue(j+1)|0xff000000);
    if(col>0)f.rect(mid+(col-1)*w/36,top+654,w/36,33,0xafffffff);
   }
   button(45,mid,top+708,body,50,active?"Zdejmij":"Załóż",true);
   button(46,mid,top+767,body,47,Frost.on(fav(sel))?"Usuń z ulubionych":"+  Ulubione",false);
  }else f.text("Twój zestaw",x,top+638,20,body,245);
  if(tab==6){
   f.text("Moje zestawy",grid+gw/2,top+26,24,gw,255);
   for(int j=0;j<5;j++){
    int y=top+85+j*132;String set=Frost.get(slot(j));
    f.glass(3,grid,y,gw,120,255);f.text("Zestaw "+(j+1),grid+76,y+33,18,128,255);
    button(88+j*2,grid+gw-253,y+12,116,43,"Zapisz",false);
    if(set.length()==10){button(89+j*2,grid+gw-127,y+12,116,43,"Wczytaj",true);
     String list="";for(int k=0;k<5;k++){int id=start[k]+set.charAt(2*k)-66;if(id>=start[k]&&id<start[k+1])list+=(list.isEmpty()?"":"  /  ")+title(id);}
     f.text(list.isEmpty()?"Bez dodatków":list,grid+gw/2,y+83,16,gw-30,220);
    }
   }return;
  }
  if(tab==7){
   f.text("Wygląd i ruch",grid+gw/2,top+26,23,gw,255);
   button(98,grid,top+81,gw,59,"Ruch   /   "+(motion()?"ON":f.anim?"OFF":"Wyłączony w menu gry"),motion());
   if(f.version==null||!f.version.contains("Forge"))button(99,grid,top+151,gw,59,"Jasne peleryny   /   "+(Frost.on("shine")?"ON":"OFF"),Frost.on("shine"));
   if(f.primary()){
    button(100,grid,top+221,gw,59,"Szerokość tekstury   /   "+opt("res","512")+" px",false);
    button(101,grid,top+291,gw,59,"Animacja   /   "+opt("rate","30")+" FPS",false);
    button(102,grid,top+361,gw,59,"Wczytaj PNG z config/czupaz/cape",false);
    button(103,grid,top+431,gw,59,"Koło emotek   /   "+opt("emoteKey","V"),false);
   }
   if(f.primary()){
    button(104,grid,top+503,gw,59,"Stroje innych   /   "+(Frost.on("hidePeers")?"OFF":"ON"),!Frost.on("hidePeers"));
    int half=gw/2;boolean read=Frost.on("cloudRead");
    button(105,grid,top+574,half-5,50,"Auto Sync   /   "+(f.autoSync()?"ON":"OFF"),f.autoSync());
    button(106,grid+half+5,top+574,half-5,50,"Odbiór   /   "+(read?"ON":"OFF"),read);
    button(107,grid,top+634,half-5,50,"Opublikuj strój",false);
    button(108,grid+half+5,top+634,half-5,50,"Usuń z API",false);
    f.text(f.cloudStatus(),grid+half,top+719,18,gw-6,255);
    f.text("Auto Sync włącza wysyłkę UUID z TAB i publikuje UUID oraz strój na 30 dni.",grid+half,top+762,16,gw-6,210);
   }else f.text("Stroje lokalne",grid+gw/2,top+555,18,gw,210);return;
  }
  button(42,grid,top,gw/2-5,52,typing?"Gotowe  /  "+query:query.isEmpty()?"Szukaj...":query,false);
  button(41,grid+gw/2+5,top,gw/2-5,52,filter<0?"Rzadkość   /   Wszystkie":rarity[filter],filter>=0);
  if(typing){
   int bw=gw/6;for(int j=0;j<36;j++)button(50+j,grid+j%6*bw,top+95+j/6*78,bw-6,68,""+keys.charAt(j),false);
   button(86,grid,top+582,gw/2-4,56,"Cofnij znak",false);button(87,grid+gw/2+4,top+582,gw/2-4,56,"Wyczyść",false);return;
  }
  int[] list=new int[155];count=0;String queryKey=normalize(query);
  for(int id=0;id<(f.primary()?155:150);id++)if((tab==5?Frost.on(fav(id)):group(id)==tab)&&(filter<0||tier(id)==filter)&&(query.isEmpty()||normalize(title(id)).contains(queryKey)))list[count++]=id;
  int pages=Math.max(1,(count+8)/9);page=Math.min(pages-1,page);
  int cw=(gw-24)/3;
  for(int j=0;j<9&&page*9+j<count;j++){
   int id=visible[j]=list[page*9+j],xx=grid+j%3*(cw+12),yy=top+81+j/3*220;
   button(30+j,xx,yy,cw,207,"",sel==id);
   if(pick(f.player,group(id))==id)f.rect(xx+cw-20,yy+13,8,8,0xff4ade80);
   preview(id,xx+cw/2,yy+80,Math.min(1,cw/180f));
   f.text(title(id),xx+cw/2,yy+155,18,cw-16,255);f.text(rarity[tier(id)],xx+cw/2,yy+182,14,cw-20,186);
  }
  if(count==0)f.text("Brak wyników",grid+gw/2,top+338,20,gw,220);
  if(page>0)button(39,grid,top+756,90,58,"<",false);
  if(page+1<pages)button(40,grid+gw-90,top+756,90,58,">",false);
  f.text(count+" wzorów     •     "+(page+1)+" / "+pages,grid+gw/2,top+783,17,gw-192,230);
 }
 static String normalize(String s){return java.text.Normalizer.normalize(s.toUpperCase(Locale.ROOT).replace('Ł','L'),java.text.Normalizer.Form.NFD).replaceAll("[^A-Z0-9]","");}
 void cape(int id,int x,int y,int w,int h){f.draw(4,x-w/2,y,w,h,id%8*256+56,id/8*256+12,144,232,255);}
 void preview(int id,int x,int y,float scale){
  int g=group(id);if(g==0){cape(id,x,y-64,77,122);return;}
  float z=scale*(g==1?7:g==2?4:g==3?8:3.6f);
  project(id,x,y+(g==1?51:g==2?-8:0),z,g==1?.18f:3.14f,rgb(id));
 }
 void project(int id,int x,int y,float scale,float angle,int color){
  projectPass(id,x,y,scale,angle,color,0);
 }
 void projectPass(int id,int x,int y,float scale,float angle,int color,int pass){
  float co=(float)Math.cos(angle),si=(float)Math.sin(angle);
  Box b=(a,h,z,w,q,d,rgb)->{
   if(pass!=0){
    float depth=z*co-a*si;
    if((pass<0)!=(depth>.01f))return;
   }
   int ww=Math.max(1,Math.round((Math.abs(w*co)+Math.abs(d*si))*scale)),hh=Math.max(1,Math.round(q*scale));
   int xx=x+Math.round(scale*(a*co+z*si))-ww/2,yy=y+Math.round((h+(group(id)==1&&type(id)==3?.12f*z:0))*scale)-hh/2;
   f.rect(xx,yy,ww,hh,rgb|0xff000000);
   if(ww>3&&hh>4)f.rect(xx,yy,Math.max(1,ww/5),hh,0x31000000);
  };
  if(group(id)==2&&type(id)<4)shape(id,-1,time(),color,b);
  shape(id,1,time(),color,b);
 }
 String outfit(){
  char[] a=get(f.player).toCharArray();
  if(sel>=0){int g=group(sel);a[2*g]=(char)(66+sel-start[g]);a[2*g+1]=(char)(65+col);}
  return "@"+new String(a);
 }
 void avatar(int x,int y,float z){
  if(f.nativeSkin(x,y,z,rot))return;
  boolean back=Math.cos(rot)<0;
  if(!back)rear(x,y,z);
  accessories(x,y,z,-1);
  {
  int[] order=Math.sin(rot)>0?new int[]{-1,1}:new int[]{1,-1};
  for(int a:order)skinBox(x,y,z,a*2,12,4,12,4,a==1?0:16,a==1?16:48);
  for(int a:order)skinBox(x,y,z,a*6,0,4,12,4,a==1?40:32,a==1?16:48);
  skinBox(x,y,z,0,0,8,12,4,16,16);skinBox(x,y,z,0,-8,8,8,8,0,0);
  }
  if(back)rear(x,y,z);
  accessories(x,y,z,1);
 }
 void accessories(int x,int y,float z,int pass){
  for(int g:new int[]{1,3,4}){
   int id=selected(g);if(id<0)continue;
   if(g==3&&pass<0)continue;
   projectPass(id,x+(g==3?(int)(z*12):0),y+(g==4?(int)(z*9):0),z,rot,id==sel&&col>0?hue(col):color(f.player,id),g==3?0:pass);
  }
 }
 void rear(int x,int y,float z){
  int id=selected(0);if(id>=0){
   int px=x+(int)(z*5*Math.sin(rot)),w=Math.max(2,(int)(z*10*Math.abs(Math.cos(rot)))),h=(int)(z*16);
   if(!f.fabricPreview(id,id==sel&&col>0?hue(col):color(f.player,id),px,y,w,h))cape(id,px,y,w,h);
  }
  id=selected(2);if(id>=0)project(id,x+(int)(5*z*Math.sin(rot)),y+(int)(3*z),z,rot,id==sel&&col>0?hue(col):color(f.player,id));
 }
 void skinBox(int x,int y,float z,int offset,int dy,int w,int h,int d,int u,int v){
  double co=Math.cos(rot),si=Math.sin(rot);
  int a=(int)Math.round(z*w*Math.abs(co)),b=(int)Math.round(z*d*Math.abs(si)),left=x+(int)(z*offset*co)-(a+b)/2,top=y+Math.round(dy*z);
  boolean first=co*si>0;
  if(a>0)f.face(left+(first?b:0),top,a,Math.round(h*z),u+(co>0?d:2*d+w),v+d,w,h);
  if(b>0)f.face(left+(first?0:a),top,b,Math.round(h*z),u+(si>0?d+w:0),v+d,d,h);
 }
}
