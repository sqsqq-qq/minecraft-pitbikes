package ru.pit;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class BikeRenderer extends EntityRenderer<Bike>{
 static final ResourceLocation TEX=Pit.id("textures/item/white.png");
 static final ModelPart.Cube UNIT=new ModelPart.Cube(0,0,-8,-8,-8,16,16,16,0,0,0,false,64,64,java.util.EnumSet.allOf(net.minecraft.core.Direction.class));
 static final int K=0x141721,T=0x292c35,M=0x788494,L=0xdde8ee,R=0xff3535;
 PoseStack s;VertexConsumer v;int light,c;
 BikeRenderer(EntityRendererProvider.Context ctx){super(ctx);shadowRadius=.69f;}
 public ResourceLocation getTextureLocation(Bike b){return TEX;}
 void box(int color,double x,double y,double z,double w,double h,double l,double a){
  s.pushPose();s.translate(x,y,z);if(a!=0)s.mulPose(Axis.XP.rotationDegrees((float)a));
  s.scale((float)w,(float)h,(float)l);
  UNIT.compile(s.last(),v,light,OverlayTexture.NO_OVERLAY,0xff000000|color);s.popPose();
 }
 void wheel(float angle){
  s.pushPose();s.mulPose(Axis.XP.rotationDegrees(angle));
  for(int i=0;i<20;i++){
   s.mulPose(Axis.XP.rotationDegrees(18));
   box(K,0,.29,0,.155,.095,.102,0);
   box(T,(i%2==0?.02:-.02),.342,0,.144,.024,.062,0);
   box(i==0?L:c,0,.238,0,.126,.024,.079,0);
   if(i%2==0)box(M,0,.135,0,.024,.2,.018,12);
   box(M,.069,.094,0,.02,.025,.033,0);
  }
  box(T,0,0,0,.24,.093,.093,0);s.popPose();
 }
 public void render(Bike b,float yaw,float dt,PoseStack pose,MultiBufferSource buffers,int packed){
  s=pose;light=packed;v=buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));c=b.sport()?0xff5414:0x00d4be;
  float spin=Mth.lerp(dt,b.oldWheel,b.wheel);
  s.pushPose();s.mulPose(Axis.YP.rotationDegrees(-yaw));s.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(dt,b.oldBank,b.bank)));
  s.translate(0,.35,-.6);s.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(dt,b.oldAngle,b.angle)));
  wheel(spin);s.translate(0,0,.6);
  for(int side:new int[]{-1,1}){
   box(M,.126*side,.045,-.345,.052,.075,.59,-10);
   box(c,.115*side,.314,-.24,.037,.044,.69,31);
   box(c,.115*side,.27,.15,.046,.048,.61,-58);
   box(K,.205*side,.02,-.09,.16,.038,.075,0);
   box(c,.153*side,.506,.186,.06,.22,.35,17);
   box(L,.155*side,.444,-.298,.04,.176,.36,0);
   String digits=b.sport()?"190":"140";
   for(int n=0;n<3;n++){
    int bits=switch(digits.charAt(n)){case '1'->0b010110010010111;case '4'->0b101101111001001;case '9'->0b111101111001111;default->0b111101101101111;};
    for(int j=0;j<15;j++)if((bits&(16384>>j))!=0)box(K,.177*side,.495-j/3*.026,-.298+side*(n*4+j%3-5)*.026,.009,.027,.027,0);
   }
  }
  box(K,0,.14,0,.28,.234,.33,0);
  for(int i=0;i<5;i++)box(M,0,.231+i*.033,.07,.29,.017,.19,0);
  box(M,0,.112,-.04,.32,.13,.14,0);
  box(T,0,.109,-.04,.333,.089,.092,0);
  box(M,.152,.39,-.56,.116,.113,.43,18);
  box(K,.152,.462,-.764,.08,.08,.057,18);
  box(c,0,.576,-.567,.234,.055,.548,11);
  box(R,0,.589,-.815,.128,.045,.04,0);
  box(K,0,.389,.12,.296,.206,.386,0);
  box(T,0,.54,-.14,.292,.098,.725,5);
  box(K,0,.569,.132,.276,.109,.293,-22);
  s.pushPose();s.translate(0,0,.6);s.mulPose(Axis.YP.rotationDegrees(-b.val(Bike.STEER)));
  wheel(spin);
  for(int side:new int[]{-1,1}){
   box(L,.121*side,.218,-.069,.048,.48,.048,-18);
   box(0xe9a739,.121*side,.541,-.176,.068,.451,.068,-18);
   box(K,.321*side,.827,-.302,.18,.05,.058,0);
  }
  box(M,0,.827,-.302,.69,.038,.038,0);
  box(K,0,.767,-.263,.08,.166,.074,-30);
  box(c,0,.445,.023,.211,.054,.568,-6);
  box(T,0,.606,-.108,.286,.245,.097,-18);
  box(L,0,.611,-.053,.237,.106,.023,-18);
  box(c,0,.703,-.084,.294,.037,.065,-18);
  s.popPose();s.popPose();super.render(b,yaw,dt,pose,buffers,packed);
 }
}
