package ui.components

import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Blocklist
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.RemoveContact
import top.yukonga.miuix.kmp.icon.symbol.Rename
import top.yukonga.miuix.kmp.icon.symbol.SearchDevice
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.toImageVector

internal object AppSymbols {
    val Blocklist by lazy { MiuixIcons.Symbol.Blocklist.toImageVector() }
    val ChevronForward by lazy { MiuixIcons.Symbol.ChevronForward.toImageVector() }
    val Copy by lazy { MiuixIcons.Symbol.Copy.toImageVector() }
    val Download by lazy { MiuixIcons.Symbol.Download.toImageVector() }
    val Info by lazy { MiuixIcons.Symbol.Info.toImageVector() }
    val Ok by lazy { MiuixIcons.Symbol.Ok.toImageVector() }
    val OkMax by lazy { MiuixIcons.Symbol.Ok.toImageVector(weight = SymbolWeights.Max) }
    val RemoveContact by lazy { MiuixIcons.Symbol.RemoveContact.toImageVector() }
    val Rename by lazy { MiuixIcons.Symbol.Rename.toImageVector() }
    val SearchDevice by lazy { MiuixIcons.Symbol.SearchDevice.toImageVector(defaultSize = 28.dp) }
    val Settings by lazy { MiuixIcons.Symbol.Settings.toImageVector(defaultSize = 28.dp) }
}
