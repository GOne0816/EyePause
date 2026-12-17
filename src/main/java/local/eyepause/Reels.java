package local.eyepause;
import android.accessibilityservice.*;
import android.graphics.*;
import android.os.SystemClock;
import android.view.*;
import android.view.accessibility.*;
import java.util.*;

public class Reels extends AccessibilityService {
 static Reels service;
 static final String IG="com.instagram.android";
 static final int OTHER=0, UNKNOWN=1, VIEWER=2;
 long scroll, tap=-1000, lastClick=-1;
 int revision,window;
 String target="";
 String result="Waiting for Reels";
 String foreground(){
  AccessibilityNodeInfo n=getRootInActiveWindow();
  return n==null?"":String.valueOf(n.getPackageName());
 }
 boolean marker,blocked,playVisible,pauseVisible;
 int x,y;
 AccessibilityNodeInfo button;
 public void onServiceConnected(){service=this;Panel.sync(this);}
 public void onDestroy(){if(service==this){service=null;Panel.sync(this);}super.onDestroy();}
 public void onInterrupt(){revision++;}
 public void onAccessibilityEvent(AccessibilityEvent e){
  if(!Watch.active)return;
  if(e.getEventType()==AccessibilityEvent.TYPE_VIEW_CLICKED){lastClick=SystemClock.elapsedRealtime();return;}
  if(e.getEventType()==AccessibilityEvent.TYPE_VIEW_SCROLLED){
   scroll=SystemClock.elapsedRealtime();revision++;
  }
  if(e.getEventType()==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && e.getWindowId()>=0 && e.getWindowId()!=window)revision++;
 }
 String expected=IG;
 int inspect(boolean play){return inspect(play,IG);}
 int inspect(boolean play,String pkg){
  expected=pkg;
  boolean yt=Shorts.youtube(pkg);
  if(!yt&&!IG.equals(pkg))return OTHER;
  Shorts shorts=new Shorts();
  result="Full-screen Reel not detected";
  button=null;marker=blocked=playVisible=pauseVisible=false;
  AccessibilityNodeInfo root=getRootInActiveWindow();
  if(root==null)return UNKNOWN;
  if(!expected.equals(String.valueOf(root.getPackageName())))return OTHER;
  window=root.getWindowId();
  Rect bounds=new Rect();root.getBoundsInScreen(bounds);
  Rect screen=getSystemService(WindowManager.class).getCurrentWindowMetrics().getBounds();
  if(bounds.width()<screen.width()*.93||bounds.height()<screen.height()*.82||bounds.width()>bounds.height())return UNKNOWN;
  x=bounds.centerX();y=bounds.top+Math.round(bounds.height()*.43f);
  ArrayDeque<AccessibilityNodeInfo> q=new ArrayDeque<>();q.add(root);
  TapZone zone=new TapZone(bounds.left,bounds.top,bounds.width(),bounds.height());
  int count=0;
  boolean incomplete=false;
  while(!q.isEmpty()&&count++<800){
   AccessibilityNodeInfo n=q.remove();
   if(n.isVisibleToUser()){
    String id=String.valueOf(n.getViewIdResourceName()).toLowerCase(Locale.ROOT);
    String label=String.valueOf(n.getContentDescription()).toLowerCase(Locale.ROOT).trim();
    Rect r=new Rect();n.getBoundsInScreen(r);
    if(yt){
     shorts.scan(id,label,n.isSelected(),r.width()>=bounds.width()*.78&&r.height()>=bounds.height()*.55&&r.contains(bounds.centerX(),bounds.centerY()),r.centerX()>bounds.left+bounds.width()*.7&&r.centerY()>bounds.height()*.16);
    }else if(id.contains("clips_viewer")||id.contains("reels_viewer")||id.contains("clips_video")||
       (n.isSelected()&&(label.equals("reels")||label.equals("reels tab")||id.endsWith("clips_tab"))))marker=true;
    if((n.isEditable()&&n.isFocused())||id.contains("bottom_sheet")||id.contains("comment_composer")||id.contains("share_sheet"))blocked=true;
    boolean center=r.contains(bounds.centerX(),bounds.centerY())||r.contains(x,y);
    boolean videoControl=yt?center:(center||id.contains("clips")||id.contains("video"));
    if(videoControl&&(label.equals("play")||label.equals("play video")||label.equals("play reel")||id.endsWith("/play_button")))playVisible=true;
    if(videoControl&&(label.equals("pause")||label.equals("pause video")||label.equals("pause reel")))pauseVisible=true;
    String verb=play?"play":"pause";
    if(videoControl&&n.isClickable()&&n.isEnabled()&&(label.equals(verb)||label.equals(verb+" video")||label.equals(verb+" reel")||(play&&id.endsWith("/play_button")))&&r.intersects(bounds.left,bounds.top,bounds.right,bounds.bottom))button=n;
    else if((n.isClickable()||n.isLongClickable()||n.isEditable())&&(r.width()<bounds.width()*.72||r.height()<bounds.height()*.40))zone.exclude(r.left,r.top,r.right,r.bottom);
   }
   for(int i=0;i<n.getChildCount();i++){if(q.size()>=800){incomplete=true;break;}AccessibilityNodeInfo c=n.getChild(i);if(c!=null)q.add(c);}
  }
  if(yt){
   marker=shorts.viewer();
   if(!marker){result="Shorts viewer not identified";return UNKNOWN;}
   blocked|=shorts.blocked;
  }
  if(blocked){result="Sheet or editor visible";return UNKNOWN;}
  if(incomplete||!q.isEmpty()){result="Viewer scan incomplete";return UNKNOWN;}
  if(button!=null){target="button";}
  else{
   int point=zone.pick(play||yt);
   if(point<0){result="Tap area occupied";return UNKNOWN;}
   x=zone.xs[point];y=zone.ys[point];target=point==0?"center":"clear area";
  }
  if(SystemClock.elapsedRealtime()-scroll<=450){result="Waiting for scroll to end";return UNKNOWN;}
  return marker?VIEWER:UNKNOWN;
 }
 boolean send(){
  AccessibilityNodeInfo n=getRootInActiveWindow();
  if(n==null||window!=n.getWindowId()||!expected.equals(String.valueOf(n.getPackageName())))return false;
  if(button!=null)return button.refresh()&&button.isVisibleToUser()&&button.performAction(AccessibilityNodeInfo.ACTION_CLICK);
  long now=SystemClock.elapsedRealtime();
  if(now-tap<450)return false;
  tap=now;
  Path line=new Path();line.moveTo(x,y);
  return dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(line,0,45)).build(),null,null);
 }
}







