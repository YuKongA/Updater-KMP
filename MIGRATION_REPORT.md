# Updater-KMP：Miuix 0.9.5-rc06 Glass Android 迁移报告

## 1. 交付结果

| 项目 | 结果 |
| --- | --- |
| 源码目录 | `C:\Users\404NotFound\Downloads\Updater-KMP-main` |
| 迁移分支 | `miuix/rc06-glass`（基线 `6add98b`，迁移 `eb2e081`，样式修复 `8393e85`，卡片与图标 `1a7addb`，切换动画 `27bb55e`） |
| Miuix 版本 | 全部统一为 `0.9.5-rc06` |
| Release APK | `D:\apk\Updater-v1.7.0-rc06-glass-release.apk` |
| APK SHA-256 | `444F6B1715981B5D8482241A93C7550C8C20D8AACF971E4994F2ED344A184A05` |
| 版本 | `versionName=1.7.0`，`versionCode=17`（构建时分支 git 提交数） |
| SDK | compileSdk 37.2 / targetSdk 37 / minSdk 26（未抬高 minSdk） |
| 签名 | `D:\Android\Key\AshCrest.jks`，alias `AshCrest`；v2/v3 校验通过；证书 SHA-256 `7ad79703097ec24a7817ef397202e7b35cf097e5541bb935316da11b16442aad` |

> 构建时从 `D:\Android\Key\keystore.properties` 读取签名参数并注入 Gradle 环境变量，没有把口令写入项目。

## 2. 依赖与构建配置

- `gradle/libs.versions.toml`
  - `miuix = "0.9.5-rc06"`。
  - 新增 `miuix-glass`。
  - rc06 已不再发布旧 `miuix-icons`，图标统一迁移到 `miuix-icons-symbol`；原有 `MiuixIcons.Copy` 等改为 `MiuixIcons.Symbol.*.toImageVector()`。
  - 保留 `miuix-ui`、`miuix-preference`、`miuix-blur`（代码直接使用 `Backdrop`、`layerBackdrop`、`rememberLayerBackdrop`）。
- `app/shared/build.gradle.kts`
  - `commonMain` 添加 `implementation(libs.miuix.glass)`，并将图标依赖替换为 `libs.miuix.icons.symbol`。
- 依赖树确认（`:android:dependencies --configuration releaseRuntimeClasspath`）：`miuix-ui / glass / blur / preference / icons-symbol / core / material / squircle` 全部解析为 `0.9.5-rc06`，未发现 `0.9.4`。
- `app/android/src/main/AndroidManifest.xml` 原有 `<uses-sdk tools:overrideLibrary="top.yukonga.miuix.kmp.blur" />` 已满足低版本 manifest 合并要求，未修改 minSdk。
- Release 仍开启 `isMinifyEnabled=true`、`isShrinkResources=true`，R8 与 lintVitalRelease 通过。

## 3. 页面宿主与 Glass 底座

- `App.kt`
  - 竖屏与横屏双栏布局各自创建独立 `rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)`。
  - 页面滚动的 `Box` 使用 `layerBackdrop(backdrop)` + 不透明 `surface` 背景；浮层和弹层不放入采样层。
  - 竖屏、横屏左侧页面栏均改为 `GlassTopAppBar`；about、读取本机、设置菜单按钮改为 `GlassIconButton`。
  - 设置菜单改为 `GlassIconDropdownMenu`：锚点、状态和 Popup 上提至页面根 `BoxScope`，按钮挂 `glassPopupAnchor`，图标挂 `glassPopupAnchorContent`，避免被顶栏裁剪并通过 `backdrop` 采样页面。
  - 自动完成候选 Popup 提升到页面根 `BoxScope` 的 `AutoCompletePopupHost`，不在 `LazyColumn` 子项内绘制。
  - 搜索历史 Popup 提升到页面根 `BoxScope` 的 `SearchHistoryPopupHost`，使用 `GlassDropdownPopup` + `GlassPopupItem`（保留标题与摘要）。
  - 顶栏开启 `progressiveBlur = true`，使用渐进式模糊；右上角 actions 按官方 example 包裹 `Row(horizontalArrangement = Arrangement.spacedBy(8.dp))`。
  - 左上角 About 图标恢复为 `Modifier.size(24.dp)`，与原版 32dp 图框加 4dp 内边距的视觉尺寸一致。
  - 状态收集改为 `collectAsStateWithLifecycle()`。
  - 竖屏 Scaffold 使用零 contentWindowInsets，避免导航栏 inset 与底部 spacer 重复；横向缺口分别在顶栏和列表各消费一次。
  - 横屏左栏使用嵌套 Scaffold + GlassTopAppBar，列表内容在其下全尺寸记录，保证顶栏按钮可采样内容。
- 图标 API 迁移：
  - App：`Settings`、`SearchDevice`。
  - LoginDialog：`Blocklist`、`RemoveContact`、`Rename`。
  - LoginCardView：`Ok`、`Info`。
  - ResultViews：`Copy`、`Download`、`ChevronForward`（替代旧 `Basic.ArrowRight`）。
- 无既有 BottomSheet 使用点，因此没有为了“统一形状”新增或替换 BottomSheet。

## 4. 组件迁移矩阵

| 原有组件/用途 | 迁移结果 | 说明 |
| --- | --- | --- |
| `Scaffold` + `MiuixPopupHost` | 保留 | GlassDialog/GlassDropdownPreference 继续由 Miuix Scaffold host 承载 |
| `TopAppBar` / `SmallTopAppBar` | 已迁移 `GlassTopAppBar` | 竖屏与横屏左栏；共享 `MiuixScrollBehavior` |
| 顶栏 `IconButton`（About、读取本机、系统菜单） | 已迁移 `GlassIconButton` | 28.dp 符号图标；菜单使用 `rememberGlassPopupAnchor` |
| `OverlayIconDropdownMenu` | 已迁移 `GlassIconDropdownMenu` | 锚点、点击清焦点、原三项菜单顺序与选中态保留 |
| `OverlayDialog`（About/登录/退出/设备列表） | 已迁移 `GlassDialog` | 始终组合，通过 `show` 控制并保留离场动画 |
| 弹窗 `TextButton` | 已迁移 `GlassDialogButton` | 登录/更新为 Primary，退出为 Destructive，取消/关闭为 Normal |
| `OverlayDropdownPreference`（Android 版本、地区、运营商、设备列表源） | 已迁移 `GlassDropdownPreference` | 原选中回调、`maxHeight≈280.dp` 与清焦点行为保留 |
| `OverlayListPopup`（自动完成候选） | 已迁移 `GlassPopup` + `GlassPopupItem` | 页面根 BoxScope，锚点取 `boundsInWindow()`，200–288dp 宽、280dp 高、6dp 间距 |
| 弹窗内 `TextField`（账号、密码、验证码） | 已迁移 `GlassTextField` | 账号 Next、密码遮蔽/显隐、Done、2FA 输入与禁用态保留 |
| 弹窗内容（About、登录） | 直接铺在 `GlassDialog` 玻璃表面上 | 不包裹 `GlassCard`，避免额外的白色内层背景和按压高亮内缩白边（对齐 Miuix 官方 example） |
| 设备列表设置弹窗（来源 / 版本） | 合并为同一个 `GlassCard` | 「来源」与「版本」位于同一张卡片内（无间隙连接），两行 `insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)`；版本行在卡片内随来源切换纵向展开 |
| 设备列表设置弹窗（远程/内置切换） | 远程区域整体纵向展开 | 与最初版本一致：切换来源后，版本卡片与「立即更新」在「来源」行下方作为一个整体 `AnimatedVisibility` 展开/收起；底部取消按钮常驻，避免两套按钮重叠 |
| 搜索历史入口触感 | 恢复 `HapticFeedbackType.ContextClick` | 原 `OverlaySpinnerPreference` 打开时触发触感；改为 `BasicComponent` 后丢失，现已在点击打开时补回 |
| 顶栏右上角按钮触感 | 补 `ContextClick` | `GlassIconButton` 自身不带触感；「读取本机」与「设置菜单」点击时均触发，菜单按钮仅在展开时触发（与旧 `OverlayIconDropdownMenu` 一致） |
| 设置菜单项触感 | 补 `Confirm` | rc06 `GlassIconDropdownMenu` 未内置选项触感；三项（高级选项 / 设备列表设置 / 清除查询历史）点击均触发，与旧 `OverlayDropdownPopup` 一致 |
| 普通页面 `TextField`（设备名、代号、系统版本、Rust 运行时、自动完成编辑框） | 保留普通 `TextField`，迁移到 `TextFieldState` | 页面位于不透明 `surface` 上，不是玻璃表面；GlassTextField 仅用于玻璃弹层内部 |
| 结果页复制/下载 `IconButton` | 保留普通 `IconButton` | 内容卡内联操作，不是工具条/玻璃表面入口 |
| 密码显隐 `IconButton` | 保留普通 `IconButton` | 作为 GlassTextField 尾部图标按钮，避免在输入框内再叠加玻璃按钮 |
| 登录卡片触发器 `IconButton` | 保留普通 `IconButton` | 位于普通页面卡片（被 backdrop 记录区域内），避免在采样层内绘制 Glass 表面造成自采样；Dialog 本身已 Glass 化 |
| `Card`（LoginCardView、BasicViews 下拉组） | 保留普通 `Card` | 普通页面内容卡，不应无条件替换为 GlassCard |
| `OverlaySpinnerPreference`（搜索历史） | 已迁移 `GlassDropdownPopup` + 自定义 `SearchHistoryPopupItem` | 页面根 BoxScope 承载；标题（设备名 + 代号）和摘要（地区-运营商-Android 版本-系统版本）**完整换行显示不省略**（rc06 `GlassPopupItem` 固定单行 + 省略号无法关闭）；选中项显示勾选态，点击选择触发 `HapticFeedbackType.Confirm`（与旧 `OverlayDropdownPopup` 一致） |
| `Text` / `Icon` / Divider / Progress / ScrollBar / LazyColumn / `squircleBackground` | 保留 | 无 Glass 一对一替代物，继续为内容与布局原语 |
| 弹窗/列表状态模型、ViewModel、Koin、下载、剪贴板、Toast | 未修改 | 仅调整 UI 状态呈现与回调接线 |

## 5. 关键文件变更

- `gradle/libs.versions.toml`、`app/shared/build.gradle.kts`：rc06 依赖与 Glass 接入。
- `App.kt`：自适应页面宿主、backdrop 采样、Glass 顶栏/按钮/菜单、根级自动完成 Popup、生命周期状态收集、Insets。
- `ui/AboutDialog.kt`：GlassDialog + GlassDialogButton，内容直接铺在玻璃上，保留版本、源码、频道、开源说明与两条链接。
- `ui/LoginDialog.kt`：GlassDialog/GlassTextField/GlassDialogButton；内容直接铺在玻璃上，字段区 `heightIn(max=320.dp)` 独立滚动、主操作区固定；2FA、密码显隐、国际账号/保存密码、登录中禁用和退出确认保留。
- `ui/DeviceListDialog.kt`：GlassDialog + GlassDropdownPreference + GlassDialogButton；内容直接铺在玻璃上，远程/内置源切换、版本显示、刷新状态与禁用逻辑保留。
- `ui/LoginCardView.kt`：透传 backdrop；状态图标迁移 Symbol API；普通页面 Card 保留。
- `ui/BasicViews.kt`：三个字符串下拉迁移 GlassDropdownPreference；输入改为 TextFieldState；透传 autoCompleteState 与 searchHistoryState；搜索历史行改为 BasicComponent + DropdownArrowEndAction，点击打开 GlassDropdownPopup。
- `ui/components/AutoCompleteTextField.kt`：新增 `AutoCompletePopupState` 与 `AutoCompletePopupHost`（页面根 BoxScope）；原过滤规则、选择回写、清焦点与触感反馈保留。
- `ui/components/TextFieldStateSync.kt`：ViewModel String ↔ TextFieldState 同步，外部更新重置光标，本地输入不回写重置。
- `ui/components/SearchHistoryPopup.kt`：新增 `SearchHistoryPopupState` 与 `SearchHistoryPopupHost`（页面根 BoxScope），使用 `GlassDropdownPopup` 与 `GlassPopupItem`（text + summary + selected）。
- `ui/ResultViews.kt`：仅 Symbol 图标 API 改动；全部业务内容与普通 IconButton 保留。
- 五个语言 `strings.xml`：新增 `close` 文案供 About 关闭按钮使用。

## 6. 验证记录

### 6.1 实际执行

| 检查 | 结果 |
| --- | --- |
| 基线 `:android:assembleDebug`（Miuix 0.9.4，补齐本地 Git 基线后） | 通过 |
| rc06 迁移后 `:shared:compileAndroidMain` | 通过，无输入框弃用警告 |
| 迁移后 `:android:assembleDebug` | 通过，Debug APK 约 16.3 MiB |
| `:android:assembleRelease`（开启 R8、资源压缩、AshCrest 签名） | 通过（24m30s，受内存配额与模拟器占资源影响较慢） |
| 样式修复后构建 | `:shared:compileAndroidMain` 通过；`:android:assembleRelease` 通过（11m10s，R8 + lintVitalRelease）；未再启动模拟器 |
| 本次微调后构建（设备列表分组、图标尺寸） | `:shared:compileAndroidMain` 通过；`:android:assembleRelease` 通过（10m54s，R8 + lintVitalRelease）；未启动模拟器 |
| 切换动画修复后构建 | `:shared:compileAndroidMain` 通过；`:android:assembleRelease` 通过（11m26s，R8 + lintVitalRelease）；未启动模拟器 |
| 恢复原展开动画后构建 | `:shared:compileAndroidMain` 通过；`:android:assembleRelease` 通过（8m14s，R8 + lintVitalRelease）；未启动模拟器 |
| 搜索历史触感修复后构建 | `:shared:compileAndroidMain` 通过；`:android:assembleRelease` 通过（8m1s，R8 + lintVitalRelease）；未启动模拟器 |
| 合并卡片后构建 | `:shared:compileAndroidMain` 通过；`:android:assembleRelease` 通过（10m，R8 + lintVitalRelease）；未启动模拟器 |
| 搜索历史文本换行与选中触感修复后构建 | `:shared:compileAndroidMain` 通过；`:android:assembleRelease` 通过（6m17s，R8 + lintVitalRelease）；未启动模拟器 |
| 顶栏与菜单触感修复后构建 | `:shared:compileAndroidMain` 通过；`:android:assembleRelease` 通过（8m25s，R8 + lintVitalRelease）；未启动模拟器 |
| `apksigner verify --verbose --print-certs` | `Verifies`；v2/v3 通过；签名者 `CN=AshCrest`，4096-bit RSA，SHA-256 `7ad797…2aad` |
| `aapt2 dump badging` | package `top.yukonga.updater.kmp`，versionName `1.7.0`，versionCode `17`，minSdk 26，targetSdk 37 |
| :android:dependencies releaseRuntimeClasspath | Miuix 模块全部 `0.9.5-rc06`，无 `0.9.4` |
| API 37.2 模拟器 | 签名 Release APK 已实际安装、冷启动成功，主界面正常渲染；logcat 未见本应用 FATAL EXCEPTION |
| API 37.2 主界面回归 | 已检查首屏截图：Updater 标题、登录状态卡、设备名/系统版本输入、Android 版本/地区下拉组、Submit 均正常，无布局截断或崩溃 |

主界面 Release 截图：`D:\apk\screenshots\updater-release-home.png`。

### 6.2 未能完成的验收项

- 本机仅安装 Android 37.2 系统镜像，没有 API 26 / 32 / 33 设备或镜像，因此低版本安装/启动/弹层/IME/返回手势回归，以及 API 33+ 真机模糊对比度/性能验证未执行。
- 可用模拟器在验证期间被另一个并行任务占用（前台切换到 Payload Extract，影响输入注入），因此设置 Glass 菜单、About/登录/设备弹窗、下拉与自动完成候选 Popup 的点击级视觉/交互回归未能完整完成；这些部分只做了 rc06 源码签名核对、编译、R8 打包和静态接线审查。
- 真机/其他 Android 版本的深色模式、横屏/窄屏、大字体、横屏双栏实际交互和长时间滚动性能未验收。

## 7. 剩余风险与后续建议

1. **低版本运行时风险**：Glass 依赖的 RuntimeShader 在 Android 13 以下不可用；实现采用 rc06 内置 `isRuntimeShaderSupported()` 回退（不透明 containerColor），Manifest 保留 `tools:overrideLibrary="top.yukonga.miuix.blur"`，但这些回退尚未在 API 26/32 真机验证，必须在这些版本补测。
2. **Glass 弹层实际渲染**：源码与编译通过，但共享模拟器下的点击级验证不足；建议交付后在空闲设备上按 About → 登录 → 设备列表 → 下拉 → 自动完成 → 滚动折叠顶栏的顺序做一次回归，重点看 Popup 坐标、键盘避让、快速开关和返回手势。
3. **本轮样式修复未做模拟器验收**：弹窗去卡、搜索历史 `GlassDropdownPopup`、顶栏渐进式模糊、按钮 8dp 间距与按压白边修复仅经过源码核对、编译与 R8 打包，需在真机上确认最终观感。
4. **VersionCode**：当前 APK versionCode=17 为当前分支提交数；若线上已有更高 versionCode，请提升版本号后重新打包。
5. **构建环境内存**：主机 8 GB RAM，在模拟器与 Gradle 并行运行时曾出现守护进程崩溃/启动失败；Release 最终使用 `-Xmx2g --max-workers=2` 构建成功。后续构建建议先关闭模拟器。

## 8. 复现构建

```powershell
# 在项目根目录执行；签名参数来自本机 D:\Android\Key\keystore.properties
$props = @{}
Get-Content 'D:\Android\Key\keystore.properties' | ForEach-Object {
    if ($_ -match '^\s*([^#=]+)=(.*)$') { $props[$matches[1].Trim()] = $matches[2].Trim() }
}
$env:KEYSTORE_PATH   = $props['storeFile']
$env:KEYSTORE_PASS   = $props['storePassword']
$env:KEY_ALIAS       = $props['keyAlias']
$env:KEY_PASSWORD    = $props['keyPassword']

.\gradlew.bat :android:assembleRelease --console=plain --max-workers=2 `
  '-Dorg.gradle.jvmargs=-Xmx2g -Dfile.encoding=UTF-8'
```

产物默认位于 `app/android/build/outputs/apk/release/`，已复制并重命名为 `D:\apk\Updater-v1.7.0-rc06-glass-release.apk`。
