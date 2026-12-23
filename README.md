# RNG Meter Fraction

A client-side Fabric mod for Hypixel SkyBlock that switches the odds shown on RNG Meter items between percentages and fractions (1/N).

> [!NOTE]
> The build and the conversion logic have been checked, but the mod has not been tested on Hypixel yet.

## Usage

1. Open a screen with "RNG Meter" in its title and hover over an item.
2. Press Shift to show the `Odds:` line as a fraction. Press it again to go back to the percentage.

| Percentage | Fraction |
| --- | --- |
| `(0.0123%)` | `(1/8,130)` |
| `(0.0016%)` | `(1/62,500)` |
| `(66.7%)` | `(1/1.5)` |

- If the selected item shows both its base odds and its increased odds, both are converted. Colors and strikethrough are kept.
- The denominator is rounded to the nearest whole number. Denominators below 10 show up to two decimal places.

## Requirements

- Minecraft 26.2
- Java 25 or later
- [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or later
- [Fabric API](https://modrinth.com/mod/fabric-api) for 26.2 (built against 0.161.2+26.2)

## Installation

1. Install Fabric Loader for Minecraft 26.2.
2. Build the jar as described below, then put it and Fabric API in your `.minecraft/mods` folder.

## Building

JDK 25 is required.

```powershell
.\gradlew.bat build
```

On macOS and Linux, run `./gradlew build`. The jar is written to `build/libs/`.

## Credits

Based on the idea of the "RNG Meter > Fraction Display" feature in [NotEnoughUpdates](https://github.com/Moulberry/NotEnoughUpdates), rewritten for newer Minecraft versions. This project is not affiliated with NotEnoughUpdates or Hypixel.

## License

[MIT License](LICENSE)
