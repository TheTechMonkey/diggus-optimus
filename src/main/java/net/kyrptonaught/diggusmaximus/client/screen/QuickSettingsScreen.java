package net.kyrptonaught.diggusmaximus.client.screen;

import net.kyrptonaught.diggusmaximus.client.DiggusMaximusClient;
import net.kyrptonaught.diggusmaximus.config.ConfigHelper;
import net.kyrptonaught.diggusmaximus.excavate.Shape;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** Compact, non-pausing controls for the settings players change while mining. */
public final class QuickSettingsScreen extends Screen {
    private static final int PANEL_WIDTH = 320;
    private static final int PANEL_HEIGHT = 230;
    private int panelLeft;
    private int panelTop;
    private final List<BoundedIntegerEditBox> numericInputs = new ArrayList<>();

    public QuickSettingsScreen() {
        super(Component.translatable("screen.diggusoptimus.quick_settings"));
    }

    public void refreshLimits() {
        rebuildWidgets();
    }

    @Override
    protected void init() {
        panelLeft = (width - PANEL_WIDTH) / 2;
        panelTop = (height - PANEL_HEIGHT) / 2;
        var client = ConfigHelper.getConfig().client;
        numericInputs.clear();

        addIntegerControl(panelTop + 30,
            "quick.diggusoptimus.block_limit", client.personalMaxMinedBlocks, 1,
            DiggusMaximusClient.getServerMaxBlocks(), value -> {
                client.personalMaxMinedBlocks = value;
                ConfigHelper.save();
            });
        addIntegerControl(panelTop + 56,
            "quick.diggusoptimus.distance", client.personalMaxMineDistance, 1,
            DiggusMaximusClient.getServerMaxDistance(), value -> {
                client.personalMaxMineDistance = value;
                ConfigHelper.save();
            });

        int index = 0;
        for (Shape shape : Shape.values()) {
            if (!client.isShapeEnabled(shape)) {
                continue;
            }
            int x = panelLeft + 20 + (index % 2) * 142;
            int y = panelTop + 112 + (index / 2) * 22;
            addRenderableWidget(Button.builder(shapeLabel(shape), button -> {
                client.selectedShape = shape;
                ConfigHelper.save();
                rebuildWidgets();
            }).bounds(x, y, 138, 20).build());
            index++;
        }

    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (DiggusMaximusClient.QUICK_MENU.matches(event)) {
            onClose();
            return true;
        }
        return super.keyReleased(event);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (DiggusMaximusClient.QUICK_MENU.matchesMouse(event)) {
            onClose();
            return true;
        }
        return super.mouseReleased(event);
    }

    private void addIntegerControl(int y, String label, int initial, int minimum, int maximum,
                                   IntConsumer onChange) {
        int safeMaximum = Math.max(minimum, maximum);
        IntegerSlider slider = new IntegerSlider(panelLeft + 20, y, 222, label,
            initial, minimum, safeMaximum, onChange);
        BoundedIntegerEditBox input = new BoundedIntegerEditBox(font, panelLeft + 248, y, 52,
            AbstractSliderButton.DEFAULT_HEIGHT,
            Component.translatable(label, initial), initial, minimum, safeMaximum,
            slider::setIntegerValue);
        slider.bindInput(input);
        numericInputs.add(input);
        addRenderableWidget(slider);
        addRenderableWidget(input);
    }

    private Component shapeLabel(Shape shape) {
        Component name = Component.translatable(shape.getName());
        return ConfigHelper.getConfig().client.selectedShape == shape
            ? Component.literal("✓ ").append(name)
            : name;
    }

    @Override
    public void onClose() {
        numericInputs.forEach(BoundedIntegerEditBox::commit);
        ConfigHelper.save();
        minecraft.gui.setScreen(null);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractTransparentBackground(graphics);
        graphics.fill(panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + PANEL_HEIGHT, 0xE0101010);
        graphics.outline(panelLeft, panelTop, PANEL_WIDTH, PANEL_HEIGHT, 0xFF50D0D0);
        graphics.centeredText(font, title, width / 2, panelTop + 10, 0xFFFFFFFF);
        graphics.centeredText(font, Component.translatable("quick.diggusoptimus.server_limits",
            DiggusMaximusClient.getServerMaxBlocks(), DiggusMaximusClient.getServerMaxDistance()),
            width / 2, panelTop + 84, 0xFFB8B8B8);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    private static final class IntegerSlider extends AbstractSliderButton {
        private final String label;
        private final int minimum;
        private final int maximum;
        private final IntConsumer onChange;
        private int lastApplied;
        private BoundedIntegerEditBox input;

        private IntegerSlider(int x, int y, int width, String label, int initial, int minimum, int maximum,
                              IntConsumer onChange) {
            super(x, y, width, DEFAULT_HEIGHT, Component.empty(), normalize(initial, minimum, maximum));
            this.label = label;
            this.minimum = minimum;
            this.maximum = Math.max(minimum, maximum);
            this.onChange = onChange;
            this.lastApplied = currentValue();
            updateMessage();
        }

        private void bindInput(BoundedIntegerEditBox input) {
            this.input = input;
            syncInput();
        }

        private void setIntegerValue(int requested) {
            value = normalize(requested, minimum, maximum);
            updateMessage();
            applyValue();
            syncInput();
        }

        private void syncInput() {
            if (input != null) {
                String current = Integer.toString(currentValue());
                if (!current.equals(input.getValue())) {
                    input.setValue(current);
                }
            }
        }

        private static double normalize(int value, int minimum, int maximum) {
            int safeMaximum = Math.max(minimum, maximum);
            int clamped = Math.max(minimum, Math.min(safeMaximum, value));
            return safeMaximum == minimum ? 0.0 : (double) (clamped - minimum) / (safeMaximum - minimum);
        }

        private int currentValue() {
            return maximum == minimum ? minimum : minimum + (int) Math.round(value * (maximum - minimum));
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable(label, currentValue()));
        }

        @Override
        protected void applyValue() {
            int current = currentValue();
            if (current != lastApplied) {
                lastApplied = current;
                onChange.accept(current);
            }
            syncInput();
        }
    }

    private static final class BoundedIntegerEditBox extends EditBox {
        private final int minimum;
        private final int maximum;
        private final IntConsumer onValidValue;

        private BoundedIntegerEditBox(net.minecraft.client.gui.Font font, int x, int y, int width, int height,
                                      Component narration, int initial, int minimum, int maximum,
                                      IntConsumer onValidValue) {
            super(font, x, y, width, height, narration);
            this.minimum = minimum;
            this.maximum = Math.max(minimum, maximum);
            this.onValidValue = onValidValue;
            setMaxLength(Integer.toString(this.maximum).length() + 1);
            setValue(Integer.toString(clamp(initial)));
            setResponder(this::applyIfValid);
        }

        @Override
        public boolean charTyped(CharacterEvent event) {
            return event.codepointAsString().chars().allMatch(Character::isDigit) && super.charTyped(event);
        }

        @Override
        public void setFocused(boolean focused) {
            if (!focused) {
                commit();
            }
            super.setFocused(focused);
        }

        private void applyIfValid(String text) {
            Integer parsed = parse(text);
            if (parsed != null && parsed >= minimum && parsed <= maximum) {
                onValidValue.accept(parsed);
            }
        }

        private void commit() {
            Integer parsed = parse(getValue());
            int committed = parsed == null ? minimum : clamp(parsed);
            onValidValue.accept(committed);
            String normalized = Integer.toString(committed);
            if (!normalized.equals(getValue())) {
                setValue(normalized);
            }
        }

        private Integer parse(String text) {
            if (text == null || text.isBlank()) {
                return null;
            }
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }

        private int clamp(int value) {
            return Math.max(minimum, Math.min(maximum, value));
        }
    }
}
