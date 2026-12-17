package local.eyepause;
class GazeTest {
 public static void main(String[] args){
  float[] z=Gaze.project(10,10,30,10,20,10);
  assert z[0]==0&&z[1]==0;
  assert Gaze.project(1,1,10,1,4,1)==null;
  assert Gaze.combine(z,new float[]{.38f,0})==null;
  assert Gaze.median(new float[]{.56f,.06f,.05f})==.06f;
  float[][] points={{0,0},{-.05f,0},{.05f,0},{0,-.05f},{0,.05f}};
  float[] profile=Gaze.fit(points);
  Gaze g=new Gaze();
  float[] edge={.05f,0}, side={.10f,0}, up={0,-.14f};
  assert !g.update(edge,profile,1,100);
  assert !g.update(side,profile,1,200);
  assert g.update(side,profile,1,300);
  assert !g.update(z,profile,1,400);
  assert !g.update(side,profile,0,500);
  assert !g.update(side,profile,0,600);
  assert !g.update(up,profile,1,700);
  assert g.update(up,profile,1,800);
  assert !g.update(null,profile,1,900);
  assert !g.update(new float[]{.07f,0},profile,2,1000);
  assert g.update(new float[]{.07f,0},profile,2,1100);
  points[1][0]=.34f;assert Gaze.fit(points)==null;
  System.out.println("PASS calibration, outliers, direction, sensitivity, return, missing eyes and noise");
 }
}
