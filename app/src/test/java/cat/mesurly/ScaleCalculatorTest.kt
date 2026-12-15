package cat.mesurly

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class ScaleCalculatorTest {
    private fun n(value: String) = BigDecimal(value)

    @Test
    fun calculatesScaleAcrossDifferentUnits() {
        assertEquals(0, n("100").compareTo(ScaleCalculator.scale(
            n("2"), ScaleCalculator.Unit.CM, n("2"), ScaleCalculator.Unit.M)))
    }

    @Test
    fun calculatesDrawingInSelectedUnit() {
        assertEquals(0, n("20").compareTo(ScaleCalculator.drawing(
            n("100"), n("2"), ScaleCalculator.Unit.M, ScaleCalculator.Unit.MM)))
    }

    @Test
    fun calculatesRealMeasurementInSelectedUnit() {
        assertEquals(0, n("2").compareTo(ScaleCalculator.real(
            n("100"), n("20"), ScaleCalculator.Unit.MM, ScaleCalculator.Unit.M)))
    }

    @Test
    fun supportsEnlargementAndFractionalResults() {
        assertEquals(0, n("0.5").compareTo(ScaleCalculator.scale(
            n("4"), ScaleCalculator.Unit.CM, n("2"), ScaleCalculator.Unit.CM)))
        assertEquals(0, n("0.25").compareTo(ScaleCalculator.real(
            n("0.5"), n("0.5"), ScaleCalculator.Unit.M, ScaleCalculator.Unit.M)))
    }
}
