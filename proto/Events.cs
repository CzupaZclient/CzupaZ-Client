using System;
using System.IO;
using System.Text;
using System.Drawing;
using System.Linq;
using System.Windows.Forms;
using System.Text.RegularExpressions;

partial class Window {
 GameEvents eventsView;
 int sessionIndex=-1;
 void OpenEvents(bool start){
  try{
   if(start)sessionIndex=index;
   int i=active&&sessionIndex>=0?sessionIndex:index;
   string root=Path.GetDirectoryName(Mods.Folder(i));
   if(eventsView==null||eventsView.IsDisposed||start||eventsView.Root!=root){
    if(eventsView!=null)eventsView.Dispose();
    eventsView=new GameEvents(root,Pack.versions[i],start);
    eventsView.Icon=Icon;eventsView.RepairAction=()=>{if(root==Game.Home(index))Repair();else MessageBox.Show("Wybierz profil z tej sesji.");};
   }
   if(!eventsView.Visible)eventsView.Show();eventsView.RefreshView();
   eventsView.WindowState=FormWindowState.Normal;eventsView.Activate();
  }catch(Exception e){Boot.Note("Konsola "+e.Message);status="Nie udało się otworzyć konsoli.";Invalidate();}
 }
 protected override void OnFormClosed(FormClosedEventArgs e){
  if(eventsView!=null)eventsView.Dispose();
  base.OnFormClosed(e);
 }
}
class GameEvents:Form {
 public readonly string Root;
 readonly string log;
 readonly Timer clock=new Timer();
 readonly TextBox output=new TextBox(),detail=new TextBox();
 readonly Label state=new Label();
 long pos;
 DateTime stamp,initial,reportTime;
 string report="",last="",ending="";
 bool waiting,paused,onlyErrors;
 Decoder decoder=Encoding.UTF8.GetDecoder();
 readonly byte[] bytes=new byte[65536];
 readonly char[] chars=new char[65540];
 public Action RepairAction;
 public GameEvents(string root,string v,bool fresh){
  Root=root;log=Path.Combine(root,"logs","latest.log");
  waiting=fresh;initial=File.GetLastWriteTimeUtc(log);
  reportTime=fresh?DateTime.UtcNow:DateTime.MinValue;
  Text="CzupaZ   /   Konsola zdarzeń   •   "+v;StartPosition=FormStartPosition.CenterScreen;
  BackColor=Color.FromArgb(17,18,24);ForeColor=Color.White;
  Font=new Font("Segoe UI",10);ClientSize=new Size(850,510);MinimumSize=new Size(830,420);
  var bar=new FlowLayoutPanel{Dock=DockStyle.Top,Height=58,Padding=new Padding(9,8,0,0),BackColor=Color.FromArgb(27,29,39)};
  var analyze=ButtonFor("Crash Analyzer",156);analyze.BackColor=Color.FromArgb(105,69,199);
  analyze.Click+=(s,e)=>Analyze();
  var filter=ButtonFor("Tylko błędy",126);
  filter.Click+=(s,e)=>{onlyErrors=!onlyErrors;filter.Text=onlyErrors?"Wszystkie":"Tylko błędy";PaintLog();};
  var pause=ButtonFor("Pauza",96);
  pause.Click+=(s,e)=>{paused=!paused;pause.Text=paused?"Wznów":"Pauza";if(!paused)PaintLog();};
  var folder=ButtonFor("Folder gry",112);
  folder.Click+=(s,e)=>{try{if(Directory.Exists(Root))System.Diagnostics.Process.Start("explorer.exe","\""+Root+"\"");else detail.Text="Najpierw przygotuj profil."; }catch(Exception ex){detail.Text=ex.Message;}};
  var copy=ButtonFor("Kopiuj diagnozę",160);
  copy.Click+=(s,e)=>{try{if(detail.Text.Length>0)Clipboard.SetText(detail.Text);}catch{state.Text="Schowek jest zajęty.";}};
  var fix=ButtonFor("Napraw",92);fix.Click+=(s,e)=>{if(RepairAction!=null)RepairAction();};bar.Controls.AddRange(new Control[]{analyze,fix,filter,pause,folder,copy});
  state.Dock=DockStyle.Bottom;state.Height=34;state.TextAlign=ContentAlignment.MiddleLeft;state.ForeColor=Color.FromArgb(104,231,173);
  foreach(var t in new[]{output,detail}){
   t.Multiline=true;t.ReadOnly=true;t.BorderStyle=BorderStyle.None;t.ScrollBars=ScrollBars.Vertical;
   t.BackColor=BackColor;t.ForeColor=Color.Gainsboro;t.MaxLength=0;
  }
  output.Dock=DockStyle.Fill;output.Font=new Font("Consolas",10);
  detail.Dock=DockStyle.Bottom;detail.Height=102;detail.BackColor=Color.FromArgb(32,34,46);detail.ForeColor=Color.FromArgb(221,210,255);
  detail.Text="Crash Analyzer   /   Nowy raport awarii zostanie sprawdzony automatycznie. Możesz też przeanalizować log ręcznie.";
  var panel=new Panel{Dock=DockStyle.Fill,Padding=new Padding(14,12,14,0)};
  panel.Controls.Add(output);panel.Controls.Add(detail);panel.Controls.Add(state);Controls.Add(panel);Controls.Add(bar);
  clock.Interval=750;clock.Tick+=(s,e)=>Poll();Shown+=(s,e)=>{Poll();clock.Start();};
  FormClosing+=(s,e)=>{if(e.CloseReason==CloseReason.UserClosing){e.Cancel=true;Hide();}};
 }
 protected override void Dispose(bool disposing){if(disposing&&clock!=null)clock.Dispose();base.Dispose(disposing);}
 Button ButtonFor(string caption,int width){
  var b=new Button{Text=caption,Width=width,Height=36,FlatStyle=FlatStyle.Flat,BackColor=Color.FromArgb(46,49,65),ForeColor=Color.White,Cursor=Cursors.Hand};
  b.FlatAppearance.BorderSize=0;return b;
 }
 public void Ended(int code){ending="   /   Prism zakończony ("+code+")";Poll();if(code!=0||Regex.IsMatch(last,@"FATAL|Exception in thread|OutOfMemoryError|Incompatible mods"))Analyze();}
 static string Clean(string text){
  return Regex.Replace(text,@"(?i)(?:--)?(?:access[_-]?token|refresh[_-]?token|authorization|password|sessionid)\b[^\r\n]*","[ukryte dane]");
 }
 public void RefreshView(){PaintLog();}
 void PaintLog(){
  if(paused)return;
  string view=onlyErrors?String.Join("\n",last.Split('\n').Where(x=>Regex.IsMatch(x,@"ERROR|FATAL|Exception|Caused by|\w+Error\b",RegexOptions.IgnoreCase))):last;
  output.Text=view.Replace("\r\n","\n").Replace("\n",Environment.NewLine);
  output.SelectionStart=output.TextLength;output.ScrollToCaret();
 }
 int tick;
 void Poll(){
  try{
   var f=new FileInfo(log);
   bool ready=f.Exists&&(!waiting||f.LastWriteTimeUtc!=initial);
   state.Text=(ready?"latest.log   /   "+f.LastWriteTime.ToString("HH:mm:ss"):"Oczekiwanie na nowy latest.log")+ending+(paused?"   /   Widok wstrzymany":"");
   if(ready){
    waiting=false;
    using(var fs=Read(log)){
     if(fs.Length<pos||(fs.Length==pos&&stamp!=f.LastWriteTimeUtc)||fs.Length-pos>131072){
      pos=Math.Max(0,fs.Length-65536);last="";decoder.Reset();if(!paused)output.Clear();
     }
     stamp=f.LastWriteTimeUtc;
     if(pos<fs.Length){
      fs.Position=pos;int n=fs.Read(bytes,0,bytes.Length);pos+=n;
      string added=Clean(new string(chars,0,decoder.GetChars(bytes,0,n,chars,0,false)));
      last+=added;
      if(last.Length>120000)last=last.Substring(last.Length-100000);
      if(!paused&&Visible){
       if(onlyErrors||output.TextLength>120000)PaintLog();
       else {output.AppendText(added);output.SelectionStart=output.TextLength;output.ScrollToCaret();}
      }
     }
    }
   }
   if(tick++%3==0){
    var dir=new DirectoryInfo(Path.Combine(Root,"crash-reports"));
    var newest=dir.Exists?dir.EnumerateFiles("crash-*.txt").OrderByDescending(x=>x.LastWriteTimeUtc).FirstOrDefault():null;
    if(newest!=null&&newest.LastWriteTimeUtc>reportTime&&newest.Length>0){
     using(var stream=Read(newest.FullName))using(var reader=new StreamReader(stream)){
      var buf=new char[100000];report=Clean(new string(buf,0,reader.ReadBlock(buf,0,buf.Length)));
     }
     reportTime=newest.LastWriteTimeUtc;
     if(reportTime>=stamp.AddSeconds(-5)||last.Length==0)Analyze();
    }
   }
  }catch(Exception ex){state.Text="Ponawiam odczyt • "+ex.Message;}
 }
 static FileStream Read(string file){return new FileStream(file,FileMode.Open,FileAccess.Read,FileShare.ReadWrite|FileShare.Delete);}
 void Analyze(){
  bool useReport=report.Length>0&&(reportTime>=stamp.AddSeconds(-5)||last.Length==0);
  detail.Text=(useReport?"Raport awarii   /   ":"latest.log   /   ")+Diagnose(useReport?report:last);
 }
 public static string Diagnose(string data){
  if(String.IsNullOrWhiteSpace(data))return "Brak danych. Poczekaj na zapis logu gry.";
  string[,] rules={
   {"OutOfMemoryError|Java heap space|GC overhead limit","Brak pamięci Java. Sprawdź limit RAM i zmniejsz zasięg renderowania lub rozmiar paczek."},
   {"UnsupportedClassVersionError|class file version .*only recognizes","Niezgodna Java. Sprawdź wersję Javy wymaganą przez grę i mody."},
   {"Incompatible mods|ModResolutionException|requires .*which is missing|incompatible mod set","Konflikt lub brak zależności. Sprawdź wymagane wersje modów i loadera."},
   {"MixinApplyError|InvalidMixinException|MixinTransformerError|Mixin apply failed","Błąd mixina. Sprawdź zgodność wskazanego moda z wersją gry i pozostałymi modami."},
   {"NoClassDefFoundError|ClassNotFoundException|NoSuchMethodError","Brak klasy lub metody. Sprawdź biblioteki i wersje zależności."},
   {"GLFW error 65542|Failed to create window|does not support OpenGL","Problem z grafiką. Sprawdź sterownik GPU i obsługę OpenGL."},
   {"AccessDeniedException|Permission denied","Brak dostępu do pliku. Sprawdź uprawnienia folderu gry i blokady plików."},
   {"No space left on device|not enough space on the disk","Za mało wolnego miejsca na dysku profilu gry."},
   {"ZipException|zip END header not found","Możliwe uszkodzenie archiwum. Sprawdź wskazany JAR lub ZIP."},
   {"Invalid session|Failed to verify username","Błąd sesji. Zaloguj się ponownie w programie Prism."},
   {"Caused by:|FATAL|Exception in thread","Nierozpoznany wyjątek. Sprawdź kontekst błędu w logu."}};
  for(int i=0;i<rules.GetLength(0);i++){
   var m=Regex.Match(data,rules[i,0],RegexOptions.IgnoreCase|RegexOptions.RightToLeft);
   if(!m.Success)continue;
   int from=data.LastIndexOf('\n',m.Index)+1,end=data.IndexOf('\n',m.Index);
   return rules[i,1]+Environment.NewLine+data.Substring(from,Math.Min(360,(end<0?data.Length:end)-from)).Trim();
  }
  return "Brak rozpoznanej przyczyny. Sprawdź ostatnie wpisy ERROR oraz log uruchamiania Prism.";
 }
}
