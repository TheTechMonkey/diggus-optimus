package net.kyrptonaught.diggusmaximus.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.kyrptonaught.diggusmaximus.client.compat.IrisCompat;
import net.kyrptonaught.diggusmaximus.config.ConfigHelper;
import org.joml.Vector3f;

import net.minecraft.core.BlockPos;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Draws the exact client-side excavation selection in front of the player. */
public final class SelectionHighlightRenderer {
    private static final double SAMPLE_EPSILON = 0.0001D;
    private static final RenderType LINES_TRANSLUCENT_NO_DEPTH_TEST = createSeeThroughLines();
    private static Set<BlockPos> cachedSelection = Set.of();
    private static List<Line> cachedLines = List.of();

    private SelectionHighlightRenderer() {
    }

    public static void register() {
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, vanillaOutline) -> {
            var minecraft = Minecraft.getInstance();
            var blocks = SelectionPreview.compute(minecraft);
            if (blocks.isEmpty()) {
                cachedSelection = Set.of();
                cachedLines = List.of();
                return true;
            }

            if (!cachedSelection.equals(blocks)) {
                cachedSelection = Set.copyOf(blocks);
                cachedLines = createExteriorLines(blocks);
            }

            var camera = minecraft.gameRenderer.mainCamera().position();
            PoseStack poseStack = context.poseStack();
            poseStack.pushPose();
            poseStack.translate(-camera.x, -camera.y, -camera.z);
            float width = minecraft.getWindow().getAppropriateLineWidth();
            var clientConfig = ConfigHelper.getConfig().client;
            submitBoxes(context.submitNodeCollector(), poseStack, LINES_TRANSLUCENT_NO_DEPTH_TEST,
                cachedLines, withAlpha(clientConfig.highlightSeeThroughColor, 0x4B), width);
            submitBoxes(context.submitNodeCollector(), poseStack, RenderTypes.lines(),
                cachedLines, withAlpha(clientConfig.highlightForegroundColor, 0xFF), width);
            poseStack.popPose();
            return false;
        });
    }

    private static int withAlpha(int rgb, int alpha) {
        return ((alpha & 0xFF) << 24) | (rgb & 0xFFFFFF);
    }

    private static RenderType createSeeThroughLines() {
        RenderPipeline.Builder builder = RenderPipeline.builder();
        builder.withBindGroupLayout(BindGroupLayouts.GLOBALS)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.FOG);

        RenderPipeline.Snippet snippet = builder
            .withVertexShader("core/rendertype_lines")
            .withFragmentShader("core/rendertype_lines")
            .withCull(false)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
            .withPrimitiveTopology(PrimitiveTopology.LINES)
            .buildSnippet();

        RenderPipeline pipeline = RenderPipeline.builder(snippet)
            .withLocation("diggusoptimus/lines_translucent_no_depth")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
            .build();
        IrisCompat.assignLinesPipeline(pipeline);

        // 26.4 replaced OitPipelineSet with a per-stage pipeline function: no stage means the
        // normal pipeline, and each OIT stage gets the matching vanilla OIT snippet. Depth
        // testing stays off in every stage so the lines remain see-through.
        Map<OitStage, RenderPipeline> oitPipelines = new EnumMap<>(OitStage.class);
        for (OitStage stage : OitStage.values()) {
            RenderPipeline.Snippet oitSnippet = switch (stage) {
                case DEPTH_BOUNDS -> RenderPipelines.OIT_DEPTH_BOUNDS_SNIPPET;
                case TRANSMITTANCE -> RenderPipelines.OIT_TRANSMITTANCE_SNIPPET;
                case ACCUMULATE -> RenderPipelines.OIT_ACCUMULATE_SNIPPET;
            };
            oitPipelines.put(stage, RenderPipeline.builder(snippet)
                .withSnippet(oitSnippet)
                .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                .withLocation("diggusoptimus/lines_translucent_no_depth/oit_" + stage.name().toLowerCase(Locale.ROOT))
                .build());
        }

        RenderSetup setup = RenderSetup.builder(stage -> stage == null ? pipeline : oitPipelines.get(stage))
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup();
        try {
            var create = RenderType.class.getDeclaredMethod("create", String.class, RenderSetup.class);
            create.setAccessible(true);
            return (RenderType) create.invoke(null, "diggusoptimus_lines_translucent_no_depth_test", setup);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to create Diggus Optimus highlight render type", exception);
        }
    }

    private static void submitBoxes(net.minecraft.client.renderer.SubmitNodeCollector collector, PoseStack poseStack,
                                    RenderType renderType, List<Line> lines,
                                    int color, float width) {
        collector.submitCustomGeometry(poseStack, renderType, (pose, consumer) -> {
            for (Line line : lines) {
                line(pose, consumer, line.x1, line.y1, line.z1, line.x2, line.y2, line.z2, color, width);
            }
        });
    }

    private static List<Line> createExteriorLines(Set<BlockPos> blocks) {
        HashSet<Line> lines = new HashSet<>();
        for (BlockPos pos : blocks) {
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();

            addExteriorLine(lines, blocks, Axis.X, x, x + 1, y, z);
            addExteriorLine(lines, blocks, Axis.X, x, x + 1, y + 1, z);
            addExteriorLine(lines, blocks, Axis.X, x, x + 1, y, z + 1);
            addExteriorLine(lines, blocks, Axis.X, x, x + 1, y + 1, z + 1);
            addExteriorLine(lines, blocks, Axis.Y, y, y + 1, x, z);
            addExteriorLine(lines, blocks, Axis.Y, y, y + 1, x + 1, z);
            addExteriorLine(lines, blocks, Axis.Y, y, y + 1, x, z + 1);
            addExteriorLine(lines, blocks, Axis.Y, y, y + 1, x + 1, z + 1);
            addExteriorLine(lines, blocks, Axis.Z, z, z + 1, x, y);
            addExteriorLine(lines, blocks, Axis.Z, z, z + 1, x + 1, y);
            addExteriorLine(lines, blocks, Axis.Z, z, z + 1, x, y + 1);
            addExteriorLine(lines, blocks, Axis.Z, z, z + 1, x + 1, y + 1);
        }
        return mergeCollinearLines(lines);
    }

    private static void addExteriorLine(Collection<Line> lines, Set<BlockPos> blocks, Axis axis,
                                        int start, int end, int fixedA, int fixedB) {
        double middle = start + 0.5D;
        boolean a = axis.contains(blocks, middle, fixedA - SAMPLE_EPSILON, fixedB - SAMPLE_EPSILON);
        boolean b = axis.contains(blocks, middle, fixedA - SAMPLE_EPSILON, fixedB + SAMPLE_EPSILON);
        boolean c = axis.contains(blocks, middle, fixedA + SAMPLE_EPSILON, fixedB - SAMPLE_EPSILON);
        boolean d = axis.contains(blocks, middle, fixedA + SAMPLE_EPSILON, fixedB + SAMPLE_EPSILON);
        int solidQuadrants = (a ? 1 : 0) + (b ? 1 : 0) + (c ? 1 : 0) + (d ? 1 : 0);
        boolean diagonal = (a && d && !b && !c) || (b && c && !a && !d);
        if (solidQuadrants == 1 || solidQuadrants == 3 || diagonal) {
            lines.add(axis.line(start, end, fixedA, fixedB));
        }
    }

    private static boolean contains(Set<BlockPos> blocks, double x, double y, double z) {
        return blocks.contains(new BlockPos((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z)));
    }

    private static List<Line> mergeCollinearLines(Collection<Line> lines) {
        Map<LineKey, List<Line>> groups = new HashMap<>();
        for (Line line : lines) {
            groups.computeIfAbsent(LineKey.of(line), ignored -> new ArrayList<>()).add(line);
        }
        ArrayList<Line> merged = new ArrayList<>();
        for (Map.Entry<LineKey, List<Line>> entry : groups.entrySet()) {
            Axis axis = entry.getKey().axis;
            List<Line> group = entry.getValue();
            group.sort(Comparator.comparingDouble(axis::start));
            double start = axis.start(group.getFirst());
            double end = axis.end(group.getFirst());
            for (int i = 1; i < group.size(); i++) {
                double nextStart = axis.start(group.get(i));
                double nextEnd = axis.end(group.get(i));
                if (nextStart <= end + SAMPLE_EPSILON) {
                    end = Math.max(end, nextEnd);
                } else {
                    merged.add(axis.line(start, end, entry.getKey().fixedA, entry.getKey().fixedB));
                    start = nextStart;
                    end = nextEnd;
                }
            }
            merged.add(axis.line(start, end, entry.getKey().fixedA, entry.getKey().fixedB));
        }
        return List.copyOf(merged);
    }

    private static void line(PoseStack.Pose pose, VertexConsumer consumer, double x1, double y1, double z1,
                             double x2, double y2, double z2, int color, float width) {
        Vector3f normal = new Vector3f((float) (x2 - x1), (float) (y2 - y1), (float) (z2 - z1)).normalize();
        consumer.addVertex(pose, (float) x1, (float) y1, (float) z1).setColor(color).setNormal(pose, normal).setLineWidth(width);
        consumer.addVertex(pose, (float) x2, (float) y2, (float) z2).setColor(color).setNormal(pose, normal).setLineWidth(width);
    }

    private record Line(double x1, double y1, double z1, double x2, double y2, double z2) {
    }

    private record LineKey(Axis axis, double fixedA, double fixedB) {
        private static LineKey of(Line line) {
            if (line.y1 == line.y2 && line.z1 == line.z2) {
                return new LineKey(Axis.X, line.y1, line.z1);
            }
            if (line.x1 == line.x2 && line.z1 == line.z2) {
                return new LineKey(Axis.Y, line.x1, line.z1);
            }
            return new LineKey(Axis.Z, line.x1, line.y1);
        }
    }

    private enum Axis {
        X {
            double start(Line line) { return line.x1; }
            double end(Line line) { return line.x2; }
            Line line(double start, double end, double a, double b) { return new Line(start, a, b, end, a, b); }
            boolean contains(Set<BlockPos> blocks, double middle, double a, double b) {
                return SelectionHighlightRenderer.contains(blocks, middle, a, b);
            }
        },
        Y {
            double start(Line line) { return line.y1; }
            double end(Line line) { return line.y2; }
            Line line(double start, double end, double a, double b) { return new Line(a, start, b, a, end, b); }
            boolean contains(Set<BlockPos> blocks, double middle, double a, double b) {
                return SelectionHighlightRenderer.contains(blocks, a, middle, b);
            }
        },
        Z {
            double start(Line line) { return line.z1; }
            double end(Line line) { return line.z2; }
            Line line(double start, double end, double a, double b) { return new Line(a, b, start, a, b, end); }
            boolean contains(Set<BlockPos> blocks, double middle, double a, double b) {
                return SelectionHighlightRenderer.contains(blocks, a, b, middle);
            }
        };

        abstract double start(Line line);
        abstract double end(Line line);
        abstract Line line(double start, double end, double fixedA, double fixedB);
        abstract boolean contains(Set<BlockPos> blocks, double middle, double fixedA, double fixedB);
    }
}
