package local.eyepause;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.util.Size;
import android.view.*;
import android.widget.*;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;

public class Calibrate extends androidx.activity.ComponentActivity {
 static boolean visible;
 final float[][] positions={{.5f,.5f},{.09f,.5f},{.91f,.5f},{.5f,.13f},{.5f,.87f}};
 final float[][] points=new float[5][2];
 final float[] xx=new float[11],yy=new float[11];
 int step,count;
 long ready,last;
 SharedPreferences prefs;
 TextView title,info,done;
 FrameLayout field;
 View dot;
 Iris iris;
 final Optics optics=new Optics();
 final PowerManager.OnThermalStatusChangedListener heat=level->{
  if(!this.closed&&level>=PowerManager.THERMAL_STATUS_SEVERE)fail("Phone cooling down. Try again later.");
 };
 Artwork eye;
 float[] profile;
 Gaze gaze=new Gaze();
 ImageAnalysis analysis;
 ProcessCameraProvider provider;
 boolean closed;
 int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 TextView text(LinearLayout l,String s,int size,int color){
  TextView v=new TextView(this);v.setText(Words.tr(this,s));v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER);
  v.setPadding(dp(14),dp(7),dp(14),dp(7));l.addView(v,-1,-2);return v;
 }
 public void onCreate(Bundle b){
  super.onCreate(b);
  if(Watch.active||checkSelfPermission(android.Manifest.permission.CAMERA)!=0){finish();return;}
  prefs=getSharedPreferences("settings",0);
  if(Home.bg==0xfff1f5f7)getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setBackgroundColor(Home.bg);
  l.setOnApplyWindowInsetsListener((v,w)->{Insets i=w.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(i.left,i.top+dp(12),i.right,i.bottom+dp(12));return w;});
  title=text(l,"Preparing camera…",22,Home.fg);
  info=text(l,"Hold your head still and follow the mint dot with your eyes.",15,Home.sub);info.setMinLines(2);
  field=new FrameLayout(this);l.addView(field,new LinearLayout.LayoutParams(-1,0,1));
  dot=new View(this);GradientDrawable d=new GradientDrawable();d.setShape(GradientDrawable.OVAL);d.setColor(Home.mint);d.setStroke(dp(7),0xff205750);dot.setBackground(d);
  field.addView(dot,new FrameLayout.LayoutParams(dp(34),dp(34)));dot.setVisibility(View.INVISIBLE);
  eye=new Artwork(this,"hero");field.addView(eye,new FrameLayout.LayoutParams(-1,dp(160),Gravity.CENTER));eye.setVisibility(View.GONE);
  done=text(l,"Cancel",17,Home.mint);done.setMinHeight(dp(54));done.setOnClickListener(v->finish());
  setContentView(l);
  PowerManager power=getSystemService(PowerManager.class);
  if(power.getCurrentThermalStatus()>=PowerManager.THERMAL_STATUS_SEVERE){fail("Phone cooling down. Try again later.");return;}
  power.addThermalStatusListener(getMainExecutor(),heat);
  iris=new Iris(this);
  var future=ProcessCameraProvider.getInstance(this);
  future.addListener(()->{
   if(closed||isFinishing())return;
   try{
    provider=future.get();
    analysis=new ImageAnalysis.Builder().setTargetResolution(new Size(640,480)).setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build();
    analysis.setAnalyzer(getMainExecutor(),p->{
     long t=SystemClock.elapsedRealtime();
     if(closed||t-last<110||!visible){p.close();return;}
     last=t;
     optics.sample(p,t,prefs.getBoolean("light",true));
     iris.read(p,v->{if(!closed&&visible)sample(v);});
    });
    optics.attach(provider.bindToLifecycle(this,CameraSelector.DEFAULT_FRONT_CAMERA,analysis));
    field.post(this::target);
   }catch(Exception e){fail("Close other camera apps and retry.");}
  },getMainExecutor());
 }
 void fail(String message){
  title.setText(Words.tr(this,"Calibration stopped"));info.setText(Words.tr(this,message));done.setText(Words.tr(this,"Close"));
  dot.setVisibility(View.INVISIBLE);shutdown();
 }
 void target(){
  if(closed||step>=5)return;
  count=0;ready=SystemClock.elapsedRealtime()+850;
  dot.setX(field.getWidth()*positions[step][0]-dp(17));
  dot.setY(field.getHeight()*positions[step][1]-dp(17));
  dot.setVisibility(View.VISIBLE);dot.setScaleX(1);dot.setScaleY(1);
  title.setText(Words.tr(this,"Follow the dot  •  "+(step+1)+" / 5"));
 }
 void sample(float[] v){
  if(iris.failed){fail("Could not load the eye model. Head detection is still available.");return;}
  if(v==null){
   info.setText(Words.tr(this,"Face the camera in good light. Keep both eyes visible."));
   eye.closedEye=true;return;
  }
  if(step>=5){
   eye.closedEye=false;eye.dx=-(v[0]-profile[0])/profile[2];eye.dy=(v[1]-profile[1])/profile[3];
   boolean away=gaze.update(v,profile,prefs.getInt("sense",1),SystemClock.elapsedRealtime());
   info.setText(Words.tr(this,(away?"Looking away":"Facing screen")+"  •  Move your eyes to test.\nTap Done to close the camera."));
   return;
  }
  info.setText(Words.tr(this,"Keep your phone steady. Follow the dot with your eyes."));
  if(SystemClock.elapsedRealtime()<ready)return;
  xx[count]=v[0];yy[count]=v[1];count++;
  dot.setScaleX(1+count*.035f);dot.setScaleY(dot.getScaleX());
  if(count<xx.length)return;
  points[step][0]=Gaze.median(xx);points[step][1]=Gaze.median(yy);
  step++;
  if(step<5){target();return;}
  profile=Gaze.fit(points);
  if(profile==null){fail("Readings varied too much. Try again without moving your head.");return;}
  prefs.edit().putFloat("gx",profile[0]).putFloat("gy",profile[1]).putFloat("gw",profile[2]).putFloat("gh",profile[3]).putBoolean("calibrated",true).putBoolean("gaze",true).apply();
  title.setText(Words.tr(this,"Calibration saved"));done.setText(Words.tr(this,"Done"));dot.setVisibility(View.GONE);
  eye.active=true;eye.preview=true;eye.setVisibility(View.VISIBLE);eye.animateEye(true);
 }
 void shutdown(){
  if(closed)return;closed=true;
  if(eye!=null)eye.animateEye(false);
  if(iris!=null)getSystemService(PowerManager.class).removeThermalStatusListener(heat);
  optics.attach(null);
  if(analysis!=null){analysis.clearAnalyzer();if(provider!=null)provider.unbind(analysis);}
  if(iris!=null)iris.close();
 }
 protected void onResume(){super.onResume();visible=true;}
 protected void onPause(){visible=false;shutdown();super.onPause();if(!isFinishing())finish();}
 protected void onDestroy(){shutdown();super.onDestroy();}
}




