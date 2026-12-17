package local.eyepause;
final class Gate {
 static final int NONE=0, PAUSE=1, PLAY=2;
 long here=-1,away=-1,sent=-1,last=-1;
 boolean requireGaze;
 boolean canResume(boolean measured,int outsideSamples){
  return !confirmed || (outsideSamples==0 && (!requireGaze || measured));
 }
 boolean armed,confirmed,ignored,allow;
 void reset(){here=away=sent=last=-1;requireGaze=armed=confirmed=ignored=allow=false;}
 boolean monitor(long t,boolean playing,boolean resume){return monitor(t,playing,resume,15);}
 boolean monitor(long t,boolean playing,boolean resume,int seconds){
  if(sent>=0){
   if(!resume)allow=false;
   if(playing&&confirmed)reset();
   else if(playing&&t-sent>=1800){reset();ignored=true;}
   else if(!playing){
    if(!allow||t-sent>=Rules.seconds(seconds)*1000L||(!confirmed&&t-sent>=1800))reset();
    else confirmed=true;
   }
  }
  if(!playing&&sent<0)reset();
  return playing||confirmed;
 }
 int frame(long t,boolean facing,boolean eyesClosed,int delay,boolean resume){
  if(last>=0&&t-last>1000){armed=false;here=away=-1;}
  last=t;
  if(sent>=0&&!confirmed)return NONE;
  if(facing){
   away=-1;
   if(here<0)here=t;
   if(confirmed){reset();return PLAY;}
   if(!confirmed&&t-here>=400){armed=true;ignored=false;}
  }else{
   here=-1;
   if(away<0)away=t;
   long threshold=delay*1000L;
   if(eyesClosed)threshold=Math.max(350,threshold);
   if(armed&&t-away>=threshold){
    reset();sent=t;allow=resume;return PAUSE;
   }
  }
  return NONE;
 }
}



