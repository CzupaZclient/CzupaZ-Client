using System;
using System.IO;
using System.Linq;
using System.Net;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO.Compression;
using System.Collections.Generic;
using System.Windows.Forms;
using System.Threading.Tasks;
using System.Text.RegularExpressions;

partial class Window {
 int packTab, targetItem, ink=0x9d79ff, prevCell=-1, packOffset;
 bool painting,erase,removing,morePacks;
 int[] pixels=Enumerable.Repeat(-1,256).ToArray();
 Stack<int[]> undoPixels=new Stack<int[]>();
 Hit[] packs=new Hit[0];
 string packQuery="";
 string[] targets="diamond_sword netherite_sword iron_sword stone_sword golden_sword wooden_sword diamond_pickaxe netherite_pickaxe diamond_axe netherite_axe mace ender_pearl totem_of_undying golden_apple apple diamond emerald firework_rocket golden_carrot elytra bow arrow iron_ingot gold_ingot book experience_bottle end_crystal cooked_beef".Split(' ');
 string PackDir{get{return Directory.CreateDirectory(Path.Combine(Game.Home(0),"resourcepacks")).FullName;}}
 bool picking;
 int category;
 string priorSearch="";
 readonly string[] groups={"Wszystkie","Broń","Narzędzia","Jedzenie","Surowce","Ekwipunek","Magia"};
 readonly int[] types={1,1,1,1,1,1,2,2,2,2,1,6,6,3,3,4,4,5,3,5,1,1,4,4,5,6,6,3};
 readonly string[] polish=("Diamentowy miecz|Netherytowy miecz|Żelazny miecz|Kamienny miecz|Złoty miecz|Drewniany miecz|Diamentowy kilof|Netherytowy kilof|Diamentowa siekiera|Netherytowa siekiera|Buzdygan|Perła Endu|Totem nieśmiertelności|Złote jabłko|Jabłko|Diament|Szmaragd|Rakieta fajerwerkowa|Złota marchewka|Elytry|Łuk|Strzała|Sztabka żelaza|Sztabka złota|Książka|Zaklęta butelka|Kryształ Endu|Befsztyk").Split(new char[]{'|'});
 static string Simplify(string q){
 return Regex.Replace(q.ToLowerInvariant().Replace('ł','l').Normalize(System.Text.NormalizationForm.FormD),@"[\p{Mn}_ ]","");}
 int[] Matching(){
 var q=Simplify(search.Text);
 return Enumerable.Range(0,targets.Length).Where(i=>(category==0||types[i]==category)&&(Simplify(polish[i]).Contains(q)||Simplify(targets[i]).Contains(q))).ToArray();
 }
 void OpenPicker(){
 priorSearch=search.Text;category=0;picking=true;search.Text="";search.Visible=true;search.Focus();Invalidate();
 }
 void ClosePicker(){
 picking=false;search.Visible=false;search.Text=priorSearch;Invalidate();
 }
 void ChooseItem(int i){targetItem=i;ClosePicker();status="Wybrano "+polish[i]+"   /   "+targets[i];}
 void ItemBrowser(){
 var results=Matching();
 T("Wybierz przedmiot",234,80,370,44,21,white,true);
 T(results.Length+" / "+targets.Length,545,82,94,40,14,green,true,true);
 Box(646,84,280,42,panel,10,stroke);
 Btn("Wyczyść",936,84,114,42,()=>{search.Clear();category=0;search.Focus();});
 for(int j=0;j<groups.Length;j++){int k=j;Btn(groups[j],234+j*118,142,108,38,()=>{category=k;search.Focus();},category==j);}
 for(int j=0;j<results.Length;j++){
 int n=results[j],x=234+j%4*206,y=194+j/4*55;
 bool on=n==targetItem,over=Hit(x,y,198,49,()=>ChooseItem(n));
 Box(x,y,198,49,on?deep:over?0x30313e:panel,10,on||over?green:stroke);
 T(polish[n],x+10,y+3,180,23,13,on?green:white,true);
 T(targets[n],x+10,y+24,180,20,11,gray);
 }
 if(results.Length==0){T("Brak pasujących przedmiotów",234,304,816,42,20,white,true,true);T("Zmień kategorię lub wyczyść wyszukiwanie.",234,348,816,32,14,gray,false,true);}
 }
 void PackTabs(){
 if(picking){T("WYBÓR TEKSTURY",430,20,300,43,13,green,true);Btn("Wróć do edytora",853,22,197,40,ClosePicker);return;}
 T("FABRIC   /   1.21.11",430,20,190,43,13,gray,true);
 Btn("Edytor pikseli",650,22,191,40,()=>{packTab=0;Navigate(6);},packTab==0);
 Btn("Modrinth",853,22,197,40,()=>{packTab=1;Navigate(6);},packTab==1);
 }
 bool OnCanvas(){return new Rectangle(244,145,384,384).Contains(mouse);}
 bool BeginPixel(MouseButtons b){
 if(!OnCanvas())return false;
 if(b==MouseButtons.Middle){int v=pixels[(mouse.Y-145)/24*16+(mouse.X-244)/24];if(v>=0){ink=v;erase=false;Invalidate();}return true;}
 if(b!=MouseButtons.Left&&b!=MouseButtons.Right)return false;
 undoPixels.Push((int[])pixels.Clone());prevCell=-1;removing=erase||b==MouseButtons.Right;painting=Capture=true;PaintCell();return true;
 }
 void PaintCell(){
 if(!OnCanvas()){prevCell=-1;return;}
 int x=(mouse.X-244)/24,y=(mouse.Y-145)/24,u=prevCell<0?x:prevCell%16,v=prevCell<0?y:prevCell/16;
 int count=Math.Max(1,Math.Max(Math.Abs(x-u),Math.Abs(y-v)));
 for(int i=1;i<=count;i++)pixels[(v+(y-v)*i/count)*16+u+(x-u)*i/count]=removing?-1:ink;
 prevCell=y*16+x;Invalidate();
 }
 void DrawPixels(int x,int y,int size){
 for(int i=0;i<256;i++){
 int a=i%16,b=i/16,c=pixels[i];
 using(var brush=new SolidBrush(C(c>=0?c:(a+b)%2==0?0x292c35:0x343744)))g.FillRectangle(brush,x+a*size,y+b*size,size+0.3f,size+0.3f);
 }}
 void TexturePage(){
 if(picking){ItemBrowser();return;}
 if(packTab==1){PackList();return;}
 Box(232,84,408,462,panel,16,stroke);
 T("Płótno",249,92,200,40,18,white,true);T("16 × 16  PX",518,92,112,40,13,green,true,true);
 DrawPixels(244,145,24);
 T("LPM  Rysuj      PPM  Wymaż      Środek  Pobierz kolor",234,548,410,34,13,gray);
 Box(660,84,390,150,panel,16,stroke);DrawPixels(677,101,7);
 T("ZASTĄP TEKSTURĘ",808,100,220,25,11,green,true);
 T(polish[targetItem],808,124,232,25,15,white,true);
 T(targets[targetItem],808,147,225,19,12,gray);
 Btn("Wybierz przedmiot",808,171,222,39,OpenPicker,true);
 Box(660,248,390,218,panel,16,stroke);
 T("Paleta",680,257,100,36,17,white,true);
 Btn("#"+ink.ToString("X6")+"    +",888,257,142,36,()=>{using(var dlg=new ColorDialog{FullOpen=true,Color=C(ink)})if(dlg.ShowDialog(this)==DialogResult.OK){ink=dlg.Color.ToArgb()&0xffffff;erase=false;}});
 int[] palette={0xffffff,0xb4bdce,0x697285,0x101114,0x663fc5,0x9d79ff,0xd1bbff,0xf681cd,0xff5569,0xff9245,0xffdb69,0xb3ee63,0x37d193,0x59e5ed,0x419bff,0x294ebc};
 for(int i=0;i<palette.Length;i++){int c=palette[i],x=681+i%8*44,y=306+i/8*44;
 bool over=Hit(x,y,36,36,()=>{ink=c;erase=false;});
 if(over||ink==c&&!erase)Box(x-3,y-3,42,42,white,11);Box(x,y,36,36,c,8);}
 Btn("Gumka",681,402,110,41,()=>erase=!erase,erase);
 Btn("Cofnij",800,402,110,41,()=>{if(undoPixels.Count>0)pixels=undoPixels.Pop();});
 Btn("Wyczyść",920,402,110,41,()=>{undoPixels.Push(pixels);pixels=Enumerable.Repeat(-1,256).ToArray();});
 Btn("Zapisz paczkę ZIP",660,485,390,53,ExportTexture,true);
 Btn("Otwórz folder paczek",660,546,390,36,()=>System.Diagnostics.Process.Start("explorer.exe","\""+PackDir+"\""));
 }
 void ExportTexture(){
 if(pixels.All(i=>i<0)){status="Najpierw coś narysuj.";return;}
 string name=targets[targetItem],path=Path.Combine(PackDir,"CzupaZ-"+name+"-"+DateTime.Now.ToString("yyyyMMdd-HHmmssfff")+".zip");
 using(var bmp=new Bitmap(16,16,PixelFormat.Format32bppArgb)){
 for(int i=0;i<256;i++)if(pixels[i]>=0)bmp.SetPixel(i%16,i/16,C(pixels[i]));
 using(var output=new FileStream(path+".part",FileMode.CreateNew))
 using(var z=new ZipArchive(output,ZipArchiveMode.Create)){
 using(var w=new StreamWriter(z.CreateEntry("pack.mcmeta").Open()))w.Write("{\"pack\":{\"description\":\"CzupaZ Studio / "+name+"\",\"pack_format\":75,\"min_format\":[75,0],\"max_format\":[75,0]}}");
 using(var buf=new MemoryStream()){bmp.Save(buf,ImageFormat.Png);foreach(var key in new[]{"pack.png","assets/minecraft/textures/item/"+name+".png"})using(var f=z.CreateEntry(key).Open())buf.WriteTo(f);}
 }}
 File.Move(path+".part",path);status="Zapisano "+name+". W grze wybierz Paczki → Moje paczki.";
 }
 void PackList(){
 T("Paczki zasobów",235,83,400,40,19,white,true);Box(646,84,280,42,panel,10,stroke);Btn("Szukaj",936,84,114,42,()=>SearchPacks(0));
 if(packs.Length==0){Box(234,151,816,358,panel,16,stroke);T("Wyszukaj tekstury dla wersji 1.21.11",240,273,800,37,19,white,true,true);T("Wpisz nazwę albo zostaw puste pole i kliknij Szukaj.",240,313,800,36,15,gray,false,true);}
 for(int i=0;i<packs.Length;i++){var r=packs[i];int y=144+i*78;Box(234,y,816,70,panel,12,stroke);T(r.title,254,y+5,596,33,17,white,true);T("Modrinth    /    "+r.author,254,y+35,596,26,13,gray);Btn("Pobierz ZIP",888,y+14,146,42,()=>GetPack(r),true);}
 if(packOffset>0)Btn("Wstecz",234,539,126,40,()=>SearchPacks(packOffset-5));
 if(morePacks)Btn("Dalej",924,539,126,40,()=>SearchPacks(packOffset+5));
 }
 async void SearchPacks(int start){
 if(busy)return;string q=start==0?search.Text.Trim():packQuery;status="Wyszukiwanie paczek…";Lock(true);
 try{var hits=await Task.Run(()=>Mods.Fetch<Results>("search?limit=6&offset="+start+"&query="+Uri.EscapeDataString(q)+"&facets="+Uri.EscapeDataString("[[\"project_type:resourcepack\"],[\"versions:1.21.11\"]]")).hits);
 packs=hits.Take(5).ToArray();morePacks=hits.Length>5;packOffset=start;packQuery=q;status=packs.Length==0?"Brak wyników.":"Strona "+(start/5+1)+"   /   Paczki dla Minecraft 1.21.11";}
 catch(Exception e){Error(e);}finally{Lock(false);}
 }
 async void GetPack(Hit r){
 if(busy)return;status="Pobieranie i sprawdzanie paczki…";Lock(true);
 try{status=await Task.Run(()=>DownloadPack(r,PackDir));}catch(Exception e){Error(e);}finally{Lock(false);}
 }
 static string DownloadPack(Hit r,string dir){
 if(!Regex.IsMatch(r.project_id,"^[a-zA-Z0-9]+$"))throw new IOException();
 var versions=Mods.Fetch<Release[]>("project/"+r.project_id+"/version?game_versions="+Uri.EscapeDataString("[\"1.21.11\"]")+"&include_changelog=false");
 var f=versions.SelectMany(v=>v.files).FirstOrDefault(j=>j.primary&&j.filename.EndsWith(".zip"));
 if(f==null)return "Brak zgodnej paczki ZIP.";
 var u=new Uri(f.url);if(u.Scheme!="https"||u.Host!="cdn.modrinth.com"||!u.IsDefaultPort||!Regex.IsMatch(f.hashes.sha512,"^[0-9a-f]{128}$"))throw new IOException();
 string title=Regex.Replace(r.title,"[^A-Za-z0-9_-]","_");
 string path=Path.Combine(dir,"CZ-"+title.Substring(0,Math.Min(48,title.Length))+"-"+f.hashes.sha512.Substring(0,12)+".zip"),tmp=path+Guid.NewGuid()+".part";
 if(File.Exists(path))return "Plik już istnieje. Otwórz Moje paczki w grze.";
 var req=(HttpWebRequest)WebRequest.Create(u);req.UserAgent="CzupaZClient/2.3.1 (Windows)";req.AllowAutoRedirect=false;req.Timeout=req.ReadWriteTimeout=20000;
 try{
 using(var res=req.GetResponse())using(var stream=res.GetResponseStream())using(var file=new FileStream(tmp,FileMode.CreateNew)){
 byte[] buf=new byte[65536];int n;while((n=stream.Read(buf,0,buf.Length))>0){if(file.Length+n>134217728)return "Paczka przekracza 128 MB.";file.Write(buf,0,n);}}
 if(Pack.Hash(tmp,128)!=f.hashes.sha512)return "Niepoprawna suma kontrolna.";
 using(var fs=File.OpenRead(tmp))using(var z=new ZipArchive(fs,ZipArchiveMode.Read))if(z.GetEntry("pack.mcmeta")==null)return "Brak pack.mcmeta.";
 File.Move(tmp,path);return "Pobrano. W grze wybierz Paczki → Moje paczki.";
 }finally{if(File.Exists(tmp))File.Delete(tmp);}
 }
}
