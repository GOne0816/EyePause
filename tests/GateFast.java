package local.eyepause;
class GateTest {
 static Gate arm(){
  Gate g=new Gate();
  assert !g.monitor(0,false,true);
  assert g.monitor(10,true,true);
  g.frame(20,true,false,0,true);
  g.frame(450,true,false,0,true);
  assert g.armed;
  return g;
 }
 public static void main(String[] args){
  Gate g=arm();
  assert g.frame(550,false,true,0,false)==0;
  assert g.frame(750,true,false,0,false)==0;
  assert g.frame(880,false,false,0,false)==1;
  assert !g.monitor(990,false,false);
  assert g.monitor(1200,true,false)&&!g.armed;
  g=arm();assert !g.monitor(550,false,true);
  g=arm();assert g.frame(550,false,false,0,true)==1;
  assert g.monitor(700,false,true);
  assert g.frame(900,true,false,0,true)==2;
  assert g.frame(1550,true,false,0,true)==0;
  g=arm();g.frame(550,false,false,0,true);g.monitor(650,false,true);
  assert !g.monitor(15550,false,true);
  g=arm();assert g.frame(550,false,false,2,false)==0;
  assert g.frame(1550,false,false,2,false)==0;
  assert g.frame(2550,false,false,2,false)==1;
  assert g.monitor(4500,true,false)&&g.ignored;
  g=arm();g.frame(550,false,false,0,true);g.requireGaze=true;
  assert g.monitor(700,false,true);
  assert !g.canResume(false,0);
  assert !g.canResume(true,1);
  assert g.canResume(true,0);
  assert g.frame(800,true,false,0,true)==Gate.PLAY;
  assert !g.requireGaze;
  g=arm();g.frame(550,false,false,0,true);g.requireGaze=true;
  assert g.monitor(700,false,true,5);
  assert !g.monitor(5550,false,true,5)&&!g.requireGaze;
  System.out.println("PASS uncertain gaze, verified return, pending gaze timeout");
  System.out.println("PASS idle, instant, blink, release, re-arm, manual pause, resume, timeout, delay, ignored pause");
 }
}


