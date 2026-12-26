package ru.pit;
class DriveCheck {
 public static void main(String[] args){
  for(boolean sport:new boolean[]{false,true}){
   Drive d=new Drive();
   for(int i=0;i<300;i++){
    d.step(17,sport,true,true,false);
    if(i>22)assert d.pitch>40&&d.pitch<78;
   }
   assert d.gear==4;
   System.out.println("Sport="+sport+" angle="+d.pitch+" km/h="+d.speed*72);
   for(int i=0;i<10;i++)d.step(49,sport,true,true,false);
   assert d.pitch<10;
   for(int i=0;i<30;i++)d.step(0,sport,false,true,false);
   assert d.speed==0;
  }
 }
}
