package local.eyepause;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CaptureRequest;
import android.util.Range;
import androidx.camera.core.*;
import androidx.camera.camera2.interop.*;
import androidx.camera.lifecycle.ProcessCameraProvider;

final class Optics {
 final Adaptive.Light light=new Adaptive.Light();
 Camera camera;
 long sampled;
 int requested;
 boolean unsupported;
 static int target(ImageAnalysis.Builder builder,ProcessCameraProvider provider){
  try{
   for(CameraInfo info:CameraSelector.DEFAULT_FRONT_CAMERA.filter(provider.getAvailableCameraInfos())){
    Range<Integer>[] options=Camera2CameraInfo.from(info).getCameraCharacteristic(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES);
    if(options==null)return 0;
    Range<Integer> best=null;
    for(Range<Integer> r:options){
     if(r.getUpper()<15||r.getUpper()>24||r.getLower()<10)continue;
     if(best==null||r.getUpper()<best.getUpper()||(r.getUpper().equals(best.getUpper())&&r.getLower()<best.getLower()))best=r;
    }
    if(best!=null){
     new Camera2Interop.Extender<>(builder).setCaptureRequestOption(CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE,best);
     return best.getUpper();
    }
   }
  }catch(RuntimeException ignored){}
  return 0;
 }
 void attach(Camera c){
  camera=c;sampled=0;requested=0;unsupported=false;light.sample(128,false);
 }
 void sample(ImageProxy frame,long t,boolean enabled){
  if(camera==null||t-sampled<300)return;
  sampled=t;
  ImageProxy.PlaneProxy y=frame.getPlanes()[0];
  int value=Adaptive.luminance(y.getBuffer(),frame.getWidth(),frame.getHeight(),y.getRowStride(),y.getPixelStride());
  boolean before=light.dim;
  boolean dim=light.sample(value,enabled);
  if(before!=dim)if(BuildConfig.DEBUG)android.util.Log.i("EyePauseTest",dim?"Dim scene detected":"Normal exposure");
  if(unsupported)return;
  ExposureState state=camera.getCameraInfo().getExposureState();
  if(!state.isExposureCompensationSupported()){unsupported=true;return;}
  float ev=state.getExposureCompensationStep().floatValue();
  int target=dim&&ev>0?Math.min(state.getExposureCompensationRange().getUpper(),Math.round(.75f/ev)):0;
  if(requested==target)return;
  requested=target;
  try{camera.getCameraControl().setExposureCompensationIndex(target);}
  catch(IllegalArgumentException e){unsupported=true;}
 }
}

