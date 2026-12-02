# Examples

```bash
./gradlew -q run --args="examples/sample.txt"
```

| File | Shows | Output |
|---|---|---|
| `sample.txt` | The sample from the spec | `1 1 E` / `3 3 N LOST` / `2 3 S` |
| `single-point.txt` | A 0 0 grid. Robot 1 falls off and leaves a scent on `0 0`. A scent covers the whole point, so every later move off the grid from there is ignored, whichever way the robot faces. | `0 0 N LOST` / `0 0 N` / `0 0 S` |
| `invalid.txt` | An unknown instruction. Message on stderr, exit code 1. | `Line 6: unknown instruction 'X'` |
