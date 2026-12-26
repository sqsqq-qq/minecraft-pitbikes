package ru.pit;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.sounds.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class Bike extends Entity {
    private static EntityDataAccessor<Integer> field(){return SynchedEntityData.defineId(Bike.class,EntityDataSerializers.INT);}
    static final EntityDataAccessor<Integer> SPORT=field(),FUEL=field(),HP=field(),ANGLE=field(),BANK=field(),
        RPM=field(),SPEED=field(),GEAR=field(),STEER=field(),STREAK=field();
    final Drive drive=new Drive();
    private int keys,age,charge,wear,impactDelay,hopDelay,streak;
    private boolean hop;
    private int steps;
    private double tx,ty,tz;
    private float yaw;
    float wheel,oldWheel,angle,oldAngle,bank,oldBank;
    Bike(EntityType<? extends Bike> type,Level world){super(type,world);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        for(var f:java.util.List.of(SPORT,ANGLE,BANK,RPM,SPEED,STEER,STREAK))b.define(f,0);
        b.define(FUEL,100); b.define(HP,100); b.define(GEAR,1);
    }
    int val(EntityDataAccessor<Integer> f){return entityData.get(f);}
    boolean sport(){return val(SPORT)==1;}
    boolean running(){return isVehicle() && val(FUEL)>0 && val(HP)>0 && !isUnderWater();}
    void input(int bits){
        if((bits&Drive.HOP)!=0 && (keys&Drive.HOP)==0)hop=true;
        keys=bits; age=0;
    }
    void init(boolean sport,ItemStack stack){
        var tag=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        readAdditionalSaveData(tag);
        entityData.set(SPORT,sport?1:0);
    }
    @Override protected void addAdditionalSaveData(CompoundTag n){
        n.putBoolean("Sport",sport()); n.putInt("Tank",val(FUEL)); n.putInt("Condition",val(HP));
        n.putInt("Charge",charge); n.putInt("Wear",wear);
    }
    @Override protected void readAdditionalSaveData(CompoundTag n){
        entityData.set(SPORT,n.getBoolean("Sport")?1:0);
        entityData.set(FUEL,n.contains("Tank")?Mth.clamp(n.getInt("Tank"),0,100):100);
        entityData.set(HP,n.contains("Condition")?Mth.clamp(n.getInt("Condition"),0,100):100);
        charge=n.getInt("Charge");wear=n.getInt("Wear");
    }
    @Override public boolean isPickable(){return true;}
    @Override public boolean canBeCollidedWith(){return true;}
    @Override public float maxUpStep(){return 1.05f;}
    @Override protected boolean canAddPassenger(Entity e){return !isVehicle() && e instanceof Player;}
    @Override protected Vec3 getPassengerAttachmentPoint(Entity passenger,EntityDimensions dims,float scale){
        double a=Math.toRadians(level().isClientSide?angle:drive.pitch);
        double offset=-.6+.5*Math.cos(a)-.49*Math.sin(a);
        double h=.35+.5*Math.sin(a)+.49*Math.cos(a);
        return new Vec3(0,h,offset).yRot((float)-Math.toRadians(getYRot()));
    }
    @Override public InteractionResult interact(Player p,InteractionHand hand){
        ItemStack stack=p.getItemInHand(hand);
        if(p.isSpectator() || isVehicle() || !p.mayBuild() || !level().mayInteract(p,blockPosition()))
            return InteractionResult.PASS;
        if(level().isClientSide)return InteractionResult.SUCCESS;
        if(stack.is(Pit.CAN)||stack.is(Pit.KIT)){
            boolean fuel=stack.is(Pit.CAN);
            var stat=fuel?FUEL:HP;
            if(val(stat)<100){
                entityData.set(stat,Math.min(100,val(stat)+(fuel?100:50)));
                if(!p.getAbilities().instabuild)stack.shrink(1);
                playSound(fuel?SoundEvents.BUCKET_EMPTY:SoundEvents.ANVIL_USE,.6f,1.15f);
            }
            p.displayClientMessage(Component.literal("⛽ "+val(FUEL)+"%   |   Ресурс "+val(HP)+"%"),true);
        }else if(p.isShiftKeyDown() && stack.isEmpty() && Math.abs(drive.speed)<.04){
            ItemStack drop=new ItemStack(sport()?Pit.SPORT:Pit.STUNT);
            var n=new CompoundTag();addAdditionalSaveData(n);
            drop.set(DataComponents.CUSTOM_DATA,CustomData.of(n));
            p.getInventory().placeItemBackInInventory(drop);
            discard();
        }else if(!p.isShiftKeyDown()){
            if(val(HP)<=0 || val(FUEL)<=0){
                p.displayClientMessage(Component.literal(val(HP)<=0?"Нужен ремкомплект":"Нужна канистра"),true);
            }else{
                keys=0;hop=false;p.startRiding(this);
            }
        }
        return InteractionResult.CONSUME;
    }
    @Override public InteractionResult interactAt(Player p,Vec3 at,InteractionHand hand){
        if(p.isShiftKeyDown() && p.getItemInHand(hand).isEmpty())return interact(p,hand);
        return InteractionResult.PASS;
    }
    @Override public void lerpTo(double x,double y,double z,float rot,float pitch,int count){
        tx=x;ty=y;tz=z;yaw=rot;steps=3;
    }
    private void animate(){
        if(steps>0){
            setPos(getX()+(tx-getX())/steps,getY()+(ty-getY())/steps,getZ()+(tz-getZ())/steps);
            setYRot(getYRot()+Mth.wrapDegrees(yaw-getYRot())/steps--);
        }
        oldWheel=wheel;wheel+=val(SPEED)*.01f/.34f*57.29578f;
        oldAngle=angle;angle+=(val(ANGLE)*.1f-angle)*.48f;
        oldBank=bank;bank+=(val(BANK)*.1f-bank)*.45f;
    }
    @Override public void tick(){
        super.tick();
        if(level().isClientSide){animate();return;}
        if(++age>8 || !isVehicle()){keys=0;hop=false;}
        if(impactDelay>0)impactDelay--;
        if(hopDelay>0)hopDelay--;
        boolean power=running();
        boolean grounded=onGround();
        float vy=(float)getDeltaMovement().y;
        drive.step(power?keys:0,sport(),power,grounded,isInWater());
        if(hop && grounded && power && hopDelay==0){
            vy=.45f;hopDelay=18;
        }
        hop=false;
        if(isInWater()){drive.speed*=.85f;vy=vy*.7f-.02f;}
        else vy=Math.max(-2.8f,vy-.08f);
        setYRot(Mth.wrapDegrees(getYRot()+drive.turn()));
        Vec3 motion=new Vec3(0,vy,drive.speed).yRot((float)-Math.toRadians(getYRot()));
        setDeltaMovement(motion);
        move(MoverType.SELF,motion);
        if(verticalCollision)setDeltaMovement(motion.x,0,motion.z);
        boolean slam=horizontalCollision && Math.abs(drive.speed)>.53f;
        boolean badLanding=onGround() && !grounded && (vy< -1.05 || drive.pitch>78 || drive.pitch< -41);
        if(horizontalCollision)drive.speed*=.35f;
        if((slam||badLanding) && impactDelay==0){
            impactDelay=24;
            entityData.set(HP,Math.max(0,val(HP)-(badLanding?18:12)));
            playSound(SoundEvents.ANVIL_LAND,.45f,1.3f);
            drive.reset();ejectPassengers();keys=0;
        }
        if(power){
            charge+=Math.abs(drive.speed)>.02?5:1;
            if(charge>=1200){charge-=1200;entityData.set(FUEL,Math.max(0,val(FUEL)-1));}
            if(Math.abs(drive.speed)>.02 && ++wear>=720){wear=0;entityData.set(HP,Math.max(0,val(HP)-1));}
        }
        if(onGround() && drive.pitch>32 && drive.speed>.14f && power)streak++;
        else if(grounded || !power)streak=0;
        entityData.set(STREAK,streak/2);
        entityData.set(ANGLE,Math.round(drive.pitch*10));
        entityData.set(BANK,Math.round(drive.bank*10));
        entityData.set(STEER,Math.round(drive.steer*25));
        entityData.set(SPEED,Math.round(drive.speed*100));
        entityData.set(GEAR,drive.gear);
        entityData.set(RPM,power?Math.round(drive.rpm*100):0);
    }
}
