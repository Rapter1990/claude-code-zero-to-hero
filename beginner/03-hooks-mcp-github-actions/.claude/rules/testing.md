---
paths:
  - "src/test/**/*.java"
---
# Test conventions
- Use descriptive test names and arrange-act-assert.
- Unit tests should not load Spring context.
- HTTP tests use MockMvc and assert status plus relevant response fields.
- For a new behavior, observe the intended failing test before implementation when practical.
