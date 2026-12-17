package com.vihaan.tasklens.data

data class CpuCounters(
    val total: Long,
    val idle: Long
)

object CpuStatParser {
    /** Parses the aggregate `cpu` line from /proc/stat. Returns null for malformed input. */
    fun parseAggregate(text: String): CpuCounters? {
        val line = text.lineSequence().firstOrNull { it.startsWith("cpu ") } ?: return null
        val tokens = line.trim().split(Regex("\\s+")).drop(1)
        if (tokens.size < 4) return null
        val values = tokens.map { it.toLongOrNull() ?: return null }
        // Linux guest and guest_nice are already included in user and nice.
        val total = values.take(8).sum()
        val idle = values[3] + (values.getOrNull(4) ?: 0L)
        if (total <= 0L || idle > total) return null
        return CpuCounters(total, idle)
    }

    /** Calculates this app process's share of total device CPU capacity from process CPU time. */
    fun processUsagePercent(
        previousCpuMillis: Long,
        currentCpuMillis: Long,
        previousElapsedMillis: Long,
        currentElapsedMillis: Long,
        processorCount: Int
    ): Float? {
        val cpuDelta = currentCpuMillis - previousCpuMillis
        val elapsedDelta = currentElapsedMillis - previousElapsedMillis
        if (cpuDelta < 0L || elapsedDelta <= 0L || processorCount <= 0) return null
        return ((cpuDelta.toDouble() / elapsedDelta.toDouble() / processorCount) * 100.0)
            .toFloat().coerceIn(0f, 100f)
    }

    fun usagePercent(previous: CpuCounters, current: CpuCounters): Float? {
        val totalDelta = current.total - previous.total
        val idleDelta = current.idle - previous.idle
        if (totalDelta <= 0L || idleDelta < 0L || idleDelta > totalDelta) return null
        return (((totalDelta - idleDelta).toDouble() / totalDelta.toDouble()) * 100.0)
            .toFloat().coerceIn(0f, 100f)
    }
}
