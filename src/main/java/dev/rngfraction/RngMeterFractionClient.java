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
 * Hypixel SkyBlock の RNG Meter 画面で、アイテムの "Odds: ... (0.0123%)" を
 * SHIFT キーで "(1/8,130)" のような分数表記に切り替える。
 * (NotEnoughUpdates の "RNG Meter > Fraction Display" と同じ挙動)
 */
public class RngMeterFractionClient implements ClientModInitializer {

	/** "0.0123%" や "1,234.5%" のようなパーセント表記 */
	private static final Pattern PERCENT = Pattern.compile("(\\d[\\d,]*(?:\\.\\d+)?)%");

	private static final NumberFormat INTEGER_FORMAT = NumberFormat.getIntegerInstance(Locale.US);
	private static final DecimalFormat SMALL_FORMAT = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.US));

	/** true の間は分数表記で表示する (SHIFT を押すたびに切り替わる) */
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

		// SHIFT が押された瞬間だけ表示を切り替える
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
	 * 行を色・装飾 (取り消し線など) ごとの断片に分解し、パーセントだけを 1/N に置き換えて組み直す。
	 * 選択中アイテムの "(~~0.05%~~ 0.15%)" も取り消し線を保ったまま "(~~1/2,000~~ 1/667)" になる。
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
		// 1/1.5 のような小さい値は小数で、それ以外は整数に丸めてカンマ区切り
		// (ツールチップは描画スレッドからのみ呼ばれるので Format の共有は問題ない)
		if (n < 10) {
			return SMALL_FORMAT.format(n);
		}
		return INTEGER_FORMAT.format(Math.round(n));
	}
}
