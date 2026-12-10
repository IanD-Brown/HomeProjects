import org.idb.Day3Solver

class Day3SolverTest : BaseDaySolverTest<Long, Long>(Day3Solver(), 5, 327L, 196, 1242L) {
    override fun loadTestData(part: Int) {
        solver.loadData(
            if (part == 1)
            sequenceOf(
                "#.#.#",
                        ".....",
                        "#.#.#",
                        ".....",
                        "#.#.#",
            )
            else
            sequenceOf(
                "#######",
                        "#######",
                        "#######",
                        "#######",
                        "#######",
                        "#######",
                        "#######")
        )
    }
}