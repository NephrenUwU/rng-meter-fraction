package dev.rngfraction;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * On Hypixel SkyBlock RNG Meter screens, pressing SHIFT toggles an item's
 * "Odds: ... (0.0123%)" line to a fraction such as "(1/8,130)" and back.
 * Modeled on the "RNG Meter > Fraction Display" option in NotEnoughUpdates.
 */
public class RngMeterFractionClient implements ClientModInitializer {

	/** Matches percentages such as "0.0123%" or "1,234.5%". */
	private static final Pattern PERCENT = Pattern.compile("(\\d[\\d,]*(?:\\.\\d+)?)%");

	private static final NumberFormat INTEGER_FORMAT = NumberFormat.getIntegerInstance(Locale.US);
	private static final DecimalFormat SMALL_FORMAT = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.US));

	/** Whether odds are shown as fractions; flipped on each SHIFT press. */
	private static boolean showFractions = false;
	private static boolean shiftWasDown = false;

	@Override
	public void onInitializeClient() {
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> onTooltip(lines));
	}

	private static void onTooltip(List<Component> lines) {
		if (!isRngMeterScreen()) return;

		int oddsIndex = -1;
		for (int i = 0; i < lines.size(); i++) {
			String text = lines.get(i).getString();
			if (text.contains("Odds:") && PERCENT.matcher(text).find()) {
				oddsIndex = i;
				break;
			}
		}
		if (oddsIndex < 0) return;

		// Toggle only at the moment SHIFT goes down, not while it is held
		boolean shiftDown = Minecraft.getInstance().hasShiftDown();
		if (shiftDown && !shiftWasDown) {
			showFractions = !showFractions;
		}
		shiftWasDown = shiftDown;

		if (showFractions) {
			lines.set(oddsIndex, toFractionLine(lines.get(oddsIndex)));
		}
		String hint = showFractions
			? "[Press SHIFT to show odds as percentages]"
			: "[Press SHIFT to show odds as fractions]";
		lines.add(oddsIndex + 1, Component.literal(hint).withStyle(ChatFormatting.DARK_GRAY));
	}

	private static boolean isRngMeterScreen() {
		Screen screen = Minecraft.getInstance().gui.screen();
		return screen instanceof AbstractContainerScreen<?>
			&& screen.getTitle().getString().contains("RNG Meter");
	}

	/**
	 * Splits the line into styled segments and rebuilds it with each percentage replaced by 1/N.
	 * Styles are kept, so a selected item's "(~~0.05%~~ 0.15%)" becomes "(~~1/2,000~~ 1/667)".
	 */
	private static Component toFractionLine(Component line) {
		MutableComponent result = Component.empty();
		line.visit((FormattedText.StyledContentConsumer<Void>) (style, segment) -> {
			result.append(Component.literal(replacePercents(segment)).setStyle(style));
			return Optional.empty();
		}, Style.EMPTY);
		return result;
	}

	private static String replacePercents(String segment) {
		Matcher m = PERCENT.matcher(segment);
		StringBuilder sb = new StringBuilder();
		while (m.find()) {
			String fraction;
			try {
				double percent = Double.parseDouble(m.group(1).replace(",", ""));
				fraction = percent > 0 ? "1/" + formatDenominator(100.0 / percent) : m.group();
			} catch (NumberFormatException e) {
				fraction = m.group();
			}
			m.appendReplacement(sb, Matcher.quoteReplacement(fraction));
		}
		m.appendTail(sb);
		return sb.toString();
	}

	private static String formatDenominator(double n) {
		// Keep decimals for small values such as 1/1.5; otherwise round and add thousands separators.
		// Sharing the Format instances is safe: tooltips are only built on the render thread.
		if (n < 10) {
			return SMALL_FORMAT.format(n);
		}
		return INTEGER_FORMAT.format(Math.round(n));
	}
}
