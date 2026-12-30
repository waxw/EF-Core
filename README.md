# EF-Core

Kotlin 基础工具库集合，包含 Kotlin Multiplatform 核心、Android 扩展、Jetpack Compose 扩展、KSP 代码生成和 K2 编译器插件。

## 模块

| 模块 | 类型 | 内容 | Maven 坐标 |
|------|------|------|-----------|
| `:core` | Kotlin Multiplatform | [BaseExtensions](docs/base-extensions.md)（orInit/ifTrue/cast/unsafeLazy/hex 等）、`task`（TaskRunner 重试/轮询任务执行器）、`mvi`（UiState/UiEffect/UiAction 契约）；支持 Android、Desktop JVM 与 iOS | `io.github.waxw:core` |
| `:core-android-extensions` | Android Library | View 扩展（`dp`/`sp`/圆角/多语言）、协程扩展（`launchMain`/launchIO 等）、TextView 富文本扩展、`rv`（Scaffold 列表）、`viewbinding`（BaseActivity/BaseFragment/BaseDialogFragment）、`MviViewModel`、[应用内气泡（View）](docs/bubble.md)、`Debuger`（debug/release 变体） | `io.github.waxw:core-android-extensions` |
| `:core-compose` | Android Compose | [ComposeBubble](docs/compose-bubble.md)：复用 core-android-extensions 气泡逻辑的 Compose 适配层 | `io.github.waxw:core-compose` |
| `:core-ksp` | JVM（KSP 处理器） | [MVI 注解与代码生成](docs/mvi-ksp.md)（@DispatchAction/@DelegateDispatch） | `io.github.waxw:core-ksp` |
| `:core-kcp` | JVM（K2 编译器插件） | 在属性访问器、函数和 lambda 内将 `scopedKey` 替换为 `@ScopedKey` 的值 | 仓库内使用 |

## 环境要求

- JDK 17
- Android：compileSdk 34，minSdk 24
- iOS：在 macOS/Xcode 环境构建对应 Kotlin/Native target
- `:core-compose` 与使用 Compose 的模块需要应用 Compose 编译器插件并声明 Compose 依赖

## 接入

### 源码模块（本仓库内）

```kotlin
// settings.gradle.kts
include(":core", ":core-android-extensions", ":core-compose", ":core-ksp")

// 模块 build.gradle.kts
implementation(project(":core"))
implementation(project(":core-android-extensions"))
implementation(project(":core-compose"))
ksp(project(":core-ksp"))   // MVI 代码生成（需应用 ksp 插件）
```

### Maven 坐标

```kotlin
implementation("io.github.waxw:core:0.1.0")
implementation("io.github.waxw:core-android-extensions:0.1.0")
implementation("io.github.waxw:core-compose:0.1.0")
ksp("io.github.waxw:core-ksp:0.1.0")
```

> Compose 注意：`:core-compose` 的 Compose 依赖是 `implementation` 作用域，
> 调用方需自行应用 `org.jetbrains.kotlin.plugin.compose` 并声明 compose BOM 与所需依赖。

### 在 Kotlin 2.0.0 模块中使用 `@ScopedKey`

将 `:core-kcp` 加到使用注解的模块的源码编译类路径和 Kotlin 编译器插件类路径。

```kotlin
dependencies {
  compileOnly(project(":core-kcp"))
  add("kotlinCompilerPluginClasspath", project(":core-kcp"))
}
```

在使用 MMKV 的代码中，可以复用现有的持久化 key。

```kotlin
import com.miyako.core.kcp.ScopedKey
import com.miyako.core.kcp.scopedKey

@ScopedKey("pref_should_show_creation_guide")
var shouldShowTxt2ImgGuide: Boolean
  get() = mmkv.decodeBool(scopedKey, false)
  set(value) {
    mmkv.encode(scopedKey, value)
  }
```

将注解写在函数或 lambda 上，函数体中的 `scopedKey` 会在编译时替换为对应的字符串。

```kotlin
@ScopedKey("function_key")
fun readFunctionKey() = scopedKey

val readLambdaKey = @ScopedKey("lambda_key") { scopedKey }
```

运行 `./gradlew :core-kcp:test` 可以验证扩展属性读写、函数和 lambda 中的 key 替换。

## 文档

- [docs/bubble.md](docs/bubble.md) —— 应用内气泡（View，`com.miyako.core.bubble`）
- [docs/compose-bubble.md](docs/compose-bubble.md) —— ComposeBubble（`com.miyako.compose.bubble`）
- [docs/mvi-ksp.md](docs/mvi-ksp.md) —— MVI 契约与 KSP 代码生成
- [docs/base-extensions.md](docs/base-extensions.md) —— core（KMP）扩展与 TaskRunner
- [docs/task-runner-porting-spec.md](docs/task-runner-porting-spec.md) —— TaskRunner 设计与跨语言移植规范

## 发布

版本策略统一在根目录 `gav.gradle.kts`（`0.1.0`）：

- **开发版**：`0.1.0-<commit 短哈希>-<时间戳>`，如 `0.1.0-f3922df-20260904123000`
- **正式版**：`0.1.0`，满足任一条件触发：
  1. `./gradlew publish -Prelease=true`
  2. 环境变量 `RELEASE=true`
  3. 当前 commit 命中 tag `0.1.0` 或 `v0.1.0`

### 预发布版本

`0.1.0-alpha-01`（tag 对应提交
`47311b73fc0934d0f1b8a61c43b39f703386cad2`）是 KMP 大版本迁移的首个预发布版本。
当前源码继续在 `0.1.0` 版本线上开发，稳定后发布正式版 `0.1.0`。

```bash
# 发布到本地 Maven 仓库（开发版）
./gradlew :core:publishToMavenLocal :core-android-extensions:publishToMavenLocal \
  :core-compose:publishToMavenLocal :core-ksp:publishToMavenLocal

# 发布到 Maven Central（vanniktech 插件，自动签名；需先满足正式版条件）
./gradlew publish -Prelease=true
```

## 演示

`app` 模块的 MainActivity 演示了气泡（View + Compose）与各扩展用法，可作参考。
