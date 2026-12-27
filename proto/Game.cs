using System;
using System.IO;
using System.IO.Compression;
using System.Linq;
using System.Collections.Generic;
using System.Threading;
using System.Threading.Tasks;
using System.Diagnostics;
using System.Web.Script.Serialization;
using System.Text.RegularExpressions;
using Map=System.Collections.Generic.Dictionary<string,object>;
class Game {
 public static string Home(int i){return Path.Combine(Pack.Dir(i),"minecraft");}
 static string PathOf(string path){return Path.Combine(Official.root,path.Replace('/',Path.DirectorySeparatorChar));}
 public static string Stamp(int i){return Path.Combine(Pack.Dir(i),"prefetch-060");}
 static string Jre(int i){return i==0?"java-runtime-delta":"jre-legacy";}
 static IEnumerable<string[]> Rows(string file){
 using(var r=new StreamReader(Pack.Resource(file))){
 string row;while((row=r.ReadLine())!=null)yield return row.Split(new char[]{'|'});
 }}
 static void Pull(string[][] jobs,string stage,Action<string> progress,CancellationToken cancel){
 int done=0;progress(stage+"  •  0 / "+jobs.Length);
 try{
 Parallel.ForEach(jobs,new ParallelOptions{MaxDegreeOfParallelism=10,CancellationToken=cancel},m=>{
 string path=PathOf(m[2]);Directory.CreateDirectory(Path.GetDirectoryName(path));
 for(int attempt=0;;attempt++){
 cancel.ThrowIfCancellationRequested();
 try{Pack.Get(m[3],path,m[4]);break;}catch(System.Net.WebException){if(attempt==2)throw new IOException("Nie pobrano "+m[2]+". Ponów instalację.");Thread.Sleep(600*(attempt+1));}
 }
 int n=Interlocked.Increment(ref done);if(n==jobs.Length||n%20==0)progress(stage+"  •  "+n+" / "+jobs.Length);
 });
 }catch(AggregateException e){throw e.Flatten().InnerExceptions[0];}
 }
 public static string[][] Objects(string source){
 var a=(Map)new JavaScriptSerializer{MaxJsonLength=8000000}.Deserialize<Map>(File.ReadAllText(source))["objects"];
 return a.Where(pair=>!Regex.IsMatch(pair.Key,@"(^|/)(music|records|music_disc|music_discs|jukebox)(/|\.)",RegexOptions.IgnoreCase)).Select(p=>(string)((Map)p.Value)["hash"]).Distinct().Select(hash=>{
 if(!Regex.IsMatch(hash,"^[0-9a-f]{40}$"))throw new IOException("Nieprawidłowy indeks gry.");
 string path=hash.Substring(0,2)+"/"+hash;
 return new[]{"","object","assets/objects/"+path,"https://resources.download.minecraft.net/"+path,hash};
 }).ToArray();
 }
 public static void Hud(int i){
 string rev=i==0?"1.0.0-rc1":"2.7.2";var dest=Path.Combine(Mods.Folder(i),"CzupaZ-HUD-"+rev+".jar");
 bool off=false;foreach(string ver in new[]{"0.5.0","0.7.0","0.8.0","0.9.0","1.0.0","1.1.0","1.2.0","1.3.0","1.4.0","2.0.1","2.1.0","2.2.0","2.2.2","2.2.3","2.3.0","2.3.1","2.4.0","2.5.0","2.6.0","2.7.0","2.7.1","2.7.2"}){if(ver==rev||(i!=0&&(ver=="2.0.1"||ver=="2.1.0"||ver=="2.2.0"||ver=="2.2.2"||ver=="2.2.3"||ver=="2.3.0")))continue;var old=dest.Replace("HUD-"+rev,"HUD-"+ver);
 if(File.Exists(old+".disabled")){off=true;old+=".disabled";}
 if(File.Exists(old)){
 string hash;using(var sha=System.Security.Cryptography.SHA256.Create())using(var stream=File.OpenRead(old))hash=BitConverter.ToString(sha.ComputeHash(stream)).Replace("-","").ToLowerInvariant();
 if(hash!="d62a1086a50099dde694f1efd0958251c40f28e39bf445aaa40af53e486d593f"&&hash!="7d8e8b3193c6d9ac6d4b2d5fd9f92df6462b5d4f5e3e4b4007038593a32ef4e5"&&hash!="6d31fc83387f4e9b634c91e0bbd0227db9f7d67d5ea35aa4085361d7431fe316"&&hash!="bbbe8dfcdad9f7d2ffe4f1c87a8dceff6c1a7df7e9895277bc3ea1ca7ffb7e71"&&hash!="cc164bb427d274ac57ad4a9c337aecc0c66b699668235c53983369277586ad8c"&&hash!="561ebfc58c26b1299674e2b7bc0d2a4d98e9152c5dc7ec7b8efdd5adfb4b7e55"&&hash!="c3ea0bb8b5b17db1ea40a5fd7b7358069c82056211ff220e1ac5ddc23b767acb"&&hash!="bc1a6b1a06119fc5acd3af21bfc68ef62a685cac4fd3c278e8e1ee13e269f435"&&hash!="4a05a252dd3e4186dac718c53a2f6247e61a56b9dbb3445fecce981349ec6532"&&hash!="27f80d37a629dcc229c4b23b2126af9eeba39a765a086a8e3f61d2995da4312d"&&hash!="8bfe677193c7d17993aa8caa250cbfb5e1f47c69e57e6493a10bdfeeadd81438"&&hash!="3d682c6a8daae52882ae88cf7499a7f92fa4951f82f5a36576b01aed8c61e406"&&hash!="f85ac743df4943cdab72d4e830288f50bb09198e137855520be34667772cd5bf"&&hash!="8424d9e47107c5c4be5aedad29bc06a7afcc27c52a744a7cc4b946b8e47080f8"&&hash!="5119e96f4b04f9c851d209b47c1b060cfb462d376a2ca8366bf1629cb9291e3e"&&hash!="2e4eaad8fb5ff792c005e32847caf4ecbbf8bae2fc99bf4b86a6dec3cf497929"&&hash!="0f8ff801f4b60f9281d388a2d0dd049a32fc1dbda3e41bfc08c20c3624276c24"&&hash!="0f10392f90715b7289ccfd714403faa49508373842cfdc743ceef670c78f0333"&&hash!="ee128778ab0cae49f995be985ce433a1bcc4a430d930929cde02113fd7a9c082"&&hash!="02553a2d76983bcfb211f545ff28a3934a007ac8568a31524e32c9c1f602ec37"&&hash!="e9156d29022311764ac87fb026126dea80715dad78821f85e087541008a47728"&&hash!="2cbee3a8ad7459166b2c74edb641f4d15b3aeb9db2f4563887d08f7a6ac47007"&&hash!="2e0a5b8fef2ef84ede17ca7c0314acbd7a7ef939b13ad51c622e9b8ada799a44"&&hash!="50bfeb7a2cf0411ffe5d02d672f384c342f21dc2a8bb5446c8a00cd1cc1620b5"&&hash!="3db3d299e72784d9f97d7aa73d4436524e5a16ba1ccf8d089f43436a5115c0d9"&&hash!="d17b4a7721be2d876c5bdf84492b95299ca827af72c574f0080ca3f21d8cd764"&&hash!="e4c92664c5583b662ea1e432a05b8a17712f55f352bf0b62dea8a0351f4d4f2a"&&hash!="2c807ae44b158ec722441105fc1cb7cde79bbe863a5605ca0bd3ce2549dfe68a"&&hash!="d8932638daac935d07f7d4049c454abe7c0fe24aae063b2fbf9889223bbaf0b3"&&hash!="efa1b275cf2153bb7d27e2f541227b88bfa3f434c63dfbce64fcf88c518dc8f9"&&hash!="02117280701601bd7bea47c38a4095d077f45f9298866e5c10bbec5194e1e532"&&hash!="95bab457a55d4fea8fd3be08711c81aa8d848771298da73568375ea63b0952a2"&&hash!="e96fd3955695d778c95cf5141a3d3d37a13f1b1378899a3f8646f5d4010f2660"&&hash!="94385fde35424da702558f8dabab2c8b834334d599d9b14b47c361a347c829f2"&&hash!="cc16a0940a5312de819f5f25c33c3a5f7b4052766e239316c87e0b2798e6b9aa"&&hash!="35aab0fe4f61067970e04abfc502c73ed71698ccaecc5876d6714d72aed009bb"&&hash!="050d014227ae31576253b98978ad9219563b27ba577cb84334393fa6e030a7ce"&&hash!="0a31f218f5539a93ab60f98ea7e83e68a6b4eb3ec9f9b478acd001fd5ebdd907"&&hash!="809ede4af38559d4665bce42e95ea8f5da73059d45c984036a78430073bc4355"&&hash!="a0e87e3a2d49738f47512e0dacc8ef4b45583d54edd6d236ed867a02a26df3b3"&&hash!="88d3a13df8dddfbe0bf8fc817a7f15172c1eeaea6cbdc03150c515e72eb5bab3"&&hash!="7ef88ebb7e2beddc1772511034f1a3b571d50781eedcf0486f50856a1225a9c3"&&hash!="a3f61114f869bab033842c7db7e28ed527feb1fe0af19f3eb5fec5e2c9a0a2ee"&&hash!="d7c1de9eb03aa6963499204c4488195d3f32169d5ef718d123f3c2a4de892156"&&hash!="7afb5cf7bb84491d5faa8e245b1282fefb5c2e6ebe62b17d74142dabc7f4f93c"&&hash!="146a0d9b1eceeced366a856b9aa2707b84c9ffa70687e8ea5b9c1024a017d49e"&&hash!="278ed9a2bd17afcf1298b264c891adfcc1bf6216b100c90be94adbaf7d8ceafd"&&hash!="8feb186aa56e093fd27a5b9bac4a3d457d84b111054e54fb3911896c77fa986a"&&hash!="1e934eee65c7bd835e7d1dbf8bee4d7e7f6a799a90aa5c9e180dfd4037a01ad5"&&hash!="e9d046a207978e3a239d0fe5c10cf062092403479563280e4187aaac33fe2c1e"&&hash!="3208d57ec4441a587fd6c5575eef03c158c154413a465224b46ab94f3b12b0ba"&&hash!="b22f7e5dd139f31bbfa4a9477a399f89311602ac4ba84bf0d3f6e08373b6aec1"&&hash!="cc4114b2841752e8b54011766ff6517b244ca76eca40bcb428722eaa8ee7191b"&&hash!="b34d8f59c3fe66a72ece37e8a7ceaeff33a61ece61b3ed6ed0927f48739448b4"&&hash!="0bb31bc64438b3b12f66f99e19530ce54271ad4673070b0d20270d353a6bdcf8"&&hash!="ac9d0a14c2e43c6cd97f56091105522d357c0f4fb446fb5796464c1bc243164c"&&hash!="5e378f1b03b0a831fea9806adb9a4882549b824ee6afc2ca625735b7bd851ae9"&&hash!="3a6b7d6458ac3c510cff5c517714766dcbebbcade6cb126ae326c4d2f6865983"&&hash!="2c6bb5a98051d87cecd534f8ab2f8861728726a13901046845ffcafc1662fd86"&&hash!="53b46d28617d5dc915d97b56e3533253a6240981ea5c01fb200ef81d9423c650"&&hash!="0eb29cfbc73f887b01888e70866aef6217fa8a7a0886946b0bcd3826b9df8ba9"&&hash!="1abe126f63a74a82173edbc1bb4804a69f87e91496b15c47edbf332fc9649337"&&hash!="d8b97d2c3c46fa6af62124196ba8b3d8919d082da28cee13bcb557aacd8c8c43"&&hash!="07bf5845e7165f14046626943d86789dcaca777a484bc625f5edfc46916486a5"&&hash!="fed41f78633a023d4b0318ebc6c9bc4a853b5bc5d49800c02b210f68e643208d"&&hash!="63094006ff0cac67d2897ecbf823a0293be3a1b651b62bfb16216fe1c5428762"&&hash!="8e6b5723d77443d2b25e28215ac14f90f5f8dcc7d595aca86c49df746a1c4824"&&hash!="190e65a1fe3735061e9524d64673cd91925c57f5b43d336d872869fed7ee3ef9"&&hash!="941cb308935d2436d6134ac6ca18e574b739b06426077937a94651c24435f94e"&&hash!="42afc0d06ae228840e2cf26377d175b095865ee4c001e48faba323051a6da57e"&&hash!="1f068b96592e30b7109360aa0f49c5df3711cfb968c04624333b3a047bece346"&&hash!="749265d99def057673acdf046ae2d0b99800e2fd36e6ec0d95dcd6823be5e823"&&hash!="6d9cc1e61b1e5d24637df473b913ae30acd9fd76b013e0455e9d79d60e7d0cb3"&&hash!="4a4d9d4a45edcaa4efa1e33a3c736f68bc440e509e632d2ca5a12ab55db5223c"&&hash!="90227642878941cd438e93502dde902b7d35112a3445042f3a9419fd7733218b"&&hash!="90d968e1c9ebb720b09d0342589f15566da396c9d3cf4171b76946ab4d0998e3"&&hash!="ec46f3ccee2af4aeb9a198c8377b7e4cd43566473b38c450e2b4f32ed87a08af"&&hash!="1b784f0f0d044fe5545869c6245f1a4ac941fdaa2cee5da74afba21c46a2315e"&&hash!="552f19ad794a4f6469891461eddc4658b18a4acd40fc96b0621ab056905ad6e7"&&hash!="49fcd4da5d99309c817244e70880d0f57c4ceb100af609571bfd46f171aaa77c"&&hash!="017a728cfced7f80930e0570b9cf9e41d6111614c9e498b55f92398d8ada084e"&&hash!="b83fdd0cc02b0594804b1a3640c3b1ee8648d7295a200feb41d01f8392579888"&&hash!="97c57cdf4fbb482470bc2f8176e0e1c70d778a73530ab078f3828441a04ee6b1"&&hash!="0101dc659dc4f3d5e89759a9cf88ded79aff139053707eaf560392d480459f10"&&hash!="37e1ae0b6a643525400647796f1a0358a2d23d4e8d23e8b2be13b0b92bf37a5a"&&hash!="f33578b3ddf25d23ebbde5dcc71963c610039a987fe8ca66b9890bbeca13b55a"&&hash!="d7c1de9eb03aa6963499204c4488195d3f32169d5ef718d123f3c2a4de892156"&&hash!="7afb5cf7bb84491d5faa8e245b1282fefb5c2e6ebe62b17d74142dabc7f4f93c"&&hash!="7ef88ebb7e2beddc1772511034f1a3b571d50781eedcf0486f50856a1225a9c3"&&hash!="1e934eee65c7bd835e7d1dbf8bee4d7e7f6a799a90aa5c9e180dfd4037a01ad5"&&hash!="146a0d9b1eceeced366a856b9aa2707b84c9ffa70687e8ea5b9c1024a017d49e"&&hash!="8feb186aa56e093fd27a5b9bac4a3d457d84b111054e54fb3911896c77fa986a"&&hash!="a3f61114f869bab033842c7db7e28ed527feb1fe0af19f3eb5fec5e2c9a0a2ee"&&hash!="fce7760e7d6892223b944d9837a41e013a97b7aee2628e3d550db0044524f819"&&hash!="530872e7c99cbc30ba6aaeac34f4a57199975095dddbe244d1ecdf329cdf8007"&&hash!="d6a7d58e066fe5a5f4577bd036eec9bcfee4ae788668b60c42e37219682de64b"&&hash!="1701e8ca79210d7f602026e494c3ebb8614b937c8886b72812353089137b3972"&&hash!="672ff750769c9498e106ebf5e448ade5f335be66db3d2278456df1401c815d8f"&&hash!="909268a85aeb6dbffc206b78ca7ebd988e12af47af9d40b3b6bea65b2c247dc3")throw new IOException("Przenieś zmodyfikowany HUD "+ver+" z folderu mods.");
 File.Move(old,old+"."+DateTime.UtcNow.Ticks+".bak");
 }
 }if(File.Exists(dest+".disabled")||File.Exists(dest))return;
 using(var src=Pack.Resource("hud"+Pack.versions[i]+".jar"))using(var output=File.Create(dest+".tmp"))src.CopyTo(output);
 File.Move(dest+".tmp",off?dest+".disabled":dest);
 }
 public static string Setup(int i,Action<string> report,CancellationToken ct){
 string v=Pack.versions[i];Pack.Prepare(i);Hud(i);
 if(i==0&&File.Exists(Path.Combine(Mods.Folder(i),"fabric-api-0.141.7+1.21.11.jar.disabled"))&&File.Exists(Path.Combine(Mods.Folder(i),"CzupaZ-HUD-1.0.0-rc1.jar")))throw new Exception("Włącz Fabric API w Moje mody, aby korzystać z CzupaZ HUD.");
 Action<string> check=t=>{ct.ThrowIfCancellationRequested();report(t);};
 Pack.Profile(i,check);if(i>=3)return v;Official.Prepare(i,check);
 var jobs=Rows("downloads.txt").Where(m=>m[0]==v||m[0]==Jre(i)).ToArray();
 Pull(jobs,"Java i biblioteki",report,ct);
 var idx=jobs.First(m=>m[1]=="index")[2];
 Pull(Objects(PathOf(idx)),"Zasoby gry",report,ct);
 string natives=PathOf("natives/"+v);Directory.CreateDirectory(natives);
 foreach(var m in jobs.Where(m=>m[1]=="native"))using(var z=new ZipArchive(File.OpenRead(PathOf(m[2])),ZipArchiveMode.Read)){
 foreach(var e in z.Entries.Where(x=>x.Name.EndsWith(".dll",StringComparison.OrdinalIgnoreCase))){
 using(var input=e.Open())using(var output=File.Create(Path.Combine(natives,Path.GetFileName(e.Name))))input.CopyTo(output);
 }}
 File.WriteAllText(Stamp(i),v);return PathOf(Jre(i)+"/bin/javaw.exe");
 }
}
