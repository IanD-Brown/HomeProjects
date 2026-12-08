import org.idb.Day1Solver

class Day1SolverTest : BaseDaySolverTest<Long, Long>(Day1Solver(), 186276, 122120325L, 193050, 134809948L) {
    override fun loadTestData(part: Int) {
        solver.loadData(
            sequenceOf(
                "57",
                        "57",
                        "55",
                        "57",
                        "76",
                        "78",
                        "57",
                        "45",
                        "43",
                        "78",
                        "43",
                        "76",
                        "43",
                        "78",
                        "57",
                        "45",
                        "57",
                        "76",
                        "43",
                        "43",
                        "76",
            )
        )
    }
}