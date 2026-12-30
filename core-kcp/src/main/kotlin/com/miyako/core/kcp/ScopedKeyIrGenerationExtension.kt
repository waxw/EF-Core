package com.miyako.core.kcp

import org.jetbrains.kotlin.backend.common.IrElementTransformerVoidWithContext
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.cli.common.messages.CompilerMessageLocation
import org.jetbrains.kotlin.cli.common.messages.CompilerMessageSeverity
import org.jetbrains.kotlin.cli.common.messages.MessageCollector
import org.jetbrains.kotlin.ir.declarations.IrModuleFragment
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.expressions.IrCall
import org.jetbrains.kotlin.ir.expressions.IrConst
import org.jetbrains.kotlin.ir.expressions.IrExpression
import org.jetbrains.kotlin.ir.expressions.impl.IrConstImpl
import org.jetbrains.kotlin.ir.symbols.UnsafeDuringIrConstructionAPI
import org.jetbrains.kotlin.ir.util.getAnnotation
import org.jetbrains.kotlin.ir.util.hasAnnotation
import org.jetbrains.kotlin.ir.visitors.transformChildrenVoid
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.name.Name

private val pluginPackage = FqName("com.miyako.core.kcp")
private val scopedKeyAnnotation = pluginPackage.child(Name.identifier("ScopedKey"))
private val scopedKeyId = CallableId(pluginPackage, Name.identifier("scopedKey"))

@OptIn(UnsafeDuringIrConstructionAPI::class)
internal class ScopedKeyIrGenerationExtension(
  private val messageCollector: MessageCollector,
) : IrGenerationExtension {
  override fun generate(moduleFragment: IrModuleFragment, pluginContext: IrPluginContext) {
    val scopedKeyGetter = pluginContext.referenceProperties(scopedKeyId).singleOrNull()?.owner?.getter?.symbol ?: return

    moduleFragment.transformChildrenVoid(object : IrElementTransformerVoidWithContext() {
      override fun visitCall(expression: IrCall): IrExpression {
        if (expression.symbol != scopedKeyGetter) return super.visitCall(expression)

        val declaration = allScopes.asReversed().firstNotNullOfOrNull { scope ->
          val function = scope.irElement as? IrSimpleFunction ?: return@firstNotNullOfOrNull null
          function.correspondingPropertySymbol?.owner
            ?: function.takeIf { it.hasAnnotation(scopedKeyAnnotation) }
        } ?: return reportInvalidScopedKeyUse(expression)
        val annotation = declaration.getAnnotation(scopedKeyAnnotation) ?: return reportInvalidScopedKeyUse(expression)
        val key = checkNotNull((annotation.getValueArgument(0) as? IrConst<*>)?.value as? String) {
          "Expected a String key for @ScopedKey on ${declaration.name}"
        }

        return IrConstImpl.string(expression.startOffset, expression.endOffset, expression.type, key)
      }

      private fun reportInvalidScopedKeyUse(expression: IrCall): IrCall {
        val fileEntry = currentFile.fileEntry
        val location = if (fileEntry.supportsDebugInfo && expression.startOffset >= 0) {
          val (line, column) = fileEntry.getLineAndColumnNumbers(expression.startOffset)
          CompilerMessageLocation.create(fileEntry.name, line + 1, column + 1, null)
        } else {
          CompilerMessageLocation.create(fileEntry.name)
        }
        messageCollector.report(
          CompilerMessageSeverity.ERROR,
          "scopedKey requires an enclosing function or lambda annotated with @ScopedKey, " +
            "or an accessor of a property annotated with @ScopedKey",
          location,
        )
        return expression
      }
    })
  }
}
