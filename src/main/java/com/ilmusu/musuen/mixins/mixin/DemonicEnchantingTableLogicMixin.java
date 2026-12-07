package com.ilmusu.musuen.mixins.mixin;

import com.google.common.collect.Lists;
import com.ilmusu.musuen.client.particles.colored_enchant.ColoredGlyphParticleEffect;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.mixins.MixinSharedData;
import com.ilmusu.musuen.mixins.interfaces._IDemonicEnchantmentScreenHandler;
import com.ilmusu.musuen.mixins.interfaces._IModDamageSources;
import com.ilmusu.musuen.registries.ModConfigurations;
import com.ilmusu.musuen.registries.ModCriteria;
import com.ilmusu.musuen.registries.ModEnchantmentTags;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public abstract class DemonicEnchantingTableLogicMixin
{
    @Mixin(EnchantmentMenu.class)
    public abstract static class DemonicEnchantmentScreenHandler implements _IDemonicEnchantmentScreenHandler
    {
        @Shadow @Final private ContainerLevelAccess access;
        @Shadow @Final public int[] enchantClue;

        @Unique private static final int DEMONIC_ENCHANTING_ENTITY_RADIUS = 7;
        @Unique private final int[] demonicEnchantments = new int[3];

        @Override
        public boolean hasDemonicEnchantment(int slot)
        {
            return demonicEnchantments[slot] == 1;
        }

        @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("TAIL"))
        private void addDemonicEnchantmentProperty(int syncId, Inventory playerInventory, ContainerLevelAccess context, CallbackInfo ci)
        {
            // Adding properties to the screen handler so that this data is synced between client and server
            AccessorScreenHandler self = (AccessorScreenHandler)this;
            self.addPropertyAccess(DataSlot.shared(this.demonicEnchantments, 0));
            self.addPropertyAccess(DataSlot.shared(this.demonicEnchantments, 1));
            self.addPropertyAccess(DataSlot.shared(this.demonicEnchantments, 2));
        }

        @Inject(method = "lambda$slotsChanged$0", at = @At(value = "HEAD"))
        private void checkSkullsAroundEnchantingTable(ItemStack itemStack, Level world, BlockPos pos, CallbackInfo ci)
        {
            // Checking if there are all the skulls around
            MixinSharedData.skullsAroundEnchantingTable = 0;

            // Count the number of skulls around the enchanting table
            for(BlockPos offset : _IDemonicEnchantmentScreenHandler.SKULLS_OFFSETS)
                if(_IDemonicEnchantmentScreenHandler.isDemonicEnchantingBlock(world.getBlockState(pos.offset(offset))))
                    ++MixinSharedData.skullsAroundEnchantingTable;
        }

        @Inject(method = "getEnchantmentList", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;selectEnchantment(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;ILjava/util/stream/Stream;)Ljava/util/List;"
        ))
        private void storeGeneratingFromEnchantingTableFlag(RegistryAccess registries, ItemStack stack, int slot, int level, CallbackInfoReturnable<List<EnchantmentInstance>> cir)
        {
            MixinSharedData.isGeneratingFromEnchantingTable = true;
            MixinSharedData.enchantingTableRegistries = registries;
        }

        @Inject(method = "getEnchantmentList", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;selectEnchantment(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;ILjava/util/stream/Stream;)Ljava/util/List;",
                shift = At.Shift.AFTER
        ))
        private void removeGeneratingFromEnchantingTableFlag(RegistryAccess registries, ItemStack stack, int slot, int level, CallbackInfoReturnable<List<EnchantmentInstance>> cir)
        {
            MixinSharedData.isGeneratingFromEnchantingTable = false;
            MixinSharedData.enchantingTableRegistries = null;
        }

        @Inject(method = "lambda$slotsChanged$0", at = @At(
                value = "INVOKE",
                target = "Ljava/util/List;isEmpty()Z"
        ))
        private void modifyEnchantmentListForSlotDisplay(ItemStack itemStack, Level world, BlockPos pos, CallbackInfo ci,
                                                         @Local(ordinal = 1) int j, @Local List<EnchantmentInstance> list)
        {
            // Demonic enchanting should be enabled
            if(!ModConfigurations.isDemonicEnchantingEnabled())
                return;

            // It is possibile that no enchantments are generated for a level
            if(list.isEmpty())
            {
                this.demonicEnchantments[j] = 0;
                return;
            }

            // This is a fix which prevents using the @Redirect
            EnchantmentInstance entry = list.get(0);
            if(ModEnchantmentHelper.isDemonic(entry.enchantment()))
            {
                // Marking that the enchantment in that slot is demonic
                this.demonicEnchantments[j] = 1;
                // Leaving only that demonic enchantment so that it will be the one displayed
                list.clear();
                list.add(entry);
            }
            else
            {
                // Resetting the flag if there is not a demonic enchantment
                this.demonicEnchantments[j] = 0;
            }
        }

        @Inject(method = "clickMenuButton", cancellable = true, at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/inventory/ContainerLevelAccess;execute(Ljava/util/function/BiConsumer;)V"
        ))
        private void takeHealthFromNearbyEntities(Player player, int id, CallbackInfoReturnable<Boolean> cir)
        {
            // Demonic enchanting should be enabled
            if(!ModConfigurations.isDemonicEnchantingEnabled())
                return;

            this.access.execute((world, pos) ->
            {
                Holder<Enchantment> enchantment = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                    .asHolderIdMap().byId(this.enchantClue[id]);
                if(enchantment == null || !ModEnchantmentHelper.isDemonic(enchantment))
                    return;

                float healthToConsume = (id == 0 ? 10 : id == 1 ? 20 : 40) * 2;
                AABB box = new AABB(pos.above()).inflate(DEMONIC_ENCHANTING_ENTITY_RADIUS, 2, DEMONIC_ENCHANTING_ENTITY_RADIUS);

                // Consuming the health of non player entities
                List<LivingEntity> nearEntities = world.getEntitiesOfClass(LivingEntity.class, box);
                nearEntities.removeIf((entity) -> entity instanceof Player);
                healthToConsume = takeHealthFromEntitiesRandomly(world, nearEntities, healthToConsume);

                // Check before taking the life of players
                if(healthToConsume <= 0)
                {
                    ModCriteria.DEMONIC_ENCHANTMENT.trigger((ServerPlayer)player, enchantment);
                    return;
                }

                // Consuming the health of player entities
                List<Player> players = world.getEntitiesOfClass(Player.class, box);
                players.removeIf(Player::isCreative);
                healthToConsume = takeHealthFromEntitiesRandomly(world, players, healthToConsume);

                // Check after taking the life of players
                if(healthToConsume <= 0 || player.isCreative())
                {
                    ModCriteria.DEMONIC_ENCHANTMENT.trigger((ServerPlayer)player, enchantment);
                    return;
                }

                cir.setReturnValue(false);

            });
        }

        @Unique
        private static float takeHealthFromEntitiesRandomly(Level world, List<? extends LivingEntity> entities, float healthToConsume)
        {
            while(healthToConsume > 0 && !entities.isEmpty())
            {
                int index = world.getRandom().nextInt(entities.size());
                LivingEntity entity = entities.get(index);
                // Computing the health do remove
                float damage = Math.min(entity.getHealth(), healthToConsume);
                // Prevent non-attackable entities from blocking loop
                DamageSource source = ((_IModDamageSources)world.damageSources()).demonicEnchanting();
                if(!entity.hurtServer((ServerLevel)world, source, damage) || entity.isDeadOrDying())
                    entities.remove(index);
                // Removing the health and check for death
                // Updating the remaining health to consume
                healthToConsume -= damage;
            }

            return healthToConsume;
        }
    }


    @Mixin(EnchantmentHelper.class)
    public abstract static class FixEnchantmentGenerationList
    {
        @Unique private static int enchantingPower = 0;

        @Inject(method = "selectEnchantment", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getAvailableEnchantmentResults(ILnet/minecraft/world/item/ItemStack;Ljava/util/stream/Stream;)Ljava/util/List;"
        ))
        private static void storeEnchantingPower(RandomSource random, ItemStack stack, int level, Stream<Holder<Enchantment>> possibleEnchantments,
                                                 CallbackInfoReturnable<List<EnchantmentInstance>> cir)
        {
            // Storing the modified power level
            FixEnchantmentGenerationList.enchantingPower = level;
        }

        @ModifyReturnValue(method = "selectEnchantment", at = @At("RETURN"))
        private static List<EnchantmentInstance> fixEnchantmentListWithDemonicEnchantments(List<EnchantmentInstance> list,
            RandomSource random, ItemStack stack, int level, Stream<Holder<Enchantment>> possibleEnchantments)
        {
            // Getting and resetting the modified power level
            int power = FixEnchantmentGenerationList.enchantingPower;
            FixEnchantmentGenerationList.enchantingPower = 0;

            // Demonic enchanting should be enabled for demonic enchantments to be added manually
            if(!ModConfigurations.isDemonicEnchantingEnabled() || power <= 0)
                return list;

            // Check if a demonic enchantment can be added to the list
            RegistryAccess registries = MixinSharedData.enchantingTableRegistries;
            if(!MixinSharedData.isGeneratingFromEnchantingTable || registries == null || MixinSharedData.skullsAroundEnchantingTable < 3)
                return list;

            // There is a 1/10 chance of extracting a demonic enchantment
            float extracted = random.nextFloat();
            float additional = (MixinSharedData.skullsAroundEnchantingTable-3)*0.05F;
            if(extracted > 0.10F+additional)
                return list;

            // Adding only one demonic enchantment at the beginning of the list
            List<EnchantmentInstance> demonics = getPossibleDemonicEntries(registries, power, stack, list);
            WeightedRandom.getRandomItem(random, demonics, EnchantmentInstance::weight).ifPresent((entry -> list.add(0, entry)));
            return list;
        }

        // Copied and modified from the EnchantmentHelper
        @Unique
        private static List<EnchantmentInstance> getPossibleDemonicEntries(RegistryAccess registries, int power, ItemStack stack, List<EnchantmentInstance> generated)
        {
            ArrayList<EnchantmentInstance> list = Lists.newArrayList();
            boolean isBook = stack.is(Items.BOOK);

            Optional<HolderSet.Named<Enchantment>> demonics = registries.lookupOrThrow(Registries.ENCHANTMENT).get(ModEnchantmentTags.DEMONIC);
            if(demonics.isEmpty())
                return list;

            block0: for (Holder<Enchantment> demonic : demonics.get())
            {
                Enchantment enchantment = demonic.value();
                // The target must be acceptable or a book
                if(!enchantment.isPrimaryItem(stack) && !isBook)
                    continue;
                // The demonic enchantment must be compatible with the already generated enchantments
                if(generated.stream().anyMatch((entry -> !Enchantment.areCompatible(entry.enchantment(), demonic))))
                    continue;

                for (int i = enchantment.getMaxLevel(); i >= enchantment.getMinLevel(); --i)
                {
                    // Adding the enchantment at the max possible level given the power
                    if (power < enchantment.getMinCost(i) || power > enchantment.getMaxCost(i))
                        continue;

                    list.add(new EnchantmentInstance(demonic, i));
                    continue block0;
                }
            }
            return list;
        }
    }

    @Mixin(EnchantingTableBlock.class)
    public abstract static class ChangeEnchantingTableBehavior
    {
        @Inject(method = "isValidBookShelf", at = @At("HEAD"), cancellable = true)
        private static void fixBookshelvesAccessWithSkulls(Level world, BlockPos tablePos, BlockPos bookshelfOffset, CallbackInfoReturnable<Boolean> cir)
        {
            // This is a fix which prevents using the @Redirect
            BlockPos vanillaAirPos = tablePos.offset(bookshelfOffset.getX()/2, bookshelfOffset.getY(), bookshelfOffset.getZ()/2);
            if(_IDemonicEnchantmentScreenHandler.isDemonicEnchantingBlock(world.getBlockState(vanillaAirPos)))
                cir.setReturnValue(world.getBlockState(tablePos.offset(bookshelfOffset)).is(Blocks.BOOKSHELF));
        }

        @Inject(method = "animateTick", at = @At("TAIL"))
        private void addDemonicEnchantingGlyphParticles(BlockState state, Level world, BlockPos pos, RandomSource random, CallbackInfo ci)
        {
            // Demonic enchanting should be enabled for particles to spawn
            if(!ModConfigurations.isDemonicEnchantingEnabled())
                return;

            for(BlockPos offset : _IDemonicEnchantmentScreenHandler.SKULLS_OFFSETS)
            {
                if(random.nextInt(8) != 0 || !_IDemonicEnchantmentScreenHandler.isDemonicEnchantingBlock(world.getBlockState(pos.offset(offset))))
                    continue;

                Vec3 pos0 = new Vec3(pos.getX() + 0.5, (double)pos.getY() + 2.0, (double)pos.getZ() + 0.5);
                Vec3 vel = new Vec3(offset.getX()+random.nextFloat()-0.5, offset.getY()-random.nextFloat()-1.0, offset.getZ()+random.nextFloat()-0.5);
                ParticleOptions effect = new ColoredGlyphParticleEffect(new Color(107, 15, 15));
                world.addParticle(effect, pos0.x, pos0.y, pos0.z, vel.x, vel.y, vel.z);
            }
        }
    }
}
