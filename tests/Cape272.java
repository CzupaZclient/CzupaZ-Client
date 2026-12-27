package czupaz;
public class Cape272{
 public static void main(String[] args){
  String p="Tester";
  assert !Vanity.replacesCape(null);
  assert !Vanity.replacesCape(p);
  for(int id=0;id<155;id++){
   Vanity.change(p,id,9);
   assert Vanity.replacesCape(p)==(id<40);
   assert Vanity.replacesCape("@"+Vanity.get(p))==(id<40);
   assert !Vanity.replacesCape("Second");
   Vanity.change(p,id,9);
   assert !Vanity.replacesCape(p);
  }
  Vanity.change(p,43,0);Vanity.change(p,76,0);assert !Vanity.replacesCape(p);
  Vanity.change(p,39,0);assert Vanity.replacesCape(p);
  Vanity.change(p,-1,0);assert !Vanity.replacesCape(p);
  System.out.println("OK 40 capes, 115 non-capes, toggle, clear, peer, isolation");
 }
}
