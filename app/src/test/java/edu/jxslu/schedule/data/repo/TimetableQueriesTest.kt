package edu.jxslu.schedule.data.repo

import edu.jxslu.schedule.data.local.CourseColorRow
import edu.jxslu.schedule.data.local.CourseColorUpdate
import edu.jxslu.schedule.data.local.TimetableCandidateRow
import edu.jxslu.schedule.data.local.TimetableKey
import edu.jxslu.schedule.domain.CurrentTimetableRules
import edu.jxslu.schedule.domain.ScheduleCalculator
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimetableQueriesTest {
    @Test
    fun `未设置时先找默认课表而失效的选择回退到排序首张`() {
        val first = TimetableKey(7, "2026-2027-2")
        val default = TimetableKey(1, "2026-2027-1")
        val manual = TimetableKey(4, null)
        val keys = listOf(first, default, manual)
        assertEquals(default, resolveTimetable(keys, null))
        assertEquals(first, resolveTimetable(keys, 99))
        assertEquals(manual, resolveTimetable(keys, 4))
        assertEquals(first, resolveTimetable(listOf(first), null))
    }

    @Test
    fun `空库仍返回默认编号且同一课表更新学期后不沿用旧学期`() {
        assertEquals(TimetableKey(1, null), resolveTimetable(emptyList(), 7))
        val original = TimetableKey(7, "2026-2027-1")
        val updated = original.copy(term = "2026-2027-2")
        assertEquals(original, resolveTimetable(listOf(original), 7))
        assertEquals(updated, resolveTimetable(listOf(updated), 7))
    }

    @Test
    fun `同名取首条判断撞色且只改有改善的那张表`() {
        val rows = listOf(
            CourseColorRow(1, 10, "B", 0),
            CourseColorRow(2, 10, "A", 0),
            CourseColorRow(3, 10, "B", 5),
            CourseColorRow(4, 20, "B", 5),
            CourseColorRow(5, 20, "A", 4),
            CourseColorRow(6, 20, "B", 4),
        )
        assertEquals(listOf(CourseColorUpdate(1, 1), CourseColorUpdate(3, 1)), courseColorChanges(rows))
    }

    @Test
    fun `超过色板容量且重排不能减少撞色时保留原色`() {
        val size = ScheduleCalculator.PALETTE_SIZE
        val rows = (0..size).map {
            CourseColorRow(it.toLong() + 1, 1, "课$it", (it + 2) % size)
        }
        assertTrue(courseColorChanges(rows).isEmpty())
    }

    @Test
    fun `缺失和无效开学日保留学期回退且同学期沿用查询顺序`() {
        val term = "2026-2027-1"
        val candidates = listOf(
            TimetableCandidateRow(9, term, null, null),
            TimetableCandidateRow(5, term, "invalid", 18),
            TimetableCandidateRow(3, term, "2026-09-01", 16),
        ).map { it.toCandidate() }
        assertEquals(CurrentTimetableRules.Candidate(9, term, null, 0), candidates[0])
        assertEquals(CurrentTimetableRules.Candidate(5, term, null, 18), candidates[1])
        assertEquals(3L, CurrentTimetableRules.pick(candidates, LocalDate.of(2026, 9, 7), term))
        assertEquals(9L, CurrentTimetableRules.pick(candidates, LocalDate.of(2027, 1, 1), term))
    }
}
