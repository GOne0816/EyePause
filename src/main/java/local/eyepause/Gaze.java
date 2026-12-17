package local.eyepause;
import java.util.Arrays;

// Coordinates are projections on a line between the eye corners, in eye widths.
final class Gaze {
 static float[] project(float ax,float ay,float bx,float by,float ix,float iy){
  float dx=bx-ax,dy=by-ay,d=dx*dx+dy*dy;
  if(d<15*15)return null;
  float x=((ix-ax)*dx+(iy-ay)*dy)/d-.5f,y=((iy-ay)*dx-(ix-ax)*dy)/d;
  if(!Float.isFinite(x)||!Float.isFinite(y)||Math.abs(x)>.42||Math.abs(y)>.4)return null;
  return new float[]{x,y};
 }
 static float[] combine(float[] a,float[] b){
  if(a==null||b==null||Math.abs(a[0]-b[0])>.23||Math.abs(a[1]-b[1])>.13)return null;
  return new float[]{(a[0]+b[0])/2,(a[1]+b[1])/2};
 }
 static float median(float[] samples){
  float[] copy=samples.clone();Arrays.sort(copy);return copy[copy.length/2];
 }
 static float[] fit(float[][] targets){
  float x=targets[0][0],y=targets[0][1];
  float dx=Math.max(Math.abs(targets[1][0]-x),Math.abs(targets[2][0]-x));
  float dy=Math.max(Math.abs(targets[3][1]-y),Math.abs(targets[4][1]-y));
  if(dx>.23||dy>.21||Math.abs(x)>.22||Math.abs(y)>.25)return null;
  return new float[]{x,y,Math.max(.075f,dx*1.25f+.022f),Math.max(.086f,dy*1.25f+.027f)};
 }
 boolean away;
 int count;
 long last;
 void clear(){away=false;count=0;last=0;}
 boolean update(float[] sample,float[] profile,int sensitivity,long now){
  if(sample==null||profile==null){clear();return false;}
  if(now-last>950)clear();
  last=now;
  float limit=sensitivity==0?1.32f:sensitivity==2?.78f:1f;
  float score=Math.max(Math.abs(sample[0]-profile[0])/profile[2],Math.abs(sample[1]-profile[1])/profile[3]);
  if(away){if(score<limit*.86f){away=false;count=0;}}
  else if(score>limit){if(++count>=2)away=true;}
  else count=0;
  return away;
 }
}
