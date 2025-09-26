package info.etotyoma.experiencepercentage.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
	@Redirect(method = "renderExperienceLevel",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/DrawContext;getScaledWindowHeight()I"
			)
	)
	private int modifyExperienceLevelHeight(DrawContext context) {
		return context.getScaledWindowHeight() - 4;
	}

	@Inject(method = "renderExperienceLevel", at = @At("TAIL"))
	private void renderExperiencePercentage(DrawContext drawContext, RenderTickCounter tickCounter, CallbackInfo ci) {
		MinecraftClient client = MinecraftClient.getInstance();
        assert client.player != null;

		if (client.player.isSpectator() || client.player.isInCreativeMode() || client.player.getJumpingMount() != null) return;

        float experienceProgress = client.player.experienceProgress;
		int experiencePercentage = (int) (experienceProgress * 100);
		String percentageText = experiencePercentage + "%";

		TextRenderer textRenderer = client.textRenderer;

		MatrixStack matrices = drawContext.getMatrices();
		matrices.push();

		float scale = 0.5f;
		matrices.scale(scale, scale, 1.0f);

		int screenWidth = drawContext.getScaledWindowWidth();
		int screenHeight = drawContext.getScaledWindowHeight();
		int textWidth = textRenderer.getWidth(percentageText);

		int x = (int) ((screenWidth / scale - textWidth) / 2);
		int y = (int) ((screenHeight - 28) / scale);

		drawContext.drawTextWithShadow(textRenderer, percentageText, x, y, 0xFFFFFF);

		matrices.pop();
	}
}