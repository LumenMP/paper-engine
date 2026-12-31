package dev.lumenmp.paper.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.Style;

import java.util.ArrayList;
import java.util.List;

import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;

public final class ComponentSplitter {

    private static final String NEWLINE = "\n";

    private ComponentSplitter() {}

    public static List<Component> split(final Component component) {
        final List<Component> lines = new ArrayList<>();
        lines.add(empty());
        appendTo(lines, component, Style.empty());
        return lines;
    }

    private static void appendTo(final List<Component> lines, final Component component, final Style parentStyle) {
        final Style style = component.style().merge(parentStyle, Style.Merge.Strategy.IF_ABSENT_ON_TARGET);
        if (component instanceof final TextComponent textComponent) {
            final String[] segments = textComponent.content().split(NEWLINE, -1);
            appendToLastLine(lines, text(segments[0], style));
            for (int i = 1; i < segments.length; i++) {
                lines.add(empty().append(text(segments[i], style)));
            }
        } else {
            appendToLastLine(lines, component.children(List.of()).style(style));
        }

        for (final Component child : component.children()) {
            appendTo(lines, child, style);
        }
    }

    private static void appendToLastLine(final List<Component> lines, final Component component) {
        lines.set(lines.size() - 1, lines.getLast().append(component));
    }
}
