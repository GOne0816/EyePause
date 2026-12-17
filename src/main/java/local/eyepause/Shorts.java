package local.eyepause;
final class Shorts {
 static boolean youtube(String pkg){
  return "com.google.android.youtube".equals(pkg)||"app.morphe.android.youtube".equals(pkg);
 }
 boolean player,tab,like,dislike,share,blocked;
 void scan(String id,String label,boolean selected,boolean large,boolean rail){
  String name=id.substring(id.lastIndexOf('/')+1);
  if(large&&(name.startsWith("reel_watch")||name.startsWith("reel_player")||name.equals("reel_recycler")||
    name.equals("reel_container")||name.startsWith("shorts_player")||name.startsWith("shorts_video")||name.equals("shorts_container")))player=true;
  if(selected&&(label.equals("shorts")||label.startsWith("shorts, tab")||name.equals("shorts_tab")))tab=true;
  if(rail){
   if(label.startsWith("like")||name.equals("like_button"))like=true;
   if(label.startsWith("dislike")||name.equals("dislike_button"))dislike=true;
   if(label.equals("share")||name.equals("share_button"))share=true;
  }
  if(name.contains("engagement_panel")||name.contains("comments_panel")||name.contains("comment_input")||
    name.contains("ad_overlay")||name.contains("reel_ad")||name.contains("skip_ad")||name.contains("live_chat")||
    name.contains("dialog_background")||name.contains("menu_sheet")||label.equals("skip ad"))blocked=true;
 }
 boolean viewer(){return player||(tab&&dislike&&(share||like));}
}
