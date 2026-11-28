package io.github.mortuusars.fireflight.world.entity;

import io.github.mortuusars.fireflight.Config;
import io.github.mortuusars.fireflight.Fireflight;
import io.github.mortuusars.fireflight.torch_shooting.TorchType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.naming.OperationNotSupportedException;

public class CupricTorch extends Torch {
    public CupricTorch(EntityType<? extends Torch> entityType, Level level) {
        super(entityType, level);
    }

    public CupricTorch(Level level, LivingEntity shooter, ItemStack pickupStack) {
        super(Fireflight.EntityTypes.CUPRIC_TORCH.get(), level, shooter, pickupStack);
    }

    public CupricTorch(Level level, double x, double y, double z, ItemStack pickupStack) {
        super(Fireflight.EntityTypes.CUPRIC_TORCH.get(), level, x, y, z, pickupStack);
    }

    public TorchType getTorchType() {
        return TorchType.CUPRIC_TORCH;
    }

    @Override
    protected void doPostHurtEffects(@NotNull LivingEntity targetEntity) {
        int ticks = Config.Server.COPPER_TORCH_POISON_EFFECT_DURATION.get();
        if (ticks > 0) {
            MobEffectInstance mobeffectinstance = new MobEffectInstance(MobEffects.POISON, ticks, 0);
            targetEntity.addEffect(mobeffectinstance, getEffectSource());
        }
    }

    protected BlockState getDefaultTorchBlockStateForFacing(Direction facing) throws OperationNotSupportedException {
        if (facing == Direction.DOWN) {
            throw new OperationNotSupportedException("Ceiling torches are not supported.");
        }

        if (facing == Direction.UP) {
            Block torch = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("caverns_and_chasms:cupric_torch"));
            return torch.defaultBlockState();
        } else {
            Block torch = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("caverns_and_chasms:cupric_wall_torch"));
            return torch.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
        }
    }

    protected void spawnOnTickParticles(Level level) {
        if (isInWater()) {
            return;
        }

        if (inGround && random.nextInt(4) != 0) {
            return;
        }

        if (level.getRandom().nextInt(2) == 0) {
            ParticleType<?> particle = BuiltInRegistries.PARTICLE_TYPE.get(ResourceLocation.parse("caverns_and_chasms:cupric_fire_flame"));
            if(particle instanceof SimpleParticleType simpleParticle)
                level.addAlwaysVisibleParticle(simpleParticle, true,
                    getX(), getY(), getZ(), 0.0D, 0.01D, 0.0D);
        }

        if (level.getRandom().nextInt(3) == 0) {
            level.addAlwaysVisibleParticle(ParticleTypes.SMOKE, true,
                  getX(), getY(), getZ(), 0.0D, 0.03D, 0.0D);
        }
    }

    protected void spawnOnBlockHitParticles(Level level, @NotNull BlockHitResult blockHitResult) {
        ParticleType<?> particle = BuiltInRegistries.PARTICLE_TYPE.get(ResourceLocation.parse("caverns_and_chasms:cupric_fire_flame"));
        if(!(particle instanceof SimpleParticleType simpleParticle)) return;

        Direction impactFace = blockHitResult.getDirection();
        BlockPos blockPos = blockHitResult.getBlockPos().relative(impactFace);

        boolean isInWater = isInWater() || level.getBlockState(blockPos).is(Blocks.WATER);
        if (isInWater) {
            return;
        }

        Vec3i impactFaceNormal = impactFace.getOpposite().getNormal();
        Vec3 faceOffset = new Vec3(impactFaceNormal.getX() / 3D, impactFaceNormal.getY() / 3D, impactFaceNormal.getZ() / 3D);
        Vec3 pos = new Vec3(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5).add(faceOffset);

        int particles = torchWasPlaced ? 10 : 5;

        for (int i = 0; i < particles; i++) {
            double xo = impactFaceNormal.getX() * 0.15D + (level.random.nextDouble() * 0.2 - 0.1);
            double yo = impactFaceNormal.getY() * 0.15D + (level.random.nextDouble() * 0.2 - 0.1);
            double zo = impactFaceNormal.getZ() * 0.15D + (level.random.nextDouble() * 0.2 - 0.1);

            level.addAlwaysVisibleParticle(simpleParticle, true,
                    pos.x, pos.y, pos.z, xo * -1, yo * -1, zo * -1);
        }
    }

    protected void spawnServerOnEntityHitParticles(ServerLevel level, EntityHitResult entityHitResult) {
        ParticleType<?> particle = BuiltInRegistries.PARTICLE_TYPE.get(ResourceLocation.parse("caverns_and_chasms:cupric_fire_flame"));
        if(!(particle instanceof SimpleParticleType simpleParticle)) return;

        Entity entity = entityHitResult.getEntity();
        for (int i = 0; i < 8; i++) {
            double x = random.nextDouble() * 0.2;
            double y = random.nextDouble() * 0.2;
            double z = random.nextDouble() * 0.2;

            level.sendParticles(simpleParticle, entity.getX(), position().y, entity.getZ(), 1, x, y, z, 0);
        }
    }
}