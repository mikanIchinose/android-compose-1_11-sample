# LookaheadAnimationVisualDebugging 完全ガイド

`LookaheadAnimationVisualDebugging` は **Jetpack Compose Animation 1.11.0** (Compose BOM `2026.04.01`) で導入された、shared element transition と `Modifier.animateBounds` のアニメーションを可視化するデバッグ用 Composable です。

shared element transition は Lookahead pass で測った "目的地の bounds" に向けて補間が走る仕組みのため、何が起きているかが目視で分かりにくく、キーの不一致や複数マッチに気付きにくいという問題がありました。本 API はこれら lookahead の内部状態を画面上に直接描画することで、デバッグを劇的に楽にしてくれます。

---

## 1. なぜ必要か

shared element transition でつまずきやすいポイント:

- **キーの typo / mismatch**: `image-${id}` を `image_${id}` と書いてしまっても sharedBounds は黙ってフォールバックする
- **複数マッチ**: 同じキーを複数 Composable に振ると、どれにマッチしたか分からない
- **目的地の bounds がズレる**: padding や clip の入れ方で意図しない bounds になる
- **遷移が「動いていない」のか「マッチしていない」のか**が外形からは判別できない

これまでは `Modifier.drawWithContent` を仕込む / Layout Inspector を眺める / println を撒くといった対症療法で凌いでいました。1.11.0 からは公式の可視化 API が用意されたことで、原因の切り分けが目視で 1 秒で済むようになります。

---

## 2. API シグネチャ

```kotlin
package androidx.compose.animation

@Composable
@ExperimentalLookaheadAnimationVisualDebugApi
public fun LookaheadAnimationVisualDebugging(
    isEnabled: Boolean = true,
    overlayColor: Color = Color(0x8034A853),       // 半透明グリーン
    multipleMatchesColor: Color = Color(0xFFEA4335), // 複数マッチ警告 (赤)
    unmatchedElementColor: Color = Color(0xFF9AA0A6), // 未マッチ警告 (灰)
    isShowKeyLabelEnabled: Boolean = false,
    content: @Composable () -> Unit,
)
```

呼び出し方は単純で、可視化したい階層を `LookaheadAnimationVisualDebugging { ... }` で囲うだけです。内部実装は `CompositionLocalProvider(LocalLookaheadAnimationVisualDebugConfig provides ...)` で設定を流すコンポジションローカル方式なので、`SharedTransitionLayout` の **外側でも内側でも** descendants の lookahead 計測結果すべてに作用します。

### 関連 API

| API | 役割 |
|---|---|
| `LookaheadAnimationVisualDebugging` | 既定設定での可視化エントリポイント |
| `CustomizedLookaheadAnimationVisualDebugging(debugColor, content)` | 部分木の描画色だけを上書き (`LocalLookaheadAnimationVisualDebugColor`) |
| `LookaheadAnimationVisualDebugConfig` | 設定バンドル本体 (CompositionLocal で流れる) |
| `ExperimentalLookaheadAnimationVisualDebugApi` | opt-in アノテーション |

---

## 3. 何が見えるのか

`isEnabled = true` のとき、descendants の lookahead 計測結果が次のように描画されます。

### 3.1 境界線・軌跡

- アニメーション中の **現在境界** をストロークで描画
- **ターゲット境界** (Lookahead pass で測った最終位置) を別色のストロークで描画
- 破線で **軌跡 (trajectory)** を引き、現在位置にドットを置く
- キーごとに **5 色** (`#EA4335` / `#F29027` / `#D148DB` / `#4285F4` / `#3AB8BA`) を循環適用

これにより「どこから来てどこへ行くのか」「現在の進捗はどこか」が一目で分かります。

### 3.2 マッチ状態の警告色

- **複数マッチ** (同じキーが 2 個以上ヒット): `multipleMatchesColor` (デフォルト赤) + 絵文字数字でマッチ数表示
- **未マッチ** (キーが片方の AnimatedContent にしか存在しない): `unmatchedElementColor` (デフォルト灰)

shared element transition が動かない原因の大半は「キーが噛み合っていない」なので、この 2 色が見えたら最優先で確認すべきポイントです。

### 3.3 オーバーレイ層の可視化

shared element は遷移中に **overlay layer** に持ち上げられて描画されます。`overlayColor` (デフォルト半透明グリーン) はこの持ち上げられたレイヤの下地を塗ることで「いま overlay 描画中である」ことを示します。

### 3.4 アクティブ表示

`SharedTransitionScope` の周囲に **グラデーション枠** が走ります。`isTransitionActive` が true の間だけ表示されるため、遷移が走っているかどうかの判別に使えます。

### 3.5 キーラベル

`isShowKeyLabelEnabled = true` にすると、各 sharedBounds 要素の左上に shared key (`"image-1"` など) が文字で焼き込まれます。キーの対応関係を確認するときに必須のオプションです。

---

## 4. 使うときの 3 つの「壁」

### 4.1 Opt-in 必須

`@ExperimentalLookaheadAnimationVisualDebugApi` が付いているため、呼び出し側で opt-in が必要です。

```kotlin
@OptIn(ExperimentalLookaheadAnimationVisualDebugApi::class)
@Composable
fun Demo() {
  LookaheadAnimationVisualDebugging { ... }
}
```

### 4.2 Lint 規制 `DisallowLookaheadAnimationVisualDebug`

`compose-animation-lint` には **本 API の使用を error として弾く lint ルール** が同梱されています。

```
error: [DisallowLookaheadAnimationVisualDebug] Production code should not enable lookahead animation visual debugging.
```

これは「デバッグ用途なのにプロダクションコードに混入させて、エンドユーザーに緑の枠が見えるリリースを出してしまう」事故を防ぐ仕組みです。意図的に使う場合 (デモアプリ・サンプル・社内ビルド) は `@Suppress("DisallowLookaheadAnimationVisualDebug")` で抑制します。

```kotlin
@Suppress("DisallowLookaheadAnimationVisualDebug")
@OptIn(ExperimentalLookaheadAnimationVisualDebugApi::class)
@Composable
fun Demo() { ... }
```

### 4.3 R8 で strip される

内部の `isLookaheadAnimationVisualDebuggingEnabled` フラグは **release ビルドで R8 によって `false` に置換され、関連描画コードが shrink される** 設計です。つまり release では関数の呼び出し自体は残っても overlay は描かれません。debug ツールがアプリサイズを増やさない、release で誤動作しない、という安心設計です。

逆に「release でデバッグ表示を出したい」用途には使えないので注意。

---

## 5. 最小サンプル (公式)

```kotlin
@OptIn(ExperimentalLookaheadAnimationVisualDebugApi::class)
@Composable
fun LookaheadAnimationVisualDebuggingSample() {
  var isExpanded by remember { mutableStateOf(false) }
  LookaheadAnimationVisualDebugging(isShowKeyLabelEnabled = true) {
    SharedTransitionLayout(
      Modifier.fillMaxSize().clickable { isExpanded = !isExpanded }
    ) {
      AnimatedVisibility(visible = isExpanded) {
        Box(
          Modifier
            .offset(100.dp, 100.dp).size(200.dp)
            .sharedElement(
              rememberSharedContentState(key = "box"),
              animatedVisibilityScope = this,
            )
            .background(Color.Red)
        )
      }
      AnimatedVisibility(visible = !isExpanded) {
        Box(
          Modifier
            .offset(0.dp, 0.dp).size(50.dp)
            .sharedElement(
              rememberSharedContentState(key = "box"),
              animatedVisibilityScope = this,
            )
            .background(Color.Blue)
        )
      }
    }
  }
}
```

---

## 6. 本リポジトリでの組み込み例

このプロジェクトでは `MainActivity` の最上層で wrap し、ランタイムに 3 段階で切り替えられるトグル UI を `LookaheadDebugScaffold` として切り出しています。

### 6.1 構成

```
MainActivity
└── MyApplicationTheme
    └── Surface
        └── LookaheadDebugScaffold        ← ここで wrap
            ├── LookaheadAnimationVisualDebugging
            │   └── MainNavigation
            │       └── SharedTransitionLayout
            │           └── NavDisplay (Catalog ↔ Detail)
            └── SmallFloatingActionButton (右下、3 段階トグル)
```

### 6.2 ポイント

1. **wrap 位置は `SharedTransitionLayout` の外側**: CompositionLocal で descendants に流れるので、`Navigation.kt` を一切編集せずに済む
2. **`isEnabled` で切り替えて content identity を保つ**: `if (off) content() else LookaheadAnimationVisualDebugging { content() }` のように分岐させると、切替の瞬間に親が変わって `rememberNavBackStack` 等の `remember` がリセットされる懸念がある。常に `LookaheadAnimationVisualDebugging` を呼んで `isEnabled` で切る方が安全
3. **3 段階トグル**: `OFF → ON → ON+K` の循環。`ON+K` は `isShowKeyLabelEnabled = true` でキーラベル表示も有効

### 6.3 主要コード抜粋

`app/src/main/java/com/example/compose1_11/debug/LookaheadDebugScaffold.kt`:

```kotlin
private enum class DebugMode(val short: String, val description: String) {
  OFF("OFF", "Visual debug: off"),
  ON("ON", "Visual debug: on"),
  ON_WITH_KEY("ON+K", "Visual debug: on with key labels");

  fun next(): DebugMode = entries[(ordinal + 1) % entries.size]
}

@Suppress("DisallowLookaheadAnimationVisualDebug")
@OptIn(ExperimentalLookaheadAnimationVisualDebugApi::class)
@Composable
fun LookaheadDebugScaffold(content: @Composable () -> Unit) {
  var mode by remember { mutableStateOf(DebugMode.ON_WITH_KEY) }

  Box(modifier = Modifier.fillMaxSize()) {
    LookaheadAnimationVisualDebugging(
      isEnabled = mode != DebugMode.OFF,
      isShowKeyLabelEnabled = mode == DebugMode.ON_WITH_KEY,
      content = content,
    )

    SmallFloatingActionButton(
      onClick = { mode = mode.next() },
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .navigationBarsPadding()
        .padding(16.dp)
        .semantics { contentDescription = mode.description },
    ) {
      Text(mode.short)
    }
  }
}
```

`MainActivity.kt`:

```kotlin
setContent {
  MyApplicationTheme {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      LookaheadDebugScaffold { MainNavigation() }
    }
  }
}
```

---

## 7. 実際のデバッグでの使い方

### 7.1 「shared element が動かない」を切り分ける

1. アプリを起動して FAB が `ON+K` になっていることを確認
2. 遷移を起こす
3. 観察:
   - **灰色枠** が出る → キーが片側にしか無い (typo / 一方の Composable で書き忘れ)
   - **赤枠 + 数字** が出る → キーが複数要素で衝突 (ID 含めず固定文字列で書いてしまった等)
   - **何も色が変わらない** → そもそも `SharedTransitionLayout` 配下に入っていない / `animatedVisibilityScope` が間違っている
   - **緑のオーバーレイ + 軌跡が出る** → 正常に遷移中。軌跡の終点がズレていれば bounds 計算側の問題

### 7.2 「軌跡がガクつく」を切り分ける

軌跡の破線がカクついて見える場合は

- ターゲット bounds がフレームごとに変わっている (= レイアウト不安定)
- `SharedContentConfig` の easing と他のアニメーションが干渉

を疑います。可視化があれば「目で見て判別」できます。

---

## 8. 1.11.0 全体の関連変更

shared element transition / lookahead 周辺は 1.11.0 で安定性も底上げされています。

- `SeekableTransitionState` がオフスレッド state 変更を正しく扱うように修正
- `isTransitionActive` がマッチ済み shared element でアニメーションが走っているときだけ true を返すように修正
- shared transition root が attach されるまで bounds 取得を遅延させる安全策を追加
- `Modifier.animateBounds(lookaheadScope, ...)` の追加 (lookahead 配下で bounds を直接アニメ)

これらと合わせて、shared element transition 周りは 1.11.0 で実用ラインに乗ったと考えてよいでしょう。

---

## 9. まとめ

- `LookaheadAnimationVisualDebugging` は shared element / animateBounds のデバッグを **目視で完結させる** 公式 API
- 包むだけで境界・軌跡・マッチ状態・キーラベルが描画される
- opt-in アノテーション、lint 規制、R8 strip の **3 重保護** によりプロダクション混入を防止
- ランタイム ON/OFF できるラッパー Composable を作っておくとデモアプリで便利

shared element transition を本格的に書く・直すなら、まずこれを wrap してから始めるのが 1.11.0 時代の標準ワークフローです。

---

## 参照

- リリースノート: https://developer.android.com/jetpack/androidx/releases/compose-animation#1.11.0
- 関数本体: https://github.com/androidx/androidx/blob/main/compose/animation/animation/src/commonMain/kotlin/androidx/compose/animation/LookaheadAnimationVisualDebugHelper.kt
- 公式サンプル: https://github.com/androidx/androidx/blob/main/compose/animation/animation/samples/src/main/java/androidx/compose/animation/samples/LookaheadAnimationVisualDebugSamples.kt
- Demo Toggle: https://github.com/androidx/androidx/blob/main/compose/animation/animation/integration-tests/animation-demos/src/main/java/androidx/compose/animation/demos/sharedelement/LookaheadAnimationVisualDebuggingToggle.kt
- Lint ルール: https://github.com/androidx/androidx/blob/main/compose/animation/animation-lint/src/main/java/androidx/compose/animation/lint/LookaheadAnimationVisualDebugHelperDetector.kt
- 本リポジトリの実装: [`LookaheadDebugScaffold.kt`](../app/src/main/java/com/example/compose1_11/debug/LookaheadDebugScaffold.kt)
