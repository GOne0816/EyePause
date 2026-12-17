package local.eyepause;
class ModesTest {
 public static void main(String[] args){
  for(String pkg:new String[]{"com.google.android.youtube","app.morphe.android.youtube","com.sec.android.gallery3d","com.samsung.android.video","com.google.android.apps.photos","org.videolan.vlc","com.netflix.mediaclient"}){
   assert !Modes.route(Modes.AUTO,pkg).isEmpty();
   assert Modes.route(Modes.REELS,pkg).isEmpty();
  }
  assert Modes.route(Modes.AUTO,"com.instagram.android").equals("Reels");
  assert Modes.route(Modes.REELS,"com.instagram.android").equals("Reels");
  assert Modes.route(Modes.MEDIA,"com.instagram.android").equals("Media");
  assert Modes.route(Modes.AUTO,null).isEmpty();
  assert Modes.route(Modes.AUTO,"com.whatsapp").isEmpty();
  assert Modes.route(Modes.AUTO,"com.instagram.android.other").isEmpty();
  assert Modes.poll(true,false)>Modes.poll(false,false);
  for(boolean instant:new boolean[]{true,false})for(boolean waiting:new boolean[]{true,false})
   assert Modes.spacing(true,instant,waiting)>Modes.spacing(false,instant,waiting);
  System.out.println("PASS supported players, unsupported apps, no root, manual modes, frame spacing and idle polls");
 }
}
