package ru.pit;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.*;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.*;
import net.minecraft.sounds.SoundSource;
import java.util.*;

public class PitClient implements ClientModInitializer {
 static class Motor extends AbstractTickableSoundInstance {
  final Bike b;
  Motor(Bike bike){super(Pit.MOTOR,SoundSource.NEUTRAL,RandomSource.create());b=bike;looping=true;tick();}
  public void tick(){
   if(b.isRemoved()||b.val(Bike.RPM)==0||Minecraft.getInstance().level!=b.level()){stop();return;}
   x=b.getX();y=b.getY();z=b.getZ();
   pitch=.54f+b.val(Bike.RPM)*.013f+(b.sport()?.08f:0);volume=.19f+.0035f*b.val(Bike.RPM);
  }
 }
 KeyMapping key(String id,int code){return KeyBindingHelper.registerKeyBinding(new KeyMapping("key.orel_pit."+id,InputConstants.Type.KEYSYM,code,"category.orel_pit"));}
 final Map<Bike,Motor> sounds=new HashMap<>();
 int ticks,last; Bike current;float yaw;
 public void onInitializeClient(){
  EntityRendererRegistry.register(Pit.BIKE,BikeRenderer::new);
  var rear=key("rear",66);var hop=key("hop",71);
  ClientTickEvents.END_CLIENT_TICK.register(mc->{
   var p=mc.player;
   if(p==null||mc.level==null){current=null;sounds.clear();return;}
   if(++ticks%5==0){
    var manager=mc.getSoundManager();
    sounds.entrySet().removeIf(e->!manager.isActive(e.getValue()));
    for(var b:mc.level.getEntitiesOfClass(Bike.class,p.getBoundingBox().inflate(40)))
     if(b.val(Bike.RPM)>0&&!sounds.containsKey(b)){var m=new Motor(b);sounds.put(b,m);manager.play(m);}
   }
   if(!(p.getVehicle() instanceof Bike b)){current=null;return;}
   var o=mc.options;
   int bits=mc.screen!=null?0:(o.keyUp.isDown()?1:0)|(o.keyDown.isDown()?2:0)|(o.keyLeft.isDown()?4:0)|(o.keyRight.isDown()?8:0)|(o.keyJump.isDown()?16:0)|(rear.isDown()?32:0)|(hop.isDown()?64:0);
   if(current!=b||last!=bits||ticks%3==0)ClientPlayNetworking.send(new Pit.Keys(bits));
   if(current==b)p.setYRot(p.getYRot()+Mth.wrapDegrees(b.getYRot()-yaw));
   yaw=b.getYRot();current=b;last=bits;
   int time=b.val(Bike.STREAK);
   p.displayClientMessage(Component.literal((b.sport()?"§6Спорт 190":"§bСтант 140")+" §f"+Math.round(Math.abs(b.val(Bike.SPEED))*.72f)+" км/ч  A"+b.val(Bike.GEAR)+"  §eБак "+b.val(Bike.FUEL)+"%  §aРесурс "+b.val(Bike.HP)+"%"+(time>0?"  §dВилли "+time/10+"."+time%10+" с":"")),true);
  });
 }
}
