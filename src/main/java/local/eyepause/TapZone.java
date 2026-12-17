package local.eyepause;
final class TapZone {
 final int[] xs=new int[5],ys=new int[5];
 final boolean[] taken=new boolean[5];
 final int pad;
 TapZone(int left,int top,int width,int height){
  int[] xx={50,34,63,41,57}, yy={43,38,38,31,57};
  pad=Math.max(1,width/32);
  for(int i=0;i<xs.length;i++){
   xs[i]=left+width*xx[i]/100;ys[i]=top+height*yy[i]/100;
  }
 }
 void exclude(int l,int t,int r,int b){
  for(int i=0;i<xs.length;i++)if(xs[i]>=l-pad&&xs[i]<=r+pad&&ys[i]>=t-pad&&ys[i]<=b+pad)taken[i]=true;
 }
 int pick(boolean resume){
  for(int i=0;i<(resume?xs.length:1);i++)if(!taken[i])return i;
  return -1;
 }
}
