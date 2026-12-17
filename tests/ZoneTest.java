package local.eyepause;
class ZoneTest {
 public static void main(String[] args){
  TapZone z=new TapZone(0,0,1080,2340);
  assert z.pick(false)==0&&z.pick(true)==0;
  z.exclude(440,900,640,1270);
  assert z.pick(false)==-1;
  assert z.pick(true)==1;
  z.exclude(0,0,1080,2340);
  assert z.pick(true)==-1;
  System.out.println("PASS center, guarded pause, resume fallback, all points blocked");
 }
}
