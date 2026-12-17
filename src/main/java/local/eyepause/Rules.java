package local.eyepause;
final class Rules {
 static final String[] packages={"com.instagram.android","com.google.android.youtube","app.morphe.android.youtube","org.videolan.vlc","com.sec.android.gallery3d","com.samsung.android.video","com.google.android.apps.photos","com.netflix.mediaclient"};
 static final String[] names={"Instagram Reels","YouTube & Shorts","YouTube • Alternate","VLC","Samsung Gallery","Samsung Video","Google Photos","Netflix"};
 static final int[] times={5,10,15,30,60};
 static String name(String pkg){
  for(int i=0;i<packages.length;i++)if(packages[i].equals(pkg))return names[i];
  return pkg;
 }
 static String choose(int mode,String pkg,boolean enabled,boolean extra){
  if(mode!=Modes.AUTO)return Modes.route(mode,pkg);
  if(!enabled||pkg==null||pkg.isEmpty())return "";
  String standard=Modes.route(mode,pkg);
  if(!standard.isEmpty())return standard;
  return extra?"Custom • "+pkg:"";
 }
 static int delay(int standard,int override){
  return override>=0&&override<=5?override:standard;
 }
 static int seconds(int value){
  for(int i:times)if(i==value)return i;
  return 15;
 }
 static boolean permit(boolean only,boolean connected){return !only||connected;}
 static boolean manual(long click,long pause,long now){
  return click>0 && (pause>=0?click>pause+500:now-click<650);
 }
}
