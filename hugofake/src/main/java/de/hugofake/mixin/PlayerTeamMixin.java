package de.hugofake.mixin;

import de.hugofake.FakeConfig;
import de.hugofake.LineRewriter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerTeam.class)
public class PlayerTeamMixin {
    @Inject(method = "formatNameForTeam", at = @At("RETURN"), cancellable = true)
    private static void hugofake$rewrite(Team team, Component name,
                                         CallbackInfoReturnable<MutableComponent> cir) {
        if (!FakeConfig.enabled()) return;
        Component replaced = LineRewriter.rewrite(cir.getReturnValue());
        if (replaced != null) cir.setReturnValue(replaced.copy());
    }
}
