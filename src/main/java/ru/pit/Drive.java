package ru.pit;
final class Drive {
 static final int HOP=64;
 float speed,pitch,bank,rpm,steer,velocity;
 int gear=1;
 float turn(){return steer*Math.signum(speed)*Math.min(1,Math.abs(speed)*5)*(6-2*Math.abs(speed))*(pitch>30?.65f:1);}
 void reset(){speed=pitch=bank=steer=velocity=0;}
 void step(int k,boolean sport,boolean powered,boolean ground,boolean wet){
  boolean gas=(k&1)!=0, brake=(k&2)!=0,rear=(k&32)!=0,up=(k&16)!=0;
  float limit=sport?1.32f:1.04f;
  steer+=(((k&8)/8-(k&4)/4)-steer)*.24f;
  bank+=(-turn()*Math.min(5,Math.abs(speed)*8)-bank)*.2f;
  if(ground){
   if(rear||!powered)speed=Math.signum(speed)*Math.max(0,Math.abs(speed)-(rear?.043f:.065f));
   else if(brake)speed=speed>0?Math.max(0,speed-.065f):Math.max(-.15f,speed-.012f);
   else if(gas)speed=Math.min(limit,speed+(sport?.033f:.026f)*(1-.55f*speed/limit)*(pitch>35?.55f:1));
   else speed=Math.signum(speed)*Math.max(0,Math.abs(speed)-.012f);
   float goal=up&&speed>.12f&&!wet&&!rear&&!brake?(sport?56:62)+(gas?5:-7):0;
   velocity=velocity*.64f+(goal-pitch)*.066f;
  }else velocity=velocity*.83f+(rear||brake?-1.35f:up?.74f:-.28f);
  pitch=Math.clamp(pitch+velocity,ground?0:-60,88);
  float ratio=Math.abs(speed)/limit;
  if(gear<4&&ratio>gear*.25f)gear++;
  if(gear>1&&ratio<(gear-1)*.25f-.04f)gear--;
  rpm+=((.18f+.65f*ratio*4/gear+(gas?.14f:0))-rpm)*.24f;
 }
}
