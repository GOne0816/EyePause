package local.eyepause;
import java.nio.ByteBuffer;

final class Adaptive {
 int heat;
 long coolSince=-1;
 boolean cooling;
 boolean thermal(int status,long now){
  heat=status;
  if(status>=3){cooling=true;coolSince=-1;}
  else if(cooling){
   if(coolSince<0)coolSince=now;
   if(now-coolSince>=30000)cooling=false;
  }
  return cooling;
 }
 int interval(boolean saver,boolean instant,boolean waiting,boolean steady,boolean absent){
  int ms=Modes.spacing(saver,instant,waiting);
  if(saver&&steady&&!waiting)ms=Math.max(ms,instant?195:325);
  if(saver&&waiting)ms=125;
  if(heat>=1)ms=Math.max(ms,waiting?140:instant?180:300);
  if(heat>=2)ms=Math.max(ms,waiting?200:instant?275:400);
  if(absent&&waiting)ms=Math.max(ms,300);
  return ms;
 }
 static int luminance(ByteBuffer plane,int w,int h,int row,int pixel){
  int sum=0,n=0;
  for(int y=h/4;y<h*3/4;y+=Math.max(1,h/28))
   for(int x=w/4;x<w*3/4;x+=Math.max(1,w/28)){
    int pos=plane.position()+y*row+x*pixel;
    if(pos<plane.limit()){sum+=plane.get(pos)&255;n++;}
   }
  return n==0?128:sum/n;
 }
 static final class Light {
  boolean dim;
  int consecutive;
  boolean sample(int y,boolean enabled){
   if(!enabled){dim=false;consecutive=0;return false;}
   if(dim?y>127:y<72)consecutive++;else consecutive=0;
   if(consecutive>=3){dim=!dim;consecutive=0;}
   return dim;
  }
 }
}
