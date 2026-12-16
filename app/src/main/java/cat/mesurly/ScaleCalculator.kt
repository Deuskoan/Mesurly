package cat.mesurly

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

internal object ScaleCalculator {
    enum class Unit(val metres: BigDecimal) {
        M(BigDecimal("1")), CM(BigDecimal("0.01")), MM(BigDecimal("0.001"))
    }

    private val precision = MathContext.DECIMAL64

    fun scale(drawing: BigDecimal, drawingUnit: Unit, real: BigDecimal, realUnit: Unit): BigDecimal =
        rounded(real.multiply(realUnit.metres).divide(drawing.multiply(drawingUnit.metres), precision))

    fun drawing(scale: BigDecimal, real: BigDecimal, realUnit: Unit, drawingUnit: Unit): BigDecimal =
        rounded(real.multiply(realUnit.metres).divide(scale.multiply(drawingUnit.metres), precision))

    fun real(scale: BigDecimal, drawing: BigDecimal, drawingUnit: Unit, realUnit: Unit): BigDecimal =
        rounded(drawing.multiply(drawingUnit.metres).multiply(scale).divide(realUnit.metres, precision))

    private fun rounded(value: BigDecimal): BigDecimal = value.setScale(2, RoundingMode.HALF_UP)
}
