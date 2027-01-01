package foo.starred.athen.mixin.mixins.feature.general.armor;

import foo.starred.athen.api.item.ArmorMetadataFix;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerEquipment;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEquipment.class)
public abstract class PlayerEquipmentMixin {
    @Shadow
    @Final
    private Player player;

    @Shadow
    public abstract ItemStack get(EquipmentSlot slot);

    @Inject(method = "set", at = @At("HEAD"))
    private void athen$preserveArmorMetadata(EquipmentSlot slot, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        if (!slot.isArmor() || stack.isEmpty()) return;
        ArmorMetadataFix.preserve(this.player, this.get(slot), stack);
    }
}
