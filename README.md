# MyKotlinLibrary

競技プログラミングと日常的なKotlin開発で再利用するためのライブラリです。
すべての範囲APIは、特記がない限り半開区間 `[left, right)` を使用します。

## 構成

| パッケージ | 内容 |
|---|---|
| `mylibrary.string` | 二重ローリングハッシュ |
| `mylibrary.grid` | 一次元・二次元いもす法 |
| `mylibrary.interval` | 半開区間の追加・削除・結合 |
| `mylibrary.diff` | Myersアルゴリズムによる差分抽出 |
| `mylibrary.graph` | 依存関係の解決・循環検出 |
| `mylibrary.excel` | Apache POIを利用したExcel操作 |

## 使用例

### RollingHash

```kotlin
val hash = RollingHash("abracadabra")
check(hash.hash(0, 4) == hash.hash(7, 11)) // "abra"
```

### Imos

```kotlin
val values = Imos1D(5).apply {
    add(1, 4, 10)
}.build()
```

### LongIntervalSet

```kotlin
val intervals = LongIntervalSet()
intervals.add(1, 5)
intervals.add(5, 8) // [1, 8) に結合
intervals.remove(3, 6)
```

### MyersDiff

```kotlin
val edits = MyersDiff(listOf("A", "B"), listOf("A", "C")).edits()
```

### DependencyResolver

```kotlin
val order = DependencyResolver<String>()
    .dependsOn("帳票出力", "データ取得")
    .dependsOn("メール送信", "帳票出力")
    .resolve()
```

### ExcelMapper

```kotlin
ExcelMapper.create("結果").use { excel ->
    excel.set(0, 0, "名前")
    excel.set(0, 1, "点数")
    excel.save(Path.of("result.xlsx"))
}
```

## テスト

```shell
gradle test
```

Excel操作にはApache POIを使用します。依存関係はGradleで取得されます。
