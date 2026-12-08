package com.cyao.animatedlogo.mixin;

import com.cyao.animatedlogo.AnimatedLogo;
import com.cyao.animatedlogo.config.AnimatedLogoConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import net.minecraft.sounds.SoundSource;
import java.io.BufferedInputStream;
import java.io.InputStream;

//? neoforge && <=26.1.1 {
/*import net.neoforged.neoforge.client.loading.NeoForgeLoadingOverlay;

import net.neoforged.fml.earlydisplay.DisplayWindow;
import net.neoforged.fml.loading.progress.ProgressMeter;
*///? }

//? neoforge
//import com.llamalad7.mixinextras.sugar.Local;

//? forge && >=1.20.1 {
/*import net.minecraftforge.client.loading.ForgeLoadingOverlay;
import net.minecraftforge.fml.earlydisplay.DisplayWindow;
import net.minecraftforge.fml.loading.progress.ProgressMeter;
*///? }

//? neoforge || forge {
/*import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
*///? }

//? >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
//? }

//? >=1.20 && <26.1 {
/*//? 1.20 || 1.20.1 || 1.21
//import net.minecraft.util.FastColor.ARGB;
//? 1.21.2
//import net.minecraft.util.ARGB;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
*///? }

//? <1.20 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.Util;

import static net.minecraft.client.gui.GuiComponent.blit;
*///? }

//? fabric || >=26.1.2
@Mixin(LoadingOverlay.class)
//? neoforge && <=26.1.1
//@Mixin(NeoForgeLoadingOverlay.class)
//? forge && >=1.20.1
//@Mixin(ForgeLoadingOverlay.class)
//? forge && <= 1.20
//@Mixin(LoadingOverlay.class)
public class SplashOverlayMixin {
    @Shadow
    @Final
    private ReloadInstance reload;


	//? fabric || (forge && <=1.20) || (neoforge && >=26.1.2){
	@Shadow
	private long fadeInStart;
	@Shadow
	private long fadeOutStart;
	@Shadow
	private boolean fadeIn;
	//? }

	//? (neoforge && <=26.1.1) || (forge && >=1.20.1) {
	/*@Final
	@Shadow
	//? forge
	//private ProgressMeter progress;
	//? neoforge
	private ProgressMeter progressMeter;
	//? < 26.1
	//@Final @Shadow private Consumer<Optional<Throwable>> onFinish;
	//? < 26.1
	//@Shadow private long fadeOutStart;
	@Final
	@Shadow
	private DisplayWindow displayWindow;
	*///? }

    @Unique
    private Identifier[] frames;
    @Unique
    private boolean inited = false;
    @Unique
    private static final int FRAMES = 12;
    @Unique
    private static final int IMAGE_PER_FRAME = 4;
    @Unique
    private static final int FRAMES_PER_FRAME = 2;
    @Unique
    private static final int TOTAL_STEPS = FRAMES * IMAGE_PER_FRAME * FRAMES_PER_FRAME;
    /** Duration of one animation step at 100% speed, one step per frame at 60 FPS. */
    @Unique
    private static final float STEP_MILLIS = 1000.0F / 60.0F;
    /** Animation step at which the "studios" text appears. */
    @Unique
    private static final float STUDIOS_START_STEP = TOTAL_STEPS * 0.8F;
    /** Time it takes the "studios" text to fade in. */
    @Unique
    private static final float STUDIOS_FADE_MILLIS = 100.0F;
    @Unique
    private boolean animDone = false;
    /** {@link Util#getMillis()} when the animation started playing. */
    @Unique
    private long startTime;
    /** {@link Util#getMillis()} of the previous rendered frame. */
    @Unique
    private long lastFrameTime;
    /** Current position in the animation, in steps. */
    @Unique
    private float animPos = 0.0F;
    /** Number of frame textures that have been loaded. */
    @Unique
    private int preloadedFrames = 0;
    @Unique
    private boolean animStarted = false;
    @Unique
    private boolean playSound = false;
    /** {@link Util#getMillis()} when the "studios" text started fading in, -1 if not yet shown. */
    @Unique
    private long studiosStart = -1L;

	//? fabric || (neoforge && >=1.21.6) || (forge && <=1.20) {
	@ModifyArg(
			//? >= 26.1
			method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
			//? 1.19 || 1.20 || 1.21 || 1.21.2
			//method = "render",
			//? >= 26.1 && < 26.3
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V", ordinal = 0),
			//? >= 26.3
			//at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V", ordinal = 0),
			//? 1.21.2
			//at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Ljava/util/function/Function;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V", ordinal = 0),
			//? 1.20 || 1.21
			//at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/Identifier;IIIIFFIIII)V", ordinal = 0),
			//? 1.19
			//at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/LoadingOverlay;blit(Lcom/mojang/blaze3d/vertex/PoseStack;IIIIFFIIII)V"),
			//? >= 1.21.2
			index = 6
			//? 1.19 || 1.20 || 1.21
			//index = 3
    )
    private int removeText1(int i) {
        return 0;
    }
	//? }

	//? fabric || (neoforge && >=26.1.2) || (forge && <=1.20) {
    @ModifyArg(
			//? >= 26.1
			method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
			//? 1.19 || 1.20 || 1.21 || 1.21.2
			//method = "render",
			//? >= 26.1 && < 26.3
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V", ordinal = 1),
			//? >= 26.3
			//at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V", ordinal = 1),
			//? 1.21.2
			//at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Ljava/util/function/Function;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V", ordinal = 1),
			//? 1.20 || 1.21
			//at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/Identifier;IIIIFFIIII)V", ordinal = 1),
			//? 1.19
			//at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/LoadingOverlay;blit(Lcom/mojang/blaze3d/vertex/PoseStack;IIIIFFIIII)V"),
			//? >= 1.21.2
			index = 6
			//? 1.19 || 1.20 || 1.21
			//index = 3
    )
    private int removeText2(int u) {
        return 0;
    }
    //? }

	@Unique
	private static int animated_logo$replaceAlpha(int color, int alpha) {
		return color & 16777215 | alpha << 24;
	}

    @Inject(
			//? >= 26.1
			method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
			//? 1.19 || 1.20 || 1.21 || 1.21.2
			//method = "render",
			//? 1.20.1 && forge
			//method = "Lnet/minecraftforge/client/loading/ForgeLoadingOverlay;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
			//? ((1.21 || 1.21.2) && neoforge) || (1.20.1 && forge)
			//cancellable = true,
			//? >= 26.1 && < 26.3
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V", ordinal = 0)
			//? >= 26.3
			//at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V", ordinal = 0)
			//? 1.21.2 && fabric
			//at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Ljava/util/function/Function;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V", ordinal = 0)
			//? 1.21.2 && neoforge
			//at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderColor(FFFF)V", ordinal = 0)
			//? (1.20 || 1.21) && fabric
			//at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/Identifier;IIIIFFIIII)V", ordinal = 0, shift = At.Shift.AFTER)
			//? 1.21 && neoforge
			//at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;enableBlend()V", ordinal = 0)
			//? 1.20.1 && forge
			//at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;enableBlend()V", ordinal = 0)
			//? 1.20 && forge
			//at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/Identifier;IIIIFFIIII)V", ordinal = 0)
			//? 1.19
			//at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/LoadingOverlay;blit(Lcom/mojang/blaze3d/vertex/PoseStack;IIIIFFIIII)V")
    )
	//? >=26.1
	private void onAfterRenderLogo(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci/*? neoforge && <=26.1.1 { *//*, @Local(name = "fade") float logoAlpha*//*? } */)
	//? >=1.20 && <26.1
    //private void onAfterRenderLogo(GuiGraphics graphics, int mouseX, int mouseY, float a, CallbackInfo ci/*? neoforge { *//*, @Local(name = "fade") float logoAlpha*//*? } */)
	//? <1.20
	//private void onAfterRenderLogo(PoseStack poseStack, int mouseX, int mouseY, float a, CallbackInfo ci)
	{
		//? ((1.21 || 1.21.2) && neoforge) || (1.20.1 && forge) {
		/*// The early loading screen is rendered right before this and leaves the viewport at its own smaller size, which
		// would squeeze the logo into the bottom left corner. The rest of the overlay's rendering is cancelled, so fix it here.
		RenderSystem.viewport(0, 0, Minecraft.getInstance().getWindow().getWidth(), Minecraft.getInstance().getWindow().getHeight());
		*///? }
		//? >=1.20 {
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		//? } else {
		/*int width = Minecraft.getInstance().getWindow().getGuiScaledWidth();
		int height = Minecraft.getInstance().getWindow().getGuiScaledHeight();
		*///? }

		int contentX = (int) (width * 0.5F);
		int logoY = (int) (height * 0.5F);
		double logoHeight = Math.min(width * 0.75F, height) * 0.25F;
		int logoHeightHalf = (int) (logoHeight * 0.5F);
		double logoWidth = logoHeight * (double)4.0F;
		int logoWidthHalf = (int)(logoWidth * (double)0.5F);

		//? fabric || (forge && <=1.20) || (neoforge && >=26.1.2) {
		long now = Util.getMillis();
		if (this.fadeIn && this.fadeInStart == -1L) {
			this.fadeInStart = now;
		}

		float logoAlpha;
		float fadeOutAnim = this.fadeOutStart > -1L ? (float)(now - this.fadeOutStart) / 1000.0F : -1.0F;
		float fadeInAnim = this.fadeInStart > -1L ? (float)(now - this.fadeInStart) / 500.0F : -1.0F;
		if (fadeOutAnim >= 1.0F) {
			logoAlpha = 1.0F - Mth.clamp(fadeOutAnim - 1.0F, 0.0F, 1.0F);
		} else if (this.fadeIn) {
			logoAlpha = Mth.clamp(fadeInAnim, 0.0F, 1.0F);
		} else {
			logoAlpha = 1.0F;
		}
		//? }

		// Highly inefficient but fuck ts
		// I hate MC versioning
		//? forge && >=1.20.1 {
		/*long mils = Util.getMillis();
		float fot = this.fadeOutStart > -1L ? (float)(mils - this.fadeOutStart) / 1000.0F : -1.0F;
		float logoAlpha = 1.0F - Mth.clamp(fot - 1.0F, 0.0F, 1.0F);
		*///? }

		//? (neoforge && <=26.1.1) || (forge && >=1.20.1) {
		/*int LOGO_BACKGROUND_COLOR = ARGB.color(255, 239, 50, 61);
		int LOGO_BACKGROUND_COLOR_DARK = ARGB.color(255, 0, 0, 0);
		IntSupplier BRAND_BACKGROUND = () -> (Boolean)Minecraft.getInstance().options.darkMojangStudiosBackground().get() ? LOGO_BACKGROUND_COLOR_DARK : LOGO_BACKGROUND_COLOR;

		int alpha = Mth.ceil(logoAlpha * 255.0F);
		//? >= 1.21.5
		graphics.nextStratum();
        //? >= 26.1
		graphics.fill(0, 0, width, height, animated_logo$replaceAlpha(BRAND_BACKGROUND.getAsInt(), alpha));
		//? >= 1.21.5 && < 26.1
		//graphics.fill(RenderPipelines.MOJANG_LOGO, 0, 0, width, height, animated_logo$replaceAlpha(BRAND_BACKGROUND.getAsInt(), alpha));
		//? 1.20.1 || 1.21 || 1.21.2
		//graphics.fill(RenderType.guiOverlay(), 0, 0, width, height, animated_logo$replaceAlpha(BRAND_BACKGROUND.getAsInt(), alpha));
		*///? }

        if (!inited) {
            this.frames = new Identifier[FRAMES];

            for (int i = 0; i < FRAMES; i++) {
                this.frames[i] = Identifier.fromNamespaceAndPath(AnimatedLogo.MOD_ID, "textures/gui/frame_" + i + ".png");
            }

            inited = true;
            // Only play the sound if we're actually loading, not when the overlay is shown for an already finished reload
            playSound = !reload.isDone();
        }

        // Minecraft regularly freezes the render thread for up to a second while loading, so the animation only starts
        // once loading is done. Until then the first frame is shown, and the frame textures are loaded one per rendered
        // frame so loading them doesn't cause hitches once the animation is playing.
        if (!animStarted) {
            if (preloadedFrames < FRAMES) {
                Minecraft.getInstance().getTextureManager().getTexture(this.frames[preloadedFrames++]);
            }

            if (reload.isDone()) {
                // Short reloads can finish before everything is loaded
                while (preloadedFrames < FRAMES) {
                    Minecraft.getInstance().getTextureManager().getTexture(this.frames[preloadedFrames++]);
                }

                animStarted = true;
                startTime = Util.getMillis();
                lastFrameTime = startTime;
                if (playSound) {
                    animated_logo$playSound(startTime);
                }
            }
        }

        if (animStarted) {
            // Advance by the elapsed time so the speed doesn't depend on the frame rate, but never by more than one image
            // per rendered frame, slowing down looks much better than skipping images if the game stutters
            long frameTime = Util.getMillis();
            float advance = (frameTime - lastFrameTime) * AnimatedLogoConfig.get().speedMultiplier() / STEP_MILLIS;
            lastFrameTime = frameTime;
            animPos = Math.min(TOTAL_STEPS - 1, animPos + Math.min(advance, FRAMES_PER_FRAME));
        }
        int count = (int) animPos;
        animDone = count >= TOTAL_STEPS - 1;

		//? 1.20.1 && forge
		//graphics.setColor(1.0F, 1.0F, 1.0F, logoAlpha);

		//? >=1.20 {
        graphics.blit(
				//? >=1.21.6
				RenderPipelines.MOJANG_LOGO,
				//? 1.21.2
				//RenderType::guiTextured,
				this.frames[count / IMAGE_PER_FRAME / FRAMES_PER_FRAME],
				contentX - logoWidthHalf, logoY - logoHeightHalf,
				//? 1.20 || 1.20.1 || 1.21
				//(int) logoWidth, (int) logoHeight,
                0, 256 * ((count % (IMAGE_PER_FRAME * FRAMES_PER_FRAME)) / FRAMES_PER_FRAME),
				//? >=1.21.2
				(int) logoWidth, (int) logoHeight,
				1024, 256,
				1024, 1024
				//? >=1.21.2
				, ARGB.white(logoAlpha)
        );

        if (animPos >= STUDIOS_START_STEP) {
			long studiosNow = Util.getMillis();
			if (studiosStart == -1L) {
				studiosStart = studiosNow;
			}
			//? >=1.21.2
			float studiosAlpha = Math.min(logoAlpha, (studiosNow - studiosStart) / STUDIOS_FADE_MILLIS);

            int sw = (int) (logoWidth * 0.45);
            graphics.blit(
					//? >=1.21.6
					RenderPipelines.MOJANG_LOGO,
					//? 1.21.2
					//RenderType::guiTextured,
                    Identifier.fromNamespaceAndPath(AnimatedLogo.MOD_ID, "textures/gui/studios.png"),
					contentX - sw / 2, (int) (logoY - logoHeightHalf + logoHeight - logoHeight / 12),
					//? 1.20 || 1.20.1 || 1.21
					//sw, (int) (logoHeight / 5.0),
                    0, 0,
					//? >=1.21.2
					sw, (int) (logoHeight / 5.0),
					450, 50, 512, 512
					//? >=1.21.2
					, ARGB.white(studiosAlpha)
            );
        }
		//? } else {
		/*RenderSystem.setShaderTexture(0, this.frames[count / IMAGE_PER_FRAME / FRAMES_PER_FRAME]);
		RenderSystem.enableBlend();
		RenderSystem.blendEquation(32774);
		RenderSystem.blendFunc(770, 1);
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, logoAlpha);
		blit(
				poseStack,
				contentX - logoWidthHalf, logoY - logoHeightHalf,
				(int) logoWidth, (int) logoHeight,
				0, 256 * ((count % (IMAGE_PER_FRAME * FRAMES_PER_FRAME)) / FRAMES_PER_FRAME),
				1024, 256,
				1024, 1024
		);

		if (animPos >= STUDIOS_START_STEP) {
			int sw = (int) (logoWidth * 0.45);
			RenderSystem.setShaderTexture(0, Identifier.fromNamespaceAndPath(AnimatedLogo.MOD_ID, "textures/gui/studios.png"));
			blit(
					poseStack,
					contentX - sw / 2, (int) (logoY - logoHeightHalf + logoHeight - logoHeight / 12),
					sw, (int) (logoHeight / 5.0),
					0.0f, 0.0f,
					450, 50,
					512, 512
			);
		}
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableBlend();
		*///? }

		//? 1.20.1 && forge
		//graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);


		//? ((1.21 || 1.21.2) && neoforge) || (1.20.1 && forge) {
		/*ci.cancel();

		long millis = Util.getMillis();
		float fadeouttimer = this.fadeOutStart > -1L ? (float)(millis - this.fadeOutStart) / 1000.0F : -1.0F;
		if (fadeouttimer >= 2.0F) {
			//? neoforge
			//this.progressMeter.complete();
			//? forge
			//this.progress.complete();
			Minecraft.getInstance().setOverlay(null);
			this.displayWindow.close();
		}

		if (this.fadeOutStart == -1L && this.reload.isDone() && this.animDone) {
			this.fadeOutStart = Util.getMillis();

			try {
				this.reload.checkExceptions();
				this.onFinish.accept(Optional.empty());
			} catch (Throwable throwable) {
				this.onFinish.accept(Optional.of(throwable));
			}

			if (Minecraft.getInstance().screen != null) {
				Minecraft.getInstance().screen.init(Minecraft.getInstance(), Minecraft.getInstance().getWindow().getGuiScaledWidth(), Minecraft.getInstance().getWindow().getGuiScaledHeight());
			}
		}
		*///? }
    }

	// Don't let the overlay fade out before the animation has finished
	//? (fabric && >=26.1) || (neoforge && >=26.1.2) {
	@Inject(method = "isReadyToFadeOut", at = @At("HEAD"), cancellable = true)
	private void animated_logo$holdFadeOut(CallbackInfoReturnable<Boolean> cir) {
		if (!this.animDone) {
			cir.setReturnValue(false);
		}
	}
	//? }

	//? (fabric && <26.1) || (forge && <=1.20) {
	/*@Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/ReloadInstance;isDone()Z"))
	private boolean animated_logo$holdFadeOut(ReloadInstance instance) {
		return instance.isDone() && this.animDone;
	}
	*///? }

	@Unique
	private static void animated_logo$playSound(final long animationStart) {
		final Minecraft client = Minecraft.getInstance();
		final float volume = client.options.getSoundSourceVolume(SoundSource.MASTER)
				* client.options.getSoundSourceVolume(
						//? >=26.1
						SoundSource.UI
						//? <=1.21.11
						//SoundSource.MUSIC
				)
				* AnimatedLogoConfig.get().volumeMultiplier();
		if (volume <= 0.0F) {
			return;
		}

		final Identifier soundId = Identifier.fromNamespaceAndPath(AnimatedLogo.MOD_ID, "logo.wav");
		client.getResourceManager().getResource(soundId).ifPresent(resource -> {
			final Thread thread = new Thread(() -> {
				try (final InputStream inputStream = new BufferedInputStream(resource.open()); final AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(inputStream)) {
					final Clip clip = AudioSystem.getClip();
					// Release the audio line once the sound has finished playing
					clip.addLineListener(event -> {
						if (event.getType() == LineEvent.Type.STOP) {
							clip.close();
						}
					});
					clip.open(audioInputStream);

					if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
						final FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
						gainControl.setValue(Mth.clamp((float) (Math.log10(volume) * 20.0), gainControl.getMinimum(), gainControl.getMaximum()));
					}

					// Opening the audio device can take a moment, skip ahead so the sound stays in sync with the animation
					final long behindMicros = (Util.getMillis() - animationStart) * 1000L;
					if (behindMicros >= clip.getMicrosecondLength()) {
						clip.close();
						return;
					}
					if (behindMicros > 0) {
						clip.setMicrosecondPosition(behindMicros);
					}
					clip.start();
				} catch (final Exception e) {
					AnimatedLogo.LOGGER.warn("Failed to play the loading screen sound", e);
				}
			}, "AnimatedLogo Sound");
			thread.setDaemon(true);
			thread.start();
		});
	}
}
