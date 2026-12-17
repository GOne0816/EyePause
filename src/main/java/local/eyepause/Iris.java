package local.eyepause;
import android.content.*;
import android.graphics.*;
import androidx.camera.core.ImageProxy;
import com.google.mediapipe.framework.image.*;
import com.google.mediapipe.tasks.core.BaseOptions;
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker;
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark;
import java.util.*;
import java.util.concurrent.*;

final class Iris {
 private final Context app;
 private final ExecutorService worker=Executors.newSingleThreadExecutor();
 private FaceLandmarker model;
 private long timestamp;
 private volatile boolean closed;
 volatile boolean failed;
 Iris(Context c){app=c.getApplicationContext();}
 static float[] profile(SharedPreferences p){
  if(!p.getBoolean("calibrated",false))return null;
  return new float[]{p.getFloat("gx",0),p.getFloat("gy",0),p.getFloat("gw",.1f),p.getFloat("gh",.1f)};
 }
 void read(ImageProxy frame,java.util.function.Consumer<float[]> done){
  if(closed){frame.close();return;}
  worker.execute(()->{
   float[] out=null;
   try{if(!closed&&!failed)out=measure(frame);}
   catch(RuntimeException|LinkageError ex){failed=true;if(BuildConfig.DEBUG)android.util.Log.w("EyePauseTest","Iris unavailable: "+ex.getClass().getSimpleName());}
   finally{frame.close();}
   float[] value=out;
   if(!closed)app.getMainExecutor().execute(()->{if(!closed)done.accept(value);});
  });
 }
 private float[] eye(List<NormalizedLandmark> v,int a,int b,int i,int u,int l,int w,int h){
  NormalizedLandmark p=v.get(a),q=v.get(b),r=v.get(i);
  float width=(q.x()-p.x())*w;
  if(width<15 || (v.get(l).y()-v.get(u).y())*h<width*.105f)return null;
  return Gaze.project(p.x()*w,p.y()*h,q.x()*w,q.y()*h,r.x()*w,r.y()*h);
 }
 private float[] measure(ImageProxy frame){
  if(model==null){
   BaseOptions base=BaseOptions.builder().setModelAssetPath("face_landmarker.task").build();
   model=FaceLandmarker.createFromOptions(app,FaceLandmarker.FaceLandmarkerOptions.builder().setBaseOptions(base).setRunningMode(com.google.mediapipe.tasks.vision.core.RunningMode.VIDEO).setNumFaces(1).build());
   if(BuildConfig.DEBUG)android.util.Log.i("EyePauseTest","Iris model ready");
  }
  Bitmap raw=frame.toBitmap(),bmp=raw;
  int angle=frame.getImageInfo().getRotationDegrees();
  if(angle!=0){
   Matrix m=new Matrix();m.postRotate(angle);
   bmp=Bitmap.createBitmap(raw,0,0,raw.getWidth(),raw.getHeight(),m,false);
   if(raw!=bmp)raw.recycle();
  }
  int w=bmp.getWidth(),h=bmp.getHeight();
  MPImage image=new BitmapImageBuilder(bmp).build();
  try{
   timestamp=Math.max(timestamp+1,android.os.SystemClock.elapsedRealtime());
   List<List<NormalizedLandmark>> faces=model.detectForVideo(image,timestamp).faceLandmarks();
   if(faces.isEmpty()||faces.get(0).size()<478)return null;
   List<NormalizedLandmark> f=faces.get(0);
   return Gaze.combine(eye(f,33,133,468,159,145,w,h),eye(f,362,263,473,386,374,w,h));
  }finally{image.close();}
 }
 void close(){
  if(closed)return;
  closed=true;worker.execute(()->{if(model!=null)model.close();});worker.shutdown();
 }
}


