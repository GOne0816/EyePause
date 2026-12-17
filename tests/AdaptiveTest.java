package local.eyepause;
import java.nio.ByteBuffer;
class AdaptiveTest{
 public static void main(String[] args){
  Adaptive a=new Adaptive();
  assert !a.thermal(0,1);
  assert a.interval(true,true,false,true,false)>Modes.spacing(true,true,false);
  assert !a.thermal(2,100);
  assert a.interval(false,true,false,false,false)>=275;
  assert a.thermal(3,1200);
  assert a.thermal(2,2000);
  assert a.thermal(2,31999);
  assert a.thermal(4,32000);
  assert a.thermal(0,33000);
  assert !a.thermal(0,63000);
  Adaptive.Light l=new Adaptive.Light();
  assert !l.sample(20,true)&&!l.sample(30,true);
  assert l.sample(60,true);
  assert l.sample(100,true)&&l.sample(140,true)&&l.sample(135,true);
  assert !l.sample(150,true);
  l.sample(12,true);l.sample(15,true);assert l.sample(10,true);
  assert !l.sample(8,false);
  ByteBuffer b=ByteBuffer.allocate(112*64);
  for(int y=0;y<64;y++)for(int x=0;x<48;x++)b.put(y*112+x*2,(byte)175);
  assert Adaptive.luminance(b,48,64,112,2)==175;
  System.out.println("PASS heat, cooldown restart, adaptive rate, dark and bright transitions, padded Y plane");
 }
}
