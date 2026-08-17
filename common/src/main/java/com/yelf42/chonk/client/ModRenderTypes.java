package com.yelf42.chonk.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

public class ModRenderTypes extends RenderType {
    public ModRenderTypes(String string, VertexFormat vertexFormat, VertexFormat.Mode mode, int i, boolean bl, boolean bl2, Runnable runnable, Runnable runnable2) {
        super(string, vertexFormat, mode, i, bl, bl2, runnable, runnable2);
        throw new IllegalStateException("This class is not meant to be constructed!");
    }

    public static void setUnshadedColorShader(ShaderInstance shader) {unshadedColorShader = shader;}
    public static ShaderInstance unshadedColorShader;
    private static final ShaderStateShard RENDERTYPE_UNSHADED_COLOR_SHADER = new ShaderStateShard(() -> unshadedColorShader);
    public static RenderType UNSHADED_COLOR = createUnshadedColor();
    public static RenderType createUnshadedColor() {
        try {
            RenderType.CompositeState state = RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_UNSHADED_COLOR_SHADER)
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setLightmapState(NO_LIGHTMAP)
                    .setOverlayState(NO_OVERLAY)
                    .setCullState(CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .createCompositeState(true);

            return RenderType.create("chonk_unshaded_color", DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.QUADS, 1536, state);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create unshaded_color render type", e);
        }
    }

    public static void setUnshadedTextureShader(ShaderInstance shader) {unshadedTextureShader = shader;}
    public static ShaderInstance unshadedTextureShader;
    private static final ShaderStateShard RENDERTYPE_UNSHADED_TEXTURE_SHADER = new ShaderStateShard(() -> unshadedTextureShader);
    public static Function<ResourceLocation, RenderType> UNSHADED_TEXTURE = Util.memoize(ModRenderTypes::createUnshadedTexture);
    private static RenderType createUnshadedTexture(ResourceLocation texture) {
        try {
            RenderType.CompositeState state = RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_UNSHADED_TEXTURE_SHADER)
                    .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setLightmapState(NO_LIGHTMAP)
                    .setOverlayState(NO_OVERLAY)
                    .setCullState(CULL)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .createCompositeState(true);

            return RenderType.create("chonk_unshaded_texture", DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.QUADS, 1536, state);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create unshaded_texture render type", e);
        }
    }

    public static void setUnshadedRepaletteShader(ShaderInstance shader) {unshadedRepaletteShader = shader;}
    public static ShaderInstance unshadedRepaletteShader;
    private static final ShaderStateShard RENDERTYPE_UNSHADED_REPALETTE_SHADER = new ShaderStateShard(() -> unshadedRepaletteShader);
    public static Function<ResourceLocation, RenderType> UNSHADED_REPALETTE = Util.memoize(ModRenderTypes::createUnshadedRepalette);
    private static RenderType createUnshadedRepalette(ResourceLocation texture) {
        try {
            RenderType.CompositeState state = RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_UNSHADED_REPALETTE_SHADER)
                    .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setLightmapState(NO_LIGHTMAP)
                    .setOverlayState(NO_OVERLAY)
                    .setCullState(CULL)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .createCompositeState(true);

            return RenderType.create("chonk_unshaded_repalette", DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.QUADS, 1536, state);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create unshaded_repalette render type", e);
        }
    }

    public static void setCreationShader(ShaderInstance shader) {creationShader = shader;}
    public static ShaderInstance creationShader;
    private static final ShaderStateShard RENDERTYPE_CREATION_SHADER = new ShaderStateShard(() -> creationShader);
    public static RenderType CREATION = createCreation();
    public static RenderType createCreation() {
        try {
            RenderType.CompositeState state = RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_CREATION_SHADER)
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setLightmapState(NO_LIGHTMAP)
                    .setOverlayState(NO_OVERLAY)
                    .setCullState(CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .createCompositeState(true);

            return RenderType.create("chonk_creation", DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.QUADS, 1536, state);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create creation render type", e);
        }
    }

    public static void setMouthShader(ShaderInstance shader) {mouthShader = shader;}
    public static ShaderInstance mouthShader;
    private static final ShaderStateShard RENDERTYPE_MOUTH_SHADER = new ShaderStateShard(() -> mouthShader);
    public static RenderType MOUTH = createMouth();
    public static RenderType createMouth() {
        try {
            RenderType.CompositeState state = RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_MOUTH_SHADER)
                    .setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
                    .setLightmapState(NO_LIGHTMAP)
                    .setOverlayState(NO_OVERLAY)
                    .setCullState(CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .createCompositeState(true);

            return RenderType.create("chonk_mouth", DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.QUADS, 1536, state);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create mouth render type", e);
        }
    }
}
