package local.eyepause;
import android.app.*;
import android.content.*;
import android.os.Build;
import android.service.quicksettings.*;

public class Quick extends TileService {
 static Quick visible;
 static void refresh(){
  if(visible!=null)visible.render();
 }
 void render(){
  Tile tile=getQsTile();
  if(tile==null)return;
  tile.setState(Watch.active?Tile.STATE_ACTIVE:Tile.STATE_INACTIVE);
  tile.setLabel("EyePause");
  tile.setSubtitle(Words.tr(this,Watch.paused?"Paused":Watch.active?"Monitoring":"Off"));
  tile.setContentDescription(Words.tr(this,Watch.active?"Stop":"Start")+" EyePause");
  tile.updateTile();
 }
 public void onStartListening(){super.onStartListening();visible=this;render();}
 public void onStopListening(){if(visible==this)visible=null;super.onStopListening();}
 public void onDestroy(){if(visible==this)visible=null;super.onDestroy();}
 public void onClick(){
  super.onClick();
  if(Watch.active){
   Watch.status="Detection off";
   stopService(new Intent(this,Watch.class));return;
  }
  if(isLocked())unlockAndRun(this::open);else open();
 }
 private void open(){
  if(Watch.active)return;
  if(checkSelfPermission(android.Manifest.permission.CAMERA)!=0 ||
    (getSharedPreferences("settings",0).getInt("mode",Modes.AUTO)!=Modes.MEDIA&&Reels.service==null)){
   android.widget.Toast.makeText(this,"Open EyePause to check camera and Accessibility settings",android.widget.Toast.LENGTH_LONG).show();
   return;
  }
  try{
   startForegroundService(new Intent(this,Watch.class).setAction("tile"));
  }catch(IllegalStateException|SecurityException e){prompt(this);}
 }
 static void prompt(Context c){
  NotificationManager nm=c.getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("quick_start","Quick start",NotificationManager.IMPORTANCE_DEFAULT));
  if(!nm.areNotificationsEnabled()||nm.getNotificationChannel("quick_start").getImportance()==NotificationManager.IMPORTANCE_NONE){
   android.widget.Toast.makeText(c,"Open EyePause to start detection",android.widget.Toast.LENGTH_LONG).show();return;
  }
  PendingIntent pi=PendingIntent.getForegroundService(c,81,new Intent(c,Watch.class).setAction("confirm"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  nm.notify(81,new Notification.Builder(c,"quick_start").setSmallIcon(R.drawable.eye)
    .setContentTitle("Start EyePause?").setContentText("Tap Start to enable camera detection without leaving your video.")
    .setContentIntent(pi).setAutoCancel(true).setTimeoutAfter(45000)
    .addAction(new Notification.Action.Builder(null,"Start",pi).build()).build());
  if(BuildConfig.DEBUG)android.util.Log.i("EyePauseTest","Tile requested notification confirmation");
 }
}



