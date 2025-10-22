# Connect4 — Minimax Agent (minmaxag.java)

## Overview

This folder contains a Java implementation of a Connect Four AI agent. The agent is implemented in `minmaxag.java` and uses a depth-limited minimax search with alpha-beta pruning and a simple heuristic evaluator to select moves.

## Implementation

- A 6-row by 7-column Connect Four board representation.
- A `minmaxag` class that exposes a single public method:
  - `int move(String S)` — accepts a flattened board string and returns a best-move index.
- Minimax search with alpha-beta pruning to prune branches.
- A sliding-window heuristic evaluator that scores every possible 4-cell window (horizontal, vertical and both diagonals).
- Terminal detection for wins and ties.

##### Key implementation details:

- Board encoding: 6 rows × 7 columns (42 cells). The board is expected as a single `String` of length 42 where characters are concatenated row-by-row from top to bottom. The expected characters are:
  - `'O'` for the agent's pieces
  - `'X'` for the opponent's pieces
  - `'_'` for empty cells
- Agent representation: the minimax agent plays as `'O'`. The recursive search alternates between agent (`'O'`) and opponent (`'X'`).
- Default search depth: 8 (set by `max_depth` in `minmaxag`).
- Heuristic scoring: for each 4-cell window, the evaluator awards/penalizes points based on the counts of agent/opponent pieces and empties:
  - 4 in a row (agent): +1000
  - 3 agent + 1 empty: +50
  - 2 agent + 2 empty: +10
  - 1 agent + 3 empty: +1
  - Symmetric negative scores apply for the opponent (e.g., opponent 4 in a row = -1000).
- Move generation: the agent considers every non-full column and simulates a piece falling to the lowest empty row in that column.
- Return value: `move(String S)` returns an integer index that identifies the chosen cell in the flattened board. The mapping used is `index = row * 7 + col` (row 0 is the top-most row, column 0 is left-most). To convert between index/row/col:
  - `int col = index % 7;`
  - `int row = index / 7;`

## Try it yourself

From the `Connect4` folder:

1. Compile source files:

```bash
javac *.java
```

2. Run the main game (if provided) or integrate `minmaxag` into your own runner.

If the provided project contains a main GUI or CLI driver (for example `Connect4.java`), run it with:

```bash
java Connect4
```

If you want to call the agent from your own Java code, use the following pattern:

```java
minmaxag agent = new minmaxag();
String board = "__________________________________________"; // 42 underscores for an empty board
int bestIndex = agent.move(board);
int bestCol = bestIndex % 7;
int bestRow = bestIndex / 7;
```

Note: the agent assumes it is the agent's turn (it will place an `'O'` during simulation).

## Minimax

Minimax is a recursive adversarial search algorithm used for two-player zero-sum games. The algorithm explores the game tree to a specified depth and assumes both players play optimally:

- Max nodes (the agent) choose moves that maximize the evaluation score.
- Min nodes (the opponent) choose moves that minimize the evaluation score.

**Alpha-beta** pruning is an optimization that reduces the number of nodes the algorithm evaluates by keeping track of the best already-explored options along the path (alpha for the maximizer and beta for the minimizer). If a node cannot possibly influence the final decision (because its value would be worse than a previously examined option), that node's subtree is pruned.

In this implementation:

- The search alternates between agent (maximizer, `'O'`) and opponent (minimizer, `'X'`).
- The search stops at a fixed depth or on terminal states (win/tie).
- The heuristic evaluator scores non-terminal states based on the number and configuration of pieces in every 4-cell window.

## Notes, limitations and possible improvements

- The evaluator is relatively simple. It scores local 4-cell windows independently and sums them; it does not use more advanced positional factors (e.g., center column weighting) or pattern databases.
- `max_depth` is a private field set to 8. For deeper searches consider using iterative deepening and a timeout mechanism to make the agent responsive.
- Performance can be significantly improved by:
  - Move ordering heuristics (try center and near-center columns first).
  - A transposition table (hash table) to avoid re-evaluating previously seen board states.
  - Using a bitboard representation for faster move generation and evaluation.
  - Parallelizing move evaluation.
- The agent always simulates placing `'O'` for its own moves. If integrating into a larger framework where roles vary, update the code accordingly.
