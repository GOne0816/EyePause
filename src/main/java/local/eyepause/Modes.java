package local.eyepause;

final class Modes {
 static final int AUTO=0, REELS=1, MEDIA=2;
 static final String INSTAGRAM="com.instagram.android";
 static String route(int mode,String pkg){
  if(mode==MEDIA)return "Media";
  if(INSTAGRAM.equals(pkg))return "Reels";
  if(mode!=AUTO || pkg==null)return "";
  switch(pkg){
   case "com.google.android.youtube":return "YouTube";
   case "app.morphe.android.youtube":return "YouTube • Alternate";
   case "org.videolan.vlc":return "VLC";
   case "com.sec.android.gallery3d":return "Gallery";
   case "com.samsung.android.video":return "Samsung Video";
   case "com.google.android.apps.photos":return "Photos";
   case "com.netflix.mediaclient":return "Netflix";
   default:return "";
  }
 }
 static int spacing(boolean saver,boolean instant,boolean waiting){
  if(waiting)return saver?95:60;
  return saver?(instant?145:280):(instant?90:180);
 }
 static int poll(boolean saver,boolean camera){
  return camera?250:saver?650:350;
 }
}
