package ru.pit;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.sounds.SoundEvent;

public class Pit implements ModInitializer {
 static ResourceLocation id(String key){return ResourceLocation.fromNamespaceAndPath("orel_pit",key);}
 static final EntityType<Bike> BIKE=Registry.register(BuiltInRegistries.ENTITY_TYPE,id("bike"),EntityType.Builder.<Bike>of(Bike::new,MobCategory.MISC).sized(1.25f,1.25f).clientTrackingRange(9).updateInterval(1).build("orel_pit:bike"));
 static final SoundEvent MOTOR=Registry.register(BuiltInRegistries.SOUND_EVENT,id("motor"),SoundEvent.createVariableRangeEvent(id("motor")));
 static Item item(String key,Item it){return Registry.register(BuiltInRegistries.ITEM,id(key),it);}
 static final Item CAN=item("fuel",new Item(new Item.Properties())), KIT=item("repair",new Item(new Item.Properties())),
 STUNT=item("stunt",new Machine()),SPORT=item("sport",new Machine());
 static class Machine extends Item {
  Machine(){super(new Properties().stacksTo(1));}
  public InteractionResult useOn(UseOnContext ctx){
   var p=ctx.getPlayer();var w=ctx.getLevel(); var pos=ctx.getClickedPos().relative(ctx.getClickedFace());
   if(p==null||!p.mayBuild()||!w.mayInteract(p,pos))return InteractionResult.FAIL;
   var b=new Bike(BIKE,w);b.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,p.getYRot(),0);
   if(!w.noCollision(b))return InteractionResult.FAIL;
   if(!w.isClientSide){
    b.init(this==SPORT,ctx.getItemInHand());
    if(w.addFreshEntity(b)&&!p.getAbilities().instabuild)ctx.getItemInHand().shrink(1);
   }
   return InteractionResult.sidedSuccess(w.isClientSide);
  }
 }
 record Keys(int bits) implements CustomPacketPayload {
  static final Type<Keys> TYPE=new Type<>(id("keys"));
  public Type<Keys> type(){return TYPE;}
 }
 public void onInitialize(){
  PayloadTypeRegistry.playC2S().register(Keys.TYPE,StreamCodec.composite(ByteBufCodecs.VAR_INT,Keys::bits,Keys::new));
  ServerPlayNetworking.registerGlobalReceiver(Keys.TYPE,(msg,ctx)->{
   if(ctx.player().getVehicle() instanceof Bike b && b.getFirstPassenger()==ctx.player())b.input(msg.bits()&127);
  });
  ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(e->{e.accept(STUNT);e.accept(SPORT);e.accept(CAN);e.accept(KIT);});
 }
}

