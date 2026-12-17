package local.eyepause;
import android.app.*;
import android.content.*;
import android.media.AudioManager;
import android.view.KeyEvent;
import android.os.*;
import android.hardware.display.DisplayManager;
import android.util.Size;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.lifecycle.LifecycleService;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.*;
import java.util.*;

public class Watch extends LifecycleService {
 static volatile boolean active,paused;
 static volatile int visual;
 static Watch running;
 static void appearance(Context c){
  Panel.sync(c);Quick.refresh();
  if(running!=null&&active&&!running.closed)running.refreshNote();
 }
 Notification.Action action(String label,String cmd){
  return new Notification.Action.Builder(null,Words.tr(this,label),Panel.command(this,cmd)).build();
 }
 Notification buildNote(String value){
  note=new Notification.Builder(this,"watch").setSmallIcon(visual==1?R.drawable.looking:visual==2?R.drawable.blink:visual==3?R.drawable.away:R.drawable.eye)
   .setContentTitle("EyePause  •  "+Words.tr(this,paused?"Paused":"Monitoring"))
   .setColor(0xff177c72).setOngoing(true).setOnlyAlertOnce(true)
   .setContentIntent(Panel.home(this)).setContentText(Words.tr(this,value))
   .setStyle(new Notification.BigTextStyle().bigText(Words.tr(this,value)))
   .addAction(action(paused?"Resume":"Pause",paused?"continue":"hold"))
   .addAction(action("Stop","stop"));
  return note.build();
 }
 void refreshNote(){
  getSystemService(NotificationManager.class).notify(8,buildNote(status));
 }
 static volatile String status="Ready for setup";
 SharedPreferences prefs;
 ProcessCameraProvider provider;
 ImageAnalysis analysis;
 DisplayManager.DisplayListener rotation=new DisplayManager.DisplayListener(){
  public void onDisplayAdded(int id){}
  public void onDisplayRemoved(int id){}
  public void onDisplayChanged(int id){
   if(id==0 && analysis!=null)analysis.setTargetRotation(getSystemService(DisplayManager.class).getDisplay(0).getRotation());
  }
 };
 FaceDetector detector;
 Iris iris;
 final Gaze gaze=new Gaze();
 static volatile float eyeX,eyeY;
 static volatile boolean blink;
 static void neutral(){eyeX=eyeY=0;blink=false;}
 long last;
 boolean closed;
 final Gate gate=new Gate();
 final Handler timer=new Handler(Looper.getMainLooper());
 AudioManager audio;
 AudioLink link;
 String currentPkg="";
 int pauseDelay=2;
 androidx.lifecycle.LiveData<CameraState> cameraState;

 Notification.Builder note;
 String shown="";
 BroadcastReceiver lock=new BroadcastReceiver(){
  public void onReceive(Context c,Intent i){finishWatch("Stopped • Screen locked");}
 };
 public void onCreate(){
  super.onCreate();
  prefs=getSharedPreferences("settings",0);
  registerReceiver(lock,new IntentFilter(Intent.ACTION_SCREEN_OFF),RECEIVER_NOT_EXPORTED);
 }
 void finishWatch(String msg){status=msg;closed=true;stopSelf();}
 public int onStartCommand(Intent i,int flags,int id){
  super.onStartCommand(i,flags,id);
  if(i==null || "stop".equals(i.getAction())){finishWatch("Detection off");return START_NOT_STICKY;}
  getSystemService(NotificationManager.class).cancel(81);
  if(Calibrate.visible){finishWatch("Finish calibration before starting");return START_NOT_STICKY;}
  if(active){
   if("hold".equals(i.getAction())||"continue".equals(i.getAction())){
    paused="hold".equals(i.getAction());
    routeReset();checkedAt=0;
    if(paused)release();
    shown=status=paused?"Camera off • Monitoring paused":"Camera off • Waiting for media";
    appearance(this);
   }
   return START_NOT_STICKY;
  }
  if("hold".equals(i.getAction())||"continue".equals(i.getAction())){finishWatch("Detection off");return START_NOT_STICKY;}
  boolean tile="tile".equals(i.getAction())||"widget".equals(i.getAction());
  running=this;paused=false;active=true;Quick.refresh();Panel.sync(this);
  NotificationManager nm=getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("watch","Detection",NotificationManager.IMPORTANCE_LOW));
  status="Camera off • Waiting for media";
  try{
   try{
    startForeground(8,buildNote(status));
    if(tile||"confirm".equals(i.getAction()))trace(tile?"Tile started monitoring":"Notification started monitoring");
   }catch(IllegalStateException|SecurityException e){
    finishWatch("Open EyePause to start detection");
    if(tile)Quick.prompt(this);
    return START_NOT_STICKY;
   }
   power=getSystemService(PowerManager.class);
   perf.thermal(power.getCurrentThermalStatus(),SystemClock.elapsedRealtime());
   power.addThermalStatusListener(getMainExecutor(),thermal);
   detector=FaceDetection.getClient(new FaceDetectorOptions.Builder().setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL).build());
   com.google.common.util.concurrent.ListenableFuture<ProcessCameraProvider> f=ProcessCameraProvider.getInstance(this);
   f.addListener(()->{
    if(closed)return;
    try{
     provider=f.get();
     audio=getSystemService(AudioManager.class);
     link=new AudioLink(audio,()->{
      if(closed)return;
      routeReset();checkedAt=0;
      if(prefs.getBoolean("btOnly",false)&&!link.connected){
       release();show("Camera off • Waiting for Bluetooth audio");
      }
     });
     link.start(timer);
     getSystemService(DisplayManager.class).registerDisplayListener(rotation,timer);
     poll.run();
    }catch(Exception e){finishWatch("Could not open front camera");}
   },getMainExecutor());
  }catch(Exception e){finishWatch("Check camera permission and restart");}
  return START_NOT_STICKY;
 }
 void show(String value){
  if(paused)value="Camera off • Monitoring paused";
  if(closed||shown.equals(value))return;
  shown=status=value;
  refreshNote();
 }
 void release(){
  visual=0;neutral();gaze.clear();optics.attach(null);steadySince=missingSince=-1;absent=false;
  if(analysis==null)return;
  if(cameraState!=null)cameraState.removeObservers(this);
  cameraState=null;
  ImageAnalysis old=analysis;analysis=null;
  old.clearAnalyzer();provider.unbind(old);
 }
 boolean reelsOnly,shortTap;
 String touchPkg=Reels.IG;
 boolean tapping(){return reelsOnly||shortTap;}
 Reels owner;
 int revision,window;
 long pausedAt,checkedAt,noticeUntil,probeAt,retryUntil;
 boolean pausedUI,playingUI;
 void trace(String event){if(BuildConfig.DEBUG)android.util.Log.i("EyePauseTest",event);}

 String route="";
 int mode=-1;
 boolean saver=true;
 final Adaptive perf=new Adaptive();
 final Optics optics=new Optics();
 PowerManager power;
 boolean systemSave,lowLight=true,absent,uncapped;
 long steadySince=-1,missingSince=-1,policyAt=-1;
 final PowerManager.OnThermalStatusChangedListener thermal=level->{
  if(closed)return;
  boolean hold=perf.thermal(level,SystemClock.elapsedRealtime());
  trace("Thermal level "+level+(hold?" • cooling":""));
  if(hold){routeReset();release();if(note!=null)show("Camera off • Cooling down");}
 };
 boolean headAway(Face face,int level){
  return Math.abs(face.getHeadEulerAngleY())>31-5*level||Math.abs(face.getHeadEulerAngleX())>32-5*level;
 }
 String currentRoute(){
  String pkg=mode==Modes.MEDIA||Reels.service==null?"":Reels.service.foreground();
  currentPkg=pkg;
  return Rules.choose(mode,pkg,prefs.getBoolean("use."+pkg,true),prefs.getBoolean("extra."+pkg,false));
 }
 void routeReset(){
  gaze.clear();neutral();gate.reset();owner=null;shortTap=false;touchPkg=Reels.IG;noticeUntil=probeAt=retryUntil=0;pausedUI=playingUI=false;
 }
 String notice="";
 void skip(String reason){trace(reason);gate.reset();owner=null;shortTap=false;touchPkg=Reels.IG;notice=reason;noticeUntil=SystemClock.elapsedRealtime()+3000;show(reason);}
 boolean monitor(){
  if(paused){release();return false;}
  long now=SystemClock.elapsedRealtime();
  int selected=prefs.getInt("mode",Modes.AUTO);
  if(policyAt<0||now-policyAt>=3000){
   policyAt=now;systemSave=power.isPowerSaveMode();
  }
  if(perf.thermal(perf.heat,now)){
   routeReset();release();show("Camera off • Cooling down");return false;
  }
  if(!Rules.permit(prefs.getBoolean("btOnly",false),link.connected)){
   routeReset();release();show("Camera off • Waiting for Bluetooth audio");return false;
  }
  saver=systemSave||prefs.getBoolean("saver",true);
  lowLight=prefs.getBoolean("light",true);
  if(selected!=mode||now-checkedAt>=230||checkedAt==0){
   boolean changed=mode!=selected;
   mode=selected;checkedAt=now;
   String next=currentRoute();
   if(changed||!next.equals(route)){
    routeReset();route=next;reelsOnly="Reels".equals(route);
    if(analysis!=null){release();return false;}
   }
  }
  pauseDelay=Rules.delay(prefs.getInt("delay",2),mode==Modes.AUTO?prefs.getInt("delay."+currentPkg,-1):-1);
  if(route.isEmpty()||(mode!=Modes.MEDIA&&Reels.service==null)){
   routeReset();release();
   show(mode!=Modes.MEDIA&&Reels.service==null?"Camera off • Enable EyePause Reels accessibility":
    mode==Modes.REELS?"Camera off • Open Instagram":"Camera off • Waiting for a supported player");
   return false;
  }
  if(shortTap&&(gate.sent<0||!prefs.getBoolean("shorts",true))){routeReset();}
  if(tapping()&&owner!=null&&gate.sent>=0&&(owner!=Reels.service||revision!=owner.revision)){skip("Video changed • Resume cancelled");}
  if(mode!=Modes.MEDIA&&Reels.service!=null&&Rules.manual(Reels.service.lastClick,gate.sent,now)){
   if(gate.sent>=0)trace("Manual control • Pending resume cancelled");
   routeReset();
  }
  boolean normal=audio.getMode()==AudioManager.MODE_NORMAL;
  if(!normal)routeReset();
  long t=SystemClock.elapsedRealtime();
  boolean playing=audio.isMusicActive();
  if(tapping()&&owner!=null&&gate.sent>=0){
   if(t-pausedAt>=250&&t-probeAt>=240){
    probeAt=t;
    int view=owner.inspect(true,touchPkg);
    if(view==Reels.OTHER||(view==Reels.VIEWER&&owner.window!=window)){skip("Window changed");release();return false;}
    pausedUI=view==Reels.VIEWER&&owner.playVisible&&!owner.pauseVisible;
    playingUI=view==Reels.VIEWER&&owner.pauseVisible&&!owner.playVisible;
   }
   if(pausedUI)playing=false;
   if(playingUI&&gate.confirmed&&playing){skip("Already playing");}
  }
  boolean pending=gate.sent>=0;
  boolean wasConfirmed=gate.confirmed;
  boolean open=normal&&gate.monitor(t,playing,prefs.getBoolean("window",false),prefs.getInt("duration",15));
  if(tapping()&&pending){
   if(!wasConfirmed&&gate.confirmed)trace(pausedUI?"Play control detected":"Audio stopped");
   if(gate.sent<0)trace(gate.ignored?"No pause confirmation":"Resume window ended");
  }
  if(open)return true;
  release();
  show(normal?route+" • Camera off • Waiting for audio":"Camera off • Call or audio interruption");
  return false;
 }
 final Runnable poll=new Runnable(){
  public void run(){
   if(closed)return;
   try{
    if(monitor()&&analysis==null){
     show("Media active • Opening camera");
     ImageAnalysis.Builder config=new ImageAnalysis.Builder().setTargetResolution(new Size(640,480)).setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST);
     int fps=!uncapped&&(saver||perf.heat>=1)?Optics.target(config,provider):0;
     ImageAnalysis a=config.build();
     analysis=a;rotation.onDisplayChanged(0);
     a.setAnalyzer(getMainExecutor(),p->frame(p,a));
     Camera cam;
     try{cam=provider.bindToLifecycle(Watch.this,CameraSelector.DEFAULT_FRONT_CAMERA,a);}
     catch(RuntimeException e){if(fps==0)throw e;uncapped=true;release();timer.postDelayed(this,400);return;}
     optics.attach(cam);
     trace("Camera opened • FPS "+(fps==0?"default":fps)+" • thermal "+perf.heat+" • saver "+saver);
     cameraState=cam.getCameraInfo().getCameraState();
     cameraState.observe(Watch.this,s->{if(analysis==a&&s.getError()!=null){
      if(fps>0&&!uncapped){uncapped=true;release();}
      else finishWatch("Camera unavailable • Restart detection");
     }});
    }
    if(!closed)timer.postDelayed(this,perf.cooling?2000:Modes.poll(saver,analysis!=null));
   }catch(Exception e){finishWatch("Camera unavailable • Restart detection");}
  }
 };
 @androidx.camera.core.ExperimentalGetImage
 void frame(ImageProxy p,ImageAnalysis source){
  long now=SystemClock.elapsedRealtime();
  if(closed||source!=analysis||now-last<perf.interval(saver,pauseDelay==0,gate.sent>=0,steadySince>=0&&now-steadySince>1800,absent)||p.getImage()==null){p.close();return;}
  last=now;
  try{
   optics.sample(p,now,lowLight);
   detector.process(InputImage.fromMediaImage(p.getImage(),p.getImageInfo().getRotationDegrees()))
    .addOnCompleteListener(t->{
     if(closed||source!=analysis){p.close();return;}
     if(!t.isSuccessful()){p.close();finishWatch("Face detector unavailable");return;}
     List<Face> fs=t.getResult();
     if(fs.size()==1&&!headAway(fs.get(0),prefs.getInt("sense",1))&&prefs.getBoolean("gaze",false)&&prefs.getBoolean("calibrated",false)){
      if(iris==null)iris=new Iris(this);
      if(!iris.failed){
       iris.read(p,point->{if(!closed&&source==analysis)detect(fs,point);});
       return;
      }
     }
     p.close();detect(fs,null);
    });
  }catch(Exception e){p.close();finishWatch("Camera frame error");}
 }
 void detect(List<Face> fs,float[] point){
  int level=prefs.getInt("sense",1);
  neutral();
  Face face=null;
  for(Face f:fs)if(face==null||f.getBoundingBox().width()>face.getBoundingBox().width())face=f;
  String state="No face";
  if(face!=null){
   Float l=face.getLeftEyeOpenProbability(),r=face.getRightEyeOpenProbability();
   if(headAway(face,level))state="Looking away";
   else if(l!=null&&r!=null&&l<.35&&r<.35)state="Eyes closed";
   else state="Facing screen";
  }
  blink=state.equals("Eyes closed");
  if(point!=null&&state.equals("Facing screen")&&prefs.getBoolean("gaze",false)){
   float[] profile=Iris.profile(prefs);
   if(profile!=null){
    eyeX=-(point[0]-profile[0])/profile[2];eyeY=(point[1]-profile[1])/profile[3];
    if(gaze.update(point,profile,level,SystemClock.elapsedRealtime()))state="Gaze away";
   }
  }else gaze.clear();
  try{
   if(!monitor())return;
   visual=state.equals("Facing screen")?1:state.equals("Eyes closed")?2:3;
   long stamp=SystemClock.elapsedRealtime();
   absent=face==null;
   if(state.equals("Facing screen")&&gaze.count==0){if(steadySince<0)steadySince=stamp;}else steadySince=-1;
   if(!absent)missingSince=-1;
   else if(optics.light.dim){
    if(missingSince<0)missingSince=stamp;
    if(stamp-missingSince<420)return;
   }
   if(state.equals("Facing screen")&&!gate.canResume(point!=null,gaze.count))return;
   if(tapping()&&gate.confirmed&&SystemClock.elapsedRealtime()-pausedAt<500)return;
   if(tapping()&&gate.confirmed&&state.equals("Facing screen")){
    Reels candidate=Reels.service;
    if(candidate==null||candidate!=owner||revision!=candidate.revision){skip("Video changed");return;}
    int view=candidate.inspect(true,touchPkg);
    if(view==Reels.UNKNOWN){
     long now=SystemClock.elapsedRealtime();
     if(retryUntil==0)retryUntil=now+1200;
     if(now<retryUntil)return;
     skip(candidate.result);return;
    }
    if(view!=Reels.VIEWER||candidate.window!=window||candidate.pauseVisible){skip("Viewer changed or already playing");return;}
   }
   int action=gate.frame(SystemClock.elapsedRealtime(),state.equals("Facing screen"),state.equals("Eyes closed"),pauseDelay,prefs.getBoolean("window",false));
   if(action==Gate.PAUSE)gate.requireGaze=state.equals("Gaze away");
   if(action!=Gate.NONE&&!route.equals(currentRoute())){routeReset();checkedAt=0;release();return;}
   if(action!=Gate.NONE&&prefs.getBoolean("btOnly",false)&&!AudioLink.connected(audio)){routeReset();release();return;}
   if(action==Gate.PAUSE&&!audio.isMusicActive()){routeReset();return;}
   if(action==Gate.PLAY&&audio.isMusicActive()&&!pausedUI){routeReset();return;}
   if(action==Gate.PAUSE&&mode==Modes.AUTO&&route.startsWith("YouTube")&&prefs.getBoolean("shorts",true)){
    Reels service=Reels.service;
    String pkg=service==null?"":service.foreground();
    if(!Shorts.youtube(pkg)||!route.equals(Modes.route(mode,pkg))){skip("Player changed");return;}
    int view=service.inspect(false,pkg);
    if(service.marker){
     if(view!=Reels.VIEWER||service.playVisible){skip(view!=Reels.VIEWER?service.result:"Short already paused");return;}
     shortTap=true;touchPkg=pkg;trace("Shorts viewer detected");
    }else trace("YouTube • Using media keys");
   }
   if(tapping()&&action!=Gate.NONE){
    boolean play=action==Gate.PLAY;
    Reels r=Reels.service;
    if(r==null||r.inspect(play,touchPkg)!=Reels.VIEWER||
       (play&&(owner!=r||revision!=r.revision||window!=r.window))){
     skip(r==null?"Reels unavailable":play&&owner!=r?"Video changed • Resume cancelled":r.result);return;
    }
    if(!r.send()){skip("Reels control unavailable");return;}
    String player=shortTap?"Shorts":"Reels";
    if(play){trace(player+" resume requested via "+r.target);owner=null;shortTap=false;touchPkg=Reels.IG;show(player+" • Play requested");return;}
    trace("Pause requested via "+r.target);pausedUI=playingUI=false;retryUntil=probeAt=0;
    owner=r;revision=r.revision;window=r.window;pausedAt=SystemClock.elapsedRealtime();
    show(player+" • Pause requested");return;
   }
   if(action==Gate.PAUSE)key(audio,KeyEvent.KEYCODE_MEDIA_PAUSE);
   if(action==Gate.PLAY){key(audio,KeyEvent.KEYCODE_MEDIA_PLAY);show("Play sent");return;}
   String detail=gate.confirmed?"Waiting to resume":gate.sent>=0?"Pause sent":gate.ignored?"Audio still playing • Check player":gate.armed?"Ready":"Face camera to arm";
   if(SystemClock.elapsedRealtime()<noticeUntil){show(notice);return;}
   show(route+" • "+state+" • "+detail+(optics.light.dim?" • Low light":"")+(perf.heat>=2?" • Reduced load":""));
  }catch(SecurityException e){finishWatch("Media control unavailable");}
 }
 void key(AudioManager a,int code){
  a.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,code));
  a.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,code));
 }
 public void onDestroy(){
  timer.removeCallbacks(poll);
  if(link!=null)link.close();
  if(power!=null)try{power.removeThermalStatusListener(thermal);}catch(IllegalArgumentException ignored){}
  release();
  closed=true;active=false;paused=false;running=null;Quick.refresh();Panel.sync(this);unregisterReceiver(lock);
  getSystemService(DisplayManager.class).unregisterDisplayListener(rotation);
  if(provider!=null)provider.unbindAll();
  if(iris!=null)iris.close();
  if(detector!=null)detector.close();
  super.onDestroy();
 }
}





















