package local.eyepause;
class RulesTest{
 public static void main(String[] args){
  for(String pkg:Rules.packages){
   assert !Rules.choose(0,pkg,true,false).isEmpty();
   assert Rules.choose(0,pkg,false,false).isEmpty();
  }
  assert Rules.choose(0,"test.player",true,true).equals("Custom • test.player");
  assert Rules.choose(0,"test.player",true,false).isEmpty();
  assert Rules.choose(0,"test.player",false,true).isEmpty();
  assert Rules.choose(1,Modes.INSTAGRAM,false,false).equals("Reels");
  assert Rules.choose(2,null,false,false).equals("Media");
  assert Rules.delay(0,3)==3&&Rules.delay(3,-1)==3&&Rules.delay(2,0)==0;
  assert !Rules.permit(true,false)&&Rules.permit(false,false)&&Rules.permit(true,true);
  assert !Rules.manual(1010,1000,1200)&&Rules.manual(1700,1000,1750);
  assert Rules.manual(1900,-1,2200)&&!Rules.manual(1000,-1,2000);
  for(int seconds:Rules.times){
   Gate g=GateTest.arm();
   assert g.frame(550,false,false,0,true)==1;
   assert g.monitor(850,false,true,seconds);
   assert g.monitor(549+seconds*1000,false,true,seconds);
   assert !g.monitor(550+seconds*1000,false,true,seconds);
   assert g.frame(551+seconds*1000,true,false,0,true)==0;
  }
  assert Rules.seconds(82)==15;
  System.out.println("PASS app selection, manual modes, custom routes, delays, Bluetooth gate, manual click guard and 5 timeouts");
 }
}
