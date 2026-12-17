package local.eyepause;
class ShortsTest{
 public static void main(String[] args){
  assert Shorts.youtube("app.morphe.android.youtube");
  assert Shorts.youtube("com.google.android.youtube");
  assert !Shorts.youtube("com.google.android.youtube.other");
  Shorts s=new Shorts();
  s.scan("app:id/reel_player_view","",false,false,false);
  s.scan("app:id/player","",false,true,false);
  s.scan("app:id/tab","shorts",false,false,false);
  assert !s.viewer();
  s.scan("app:id/reel_watch_fragment_root","",false,true,false);
  assert s.viewer()&&!s.blocked;
  s.scan("app:id/engagement_panel","",false,false,false);
  assert s.blocked;
  s=new Shorts();
  s.scan("app:id/tab","shorts",true,false,false);
  assert !s.viewer();
  s.scan("","dislike this video",false,false,true);
  s.scan("","share",false,false,true);
  assert s.viewer();
  System.out.println("PASS Shorts app checks, regular player, thumbnail, full-screen, comments, selected tab and side controls");
 }
}
