package com.vihaan.tasklens.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CpuStatParserTest {
    @Test
    fun parsesAggregateCounters() {
        val parsed = CpuStatParser.parseAggregate("cpu  100 20 30 400 10 0 0 0 0 0\ncpu0 1 2 3 4")
        assertEquals(560L, parsed?.total)
        assertEquals(410L, parsed?.idle)
    }

    @Test
    fun parsesMinimalFourColumnStatLine() {
        val parsed = CpuStatParser.parseAggregate("cpu  50 10 20 120")
        assertEquals(200L, parsed?.total)
        assertEquals(120L, parsed?.idle)
    }

    @Test
    fun calculatesUsageFromDeltas() {
        val usage = CpuStatParser.usagePercent(CpuCounters(100, 60), CpuCounters(200, 120))
        assertEquals(40f, usage!!, 0.001f)
    }

    @Test
    fun calculatesZeroAndFullUsageBounds() {
        val idleOnly = CpuStatParser.usagePercent(CpuCounters(100, 60), CpuCounters(200, 160))
        assertEquals(0f, idleOnly!!, 0.001f)

        val busyOnly = CpuStatParser.usagePercent(CpuCounters(100, 60), CpuCounters(200, 60))
        assertEquals(100f, busyOnly!!, 0.001f)
    }

    @Test
    fun rejectsMalformedOrInvalidDeltas() {
        assertNull(CpuStatParser.parseAggregate("not cpu data"))
        assertNull(CpuStatParser.parseAggregate("cpu 10 20 30"))
        assertNull(CpuStatParser.parseAggregate("cpu 0 0 0 0"))
        assertNull(CpuStatParser.usagePercent(CpuCounters(100, 60), CpuCounters(100, 60)))
        assertNull(CpuStatParser.usagePercent(CpuCounters(200, 60), CpuCounters(100, 60)))
        assertNull(CpuStatParser.usagePercent(CpuCounters(100, 60), CpuCounters(200, 50)))
    }
    @Test
    fun calculatesAppCpuAsShareOfTotalDeviceCapacity() {
        val usage = CpuStatParser.processUsagePercent(
            previousCpuMillis = 100L,
            currentCpuMillis = 200L,
            previousElapsedMillis = 1_000L,
            currentElapsedMillis = 2_000L,
            processorCount = 4
        )
        assertEquals(2.5f, usage!!, 0.001f)
    }

    @Test
    fun capsAppCpuAtOneHundredPercentAndRejectsInvalidSamples() {
        val usage = CpuStatParser.processUsagePercent(0L, 5_000L, 0L, 1_000L, 2)
        assertEquals(100f, usage!!, 0.001f)
        assertNull(CpuStatParser.processUsagePercent(100L, 90L, 1_000L, 2_000L, 4))
        assertNull(CpuStatParser.processUsagePercent(100L, 200L, 1_000L, 1_000L, 4))
        assertNull(CpuStatParser.processUsagePercent(100L, 200L, 1_000L, 2_000L, 0))
    }

}
