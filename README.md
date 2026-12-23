# RNG Meter Fraction

Hypixel SkyBlockのRNG Meterで、アイテムの確率表示をパーセントから分数（1/N）に切り替えるFabric用のクライアントmodです。

> [!NOTE]
> ビルドと変換ロジックは確認済みですが、Hypixel上での動作はまだ確認していません。

## 使い方

1. タイトルに「RNG Meter」を含む画面を開き、アイテムにカーソルを合わせます。
2. Shiftキーを押すと、`Odds:` の行が分数表示になります。もう一度押すとパーセント表示に戻ります。

| パーセント表示 | 分数表示 |
| --- | --- |
| `(0.0123%)` | `(1/8,130)` |
| `(0.0016%)` | `(1/62,500)` |
| `(66.7%)` | `(1/1.5)` |

- 選択中のアイテムに元の確率と上昇後の確率が並んでいる場合は、両方を変換します。色と取り消し線はそのまま残ります。
- 分母は四捨五入した整数です。10未満の場合だけ、小数第2位まで表示します。

## 必要なもの

- Minecraft 26.2
- Java 25以上
- [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1以上
- [Fabric API](https://modrinth.com/mod/fabric-api)（26.2用。ビルドには0.161.2+26.2を使用）

## 導入方法

1. Minecraft 26.2用のFabric Loaderをインストールします。
2. 下の手順でビルドしたjarとFabric APIを、`.minecraft/mods` フォルダーに入れます。

## ビルド

JDK 25が必要です。

```powershell
.\gradlew.bat build
```

macOSとLinuxでは `./gradlew build` を実行します。jarは `build/libs/` に出力されます。

## クレジット

[NotEnoughUpdates](https://github.com/Moulberry/NotEnoughUpdates)の「RNG Meter > Fraction Display」を参考に、新しいバージョン向けに書き直したものです。NotEnoughUpdatesおよびHypixelの公式プロジェクトではありません。

## ライセンス

[MIT License](LICENSE)
