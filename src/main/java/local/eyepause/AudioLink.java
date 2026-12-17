package local.eyepause;
import android.media.*;
import android.os.Handler;

final class AudioLink extends AudioDeviceCallback {
 private final AudioManager audio;
 private final Runnable changed;
 boolean connected,registered;
 AudioLink(AudioManager a,Runnable r){audio=a;changed=r;}
 static boolean connected(AudioManager a){
  for(AudioDeviceInfo d:a.getDevices(AudioManager.GET_DEVICES_OUTPUTS)){
   switch(d.getType()){
    case AudioDeviceInfo.TYPE_BLUETOOTH_A2DP:
    case AudioDeviceInfo.TYPE_BLE_HEADSET:
    case AudioDeviceInfo.TYPE_BLE_SPEAKER:
    case AudioDeviceInfo.TYPE_HEARING_AID:
     return true;
   }
  }
  return false;
 }
 void start(Handler handler){
  connected=connected(audio);
  audio.registerAudioDeviceCallback(this,handler);registered=true;
 }
 void update(){
  if(!registered)return;
  boolean value=connected(audio);
  if(value!=connected){connected=value;changed.run();}
 }
 public void onAudioDevicesAdded(AudioDeviceInfo[] devices){update();}
 public void onAudioDevicesRemoved(AudioDeviceInfo[] devices){update();}
 void close(){if(registered)audio.unregisterAudioDeviceCallback(this);registered=false;}
}
