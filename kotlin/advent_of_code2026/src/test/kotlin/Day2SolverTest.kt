import org.idb.Day2Solver

class Day2SolverTest : BaseDaySolverTest<Long, Long>(Day2Solver(), 30, 3268L, 103, 5575L) {
    override fun loadTestData(part: Int) {
        solver.loadData(
            if (part == 1)
            sequenceOf(
                "vbgyor",
            )
            else
            sequenceOf("roygbvroygbvroygbv")
        )
    }
}