package local.eyepause;
import android.content.Context;
import android.graphics.*;
import android.view.View;

final class Artwork extends View {
 final String kind;
 final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 boolean active,preview,closedEye;
 long lastPaint;
 float phase,dx,dy,px,py;
 android.animation.ValueAnimator motion;
 void animateEye(boolean run){
  if(motion!=null){motion.cancel();motion=null;}
  if(!run)return;
  motion=android.animation.ValueAnimator.ofFloat(0,1);
  motion.setDuration(5000);motion.setRepeatCount(-1);
  motion.setInterpolator(new android.view.animation.LinearInterpolator());
  motion.addUpdateListener(a->{
   long now=android.os.SystemClock.uptimeMillis();
   if(now-lastPaint<40||!isShown())return;
   lastPaint=now;
   phase=(Float)a.getAnimatedValue();
   float x=preview?dx:Watch.eyeX,y=preview?dy:Watch.eyeY;
   if(!preview&&Watch.visual==3&&Math.abs(x)<.1f)x=1;
   px+=.22f*(Math.max(-1,Math.min(1,x))-px);
   py+=.22f*(Math.max(-1,Math.min(1,y))-py);
   invalidate();
  });
  motion.start();
 }
 protected void onDetachedFromWindow(){animateEye(false);super.onDetachedFromWindow();}
 Artwork(Context c,String k){super(c);kind=k;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 void ink(int color,float w){
  p.setShader(null);p.setColor(color);p.setStrokeWidth(w);p.setStrokeCap(Paint.Cap.ROUND);
  p.setStyle(w>0?Paint.Style.STROKE:Paint.Style.FILL);
 }
 void line(Canvas c,float x,float y,float u,float v){c.drawLine(x,y,u,v,p);}
 void eye(Canvas c,int col){
  Path path=new Path();path.moveTo(-11,0);path.cubicTo(-5,-10,5,-10,11,0);path.cubicTo(5,10,-5,10,-11,0);
  ink(col,1.65f);c.drawPath(path,p);
  if(kind.equals("hero"))c.translate(px*3.5f,py*1.7f);
  ink(col,1.85f);line(c,-1.65f,-2,-1.65f,2);line(c,1.65f,-2,1.65f,2);
 }
 void hero(Canvas c){
  float s=getHeight()/124f;
  c.scale(s,s);
  int state=preview?(closedEye?2:1):Watch.visual;
  int mint=state==3?0xffffb590:active?0xff78ffcd:0xff73ead8;
  if(Home.bg==0xfff1f5f7)mint=state==3?0xffad4719:0xff007368;
  ink(mint,0);
  p.setShader(new RadialGradient(0,0,94,new int[]{active?0x5021f6ad:0x4634bfb7,0x151caaa9,0x001caaa9},null,Shader.TileMode.CLAMP));
  c.drawCircle(0,0,94,p);
  for(int side:new int[]{-1,1})for(int i=0;i<28;i++){
   float x=side*(65+i*4.2f);
   float a=(float)(2+Math.abs(Math.cos(i*.55))*(14+9*Math.cos(i*.39))*(1-i/28f));
   ink(mint,1.45f);p.setAlpha(137-i*4);line(c,x,-a,x,a);
  }
  ink(0x2c70ead9,1);c.drawCircle(0,0,48,p);
  for(int i=0;i<72;i++){
   ink(i%3==0?0xa673e6d3:0x486edcd0,1.25f);
   line(c,0,-54,0,i%3==0?-59:-56);c.rotate(5);
  }
  c.save();c.rotate(phase*360);ink(mint,2);c.drawArc(-48,-48,48,48,204,54,false,p);c.drawArc(-48,-48,48,48,24,54,false,p);
  c.restore();ink(Home.bg==0xfff1f5f7?0xffe7fffe:0xff112e31,0);c.drawCircle(0,0,40,p);
  ink(0x8049c8b2,1);c.drawCircle(0,0,40,p);
  float lid=preview?(closedEye?.12f:1f):Watch.blink?.12f:state!=0?1:1-.86f*Math.max(0,1-Math.abs(phase-.78f)/.024f);
  c.scale(2.25f,2.25f*lid);eye(c,mint);
 }
 protected void onDraw(Canvas c){
  c.translate(getWidth()/2f,getHeight()/2f);
  if(kind.equals("hero")){hero(c);return;}
  float s=Math.min(getWidth(),getHeight())/24f;c.scale(s,s);
  int col=Home.mint;ink(col,1.8f);
  switch(kind){
   case "logo":eye(c,col);break;
   case "settings":
    ink(Home.fg,1.7f);
    for(int y=-6;y<=6;y+=6){int x=y==0?-4:4;line(c,-9,y,x-3,y);line(c,x+3,y,9,y);c.drawCircle(x,y,2.3f,p);}break;
   case "mode":
    c.drawRoundRect(-9,-8,6,4,2,2,p);line(c,-4,8,9,8);line(c,9,8,9,-2);break;
   case "time":c.drawCircle(0,1,8,p);line(c,-2,-10,2,-10);line(c,0,1,3,-3);break;
   case "resume":
    ink(Home.bg==0xfff1f5f7?0xff6749a4:0xffb7acff,1.8f);c.drawArc(-9,-9,9,9,220,292,false,p);
    line(c,-7,-6,-7,-10);line(c,-7,-6,-3,-6);
    ink(Home.bg==0xfff1f5f7?0xff6749a4:0xffb7acff,0);Path t=new Path();t.moveTo(-2.5f,-4);t.lineTo(4,0);t.lineTo(-2.5f,4);t.close();c.drawPath(t,p);break;
   case "battery":
    ink(Home.bg==0xfff1f5f7?0xff34754a:0xffa3df9b,1.8f);c.drawRoundRect(-10,-6,8,6,2,2,p);line(c,11,-2,11,2);
    line(c,0,-3,-3,1);line(c,-3,1,1,1);line(c,1,1,-1,3);break;
   case "arrow":ink(Home.sub,2);line(c,-2,-5,3,0);line(c,3,0,-2,5);break;
  }
 }
}




