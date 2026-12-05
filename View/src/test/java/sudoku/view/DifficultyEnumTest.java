package sudoku.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import sudoku.model.models.SudokuBoard;
import sudoku.model.solver.BacktrackingSudokuSolver;

class DifficultyEnumTest {
    private static int countEmpty(SudokuBoard board) {
        int empty = 0;
        for (int y = 0; y < 9; y++)
            for (int x = 0; x < 9; x++)
                if (board.getField(x, y).getValue() == 0) empty++;
        return empty;
    }

    @ParameterizedTest
    @CsvSource({"EASY,30", "MEDIUM,50", "HARD,70"})
    void clearsExpectedNumberOfFields(DifficultyEnum difficulty, int expected) {
        SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
        board.solveGame();
        difficulty.clearSudokuFieldsFromSudokuBoardBasedOnDifficulty(board);
        assertEquals(expected, countEmpty(board));
        assertTrue(board.isValidSudoku());
    }
}