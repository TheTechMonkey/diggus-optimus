package net.kyrptonaught.diggusmaximus.client.compat;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.fabricmc.loader.api.FabricLoader;

/** Keeps the custom see-through line pipeline compatible with Iris when it is installed. */
public final class IrisCompat {
    private IrisCompat() {
    }

    public static void assignLinesPipeline(RenderPipeline pipeline) {
        if (!FabricLoader.getInstance().isModLoaded("iris")) {
            return;
        }
        try {
            Class<?> apiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Class<?> programClass = Class.forName("net.irisshaders.iris.api.v0.IrisProgram");
            Object api = apiClass.getMethod("getInstance").invoke(null);
            Object lines = programClass.getField("LINES").get(null);
            apiClass.getMethod("assignPipeline", RenderPipeline.class, programClass).invoke(api, pipeline, lines);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Iris is installed but its line-pipeline API is unavailable", exception);
        }
    }
}
