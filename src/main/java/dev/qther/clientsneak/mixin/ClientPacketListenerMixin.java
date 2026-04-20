package dev.qther.clientsneak.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @WrapOperation(method = "handleSetEntityData", at = @At(target = "Lnet/minecraft/network/syncher/SynchedEntityData;assignValues(Ljava/util/List;)V", value = "INVOKE"))
    public void ignorePoseUpdate(SynchedEntityData instance, List<SynchedEntityData.DataValue<?>> entries, Operation<Void> original, @Local(name = "entity") Entity entity) {
        if (entity == Minecraft.getInstance().player) {
            var iter = entries.listIterator();
            while (iter.hasNext()) {
                if (iter.next().serializer() == EntityDataSerializers.POSE) {
                    iter.remove();
                    break;
                }
            }
        }

        original.call(instance, entries);
    }
}
