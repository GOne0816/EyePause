package local.eyepause;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
public class Panel extends AppWidgetProvider {
 public void onUpdate(Context c,AppWidgetManager m,int[] ids){sync(c);}
 static PendingIntent command(Context c,String action){
  Intent i=new Intent(c,Watch.class).setAction(action);
  if(!"widget".equals(action))return PendingIntent.getService(c,94,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  return PendingIntent.getForegroundService(c,94,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 }
 static PendingIntent home(Context c){
  return PendingIntent.getActivity(c,94,new Intent(c,Home.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE);
 }
 static void sync(Context c){
  AppWidgetManager m=AppWidgetManager.getInstance(c);
  ComponentName name=new ComponentName(c,Panel.class);
  if(m==null||m.getAppWidgetIds(name).length==0)return;
  RemoteViews view=new RemoteViews(c.getPackageName(),R.layout.panel);
  boolean setup=c.checkSelfPermission(android.Manifest.permission.CAMERA)!=0||
    (c.getSharedPreferences("settings",0).getInt("mode",Modes.AUTO)!=Modes.MEDIA&&Reels.service==null);
  String state=Watch.paused?"Paused":Watch.active?"Monitoring":"Off";
  String label=Watch.paused?"Resume":Watch.active?"Stop":setup?"Set up":"Start";
  view.setTextViewText(R.id.panel_state,Words.tr(c,state));
  view.setTextViewText(R.id.panel_action,Words.tr(c,label));
  view.setTextColor(R.id.panel_action,Watch.active&&!Watch.paused?0xffffbb9e:0xff74e7d1);
  view.setOnClickPendingIntent(R.id.panel_root,home(c));
  view.setOnClickPendingIntent(R.id.panel_action,!Watch.active&&setup?home(c):command(c,Watch.paused?"continue":Watch.active?"stop":"widget"));
  m.updateAppWidget(name,view);
 }
}

