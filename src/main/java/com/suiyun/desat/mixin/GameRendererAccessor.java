package com.suiyun.desat.mixin;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRenderer.class)
public interface GameRendererAccessor {
	@Invoker("setPostEffect")
	void desat$setPostEffect(Identifier id);

	@Invoker("clearPostEffect")
	void desat$clearPostEffect();
}
