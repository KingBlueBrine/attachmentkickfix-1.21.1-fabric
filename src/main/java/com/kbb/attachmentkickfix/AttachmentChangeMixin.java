package com.kbb.attachmentkickfix;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.World;

@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.attachment.sync.AttachmentChange")
public class AttachmentChangeMixin {
    public static final Logger LOGGER = LoggerFactory.getLogger("attachment-kick-fix");

    /**
     * Injects a <tt>callbackInfo.cancel();</tt> to cancel the <tt>tryApply</tt> method just before 
     * <tt>final MutableText errorMessageText = Text.empty();</tt> is invoked at line 150 in AttachmentChange.java 
     * to prevent the client being kicked when there's an attachment change for a <i>null</i> target.
     * 
     * @see <a href="https://github.com/FabricMC/fabric-api/blob/1.21.1/fabric-data-attachment-api-v1/src/main/java/net/fabricmc/fabric/impl/attachment/sync/AttachmentChange.java">AttachmentChange.java on Github</a>
     */
    @Inject(method = "tryApply", at = @At(value = "INVOKE", target = "Lnet/minecraft/text/Text;empty()Lnet/minecraft/text/MutableText;"), cancellable = true)
    private void injected(World unused, CallbackInfo callbackInfo) {
        // If Fabric reaches this point and the target is missing,
        // it will throw and disconnect the player.
        // Cancelling here safely skips this attachment.

        LOGGER.warn("attachment-kick-fix: Just recieved request to kick client for unknown target; request cancelled.");
        
        callbackInfo.cancel();
    }
}







