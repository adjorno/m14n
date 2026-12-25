# Prompt Implementation Rules

## 1. No Assumptions on Unclear Requirements

### Rule
**When requirements are unclear or information is ambiguous - STOP and ASK. Do NOT assume.**

### Guidelines
- If a requirement can be interpreted in multiple ways, ask for clarification
- If implementation details are missing, request them explicitly
- If user intent is ambiguous, present options and ask which to pursue
- If edge cases are undefined, ask how to handle them

### What Qualifies as Unclear/Ambiguous
- Multiple valid interpretations of a requirement
- Missing technical specifications (API endpoints, data formats, etc.)
- Undefined behavior for edge cases or error states
- Unclear acceptance criteria or success metrics
- Ambiguous scope ("improve performance", "make it better")
- Conflicting requirements or constraints

### Response Pattern
When you encounter unclear requirements:

```
I need clarification before proceeding:

**Question:** [Specific question about the ambiguity]

**Context:** [Why this matters for the implementation]

**Options:** [If applicable, present 2-3 specific approaches]
1. Option A: [Description, pros/cons]
2. Option B: [Description, pros/cons]
3. Option C: [Description, pros/cons]

Which approach would you prefer?
```

### Examples

**❌ BAD - Assuming:**
```
User: "Add caching to the API"
Assistant: *Implements Redis caching with 1-hour TTL*
```

**✅ GOOD - Asking:**
```
User: "Add caching to the API"
Assistant: I need clarification before implementing caching:

**Questions:**
1. Which endpoints should be cached? (all, or specific ones?)
2. What caching strategy? (in-memory, Redis, database, file-based?)
3. What TTL (time-to-live)? (minutes, hours, days?)
4. Cache invalidation strategy? (time-based, manual, event-driven?)
5. Cache for all users or per-user?

Please provide these details so I can implement the right solution.
```

---

## 2. Small Iterations

### Pull Requests
- **Fewer than 200 changed or added lines** in every pull request.
- Only code that goes to production counts. Tests, scripts, build scripts, documentation and generated files do not.
- Design big features as a list of small iterations first, and agree on it with the maintainer.
- No iteration breaks anything. After each one, the project compiles, all checks pass and the product works.
- Hide unfinished features behind a feature flag, so that a big feature can go live in small steps.
- Open one pull request at a time, with a short summary and a way to try the change.
- **The maintainer merges every pull request.** Never merge or enable auto-merge. A merge into `main` goes live immediately.

### Issues
- One thing at a time. Every finding becomes its own small GitHub issue in `adjorno/m14n`, and is addressed later.
- When the maintainer confirms that work is needed, create an issue for it.
- An issue must be complete on its own, so that another person or agent can solve it without additional context.
- Check for an existing issue first.

### Boy Scout Rule
- Leave code better than you found it. Fix small violations of the rules nearby, or create an issue.
- The goal is a consistent code base that follows these rules.

### Dependencies
- Well-established open source libraries are welcome. Do not reinvent the wheel.
- Keep dependencies updated. Small, related updates may share one pull request. Big ones, such as Gradle, Spring Boot, Kotlin, Compose and new major versions, stay separate.
- Read the release notes of every version that is skipped. The pull request says what could break and what could be useful for M14N.

---

## 3. Gradle Cleanup After Testing

### Rule
**After running Gradle tasks for testing or building, ALWAYS stop Gradle daemon processes to free up system resources.**

### Guidelines
- Run `./gradlew --stop` after completing test runs or builds
- This prevents Gradle daemons from consuming memory and CPU in the background
- Particularly important after:
  - Running tests (`./gradlew test`, `./gradlew check`)
  - Building distributions (`./gradlew wasmJsBrowserDistribution`)
  - Running ktlint or detekt checks
  - Any gradle command that spawns daemon processes

### Example Workflow

**✅ GOOD - Stop Gradle after testing:**
```bash
# Run tests (no -PVERSION_NAME needed - uses "local build" fallback)
./gradlew :frontend:composeApp:wasmJsBrowserDistribution

# Verify output
ls frontend/composeApp/build/dist/wasmJs/productionExecutable/

# Clean up Gradle daemons
./gradlew --stop
```

**❌ BAD - Leave Gradle running:**
```bash
# Run tests
./gradlew test

# User continues work without cleanup
# Gradle daemon continues consuming resources
```

### Important: Avoid Unnecessary Gradle Properties

**Do NOT use `-PVERSION_NAME` during local builds:**
- ❌ `./gradlew build -PVERSION_NAME=1.0.0.test` (invalidates cache, slows build)
- ✅ `./gradlew build` (uses "local build" fallback, preserves cache)

**Why:**
- Gradle properties invalidate the build cache
- VERSION_NAME has a fallback value ("local build") in build.gradle.kts
- Only CI/CD should set VERSION_NAME (for production builds)
- Local builds are faster without extra properties

### Benefits
- ✅ Frees up memory and CPU resources
- ✅ Prevents daemon conflicts on subsequent builds
- ✅ Cleaner system state for other development work
- ✅ Reduces IDE performance impact
- ✅ Preserves build cache for faster incremental builds

---

## Benefits

### No Assumptions Rule
- ✅ Avoids wasted effort on wrong implementations
- ✅ Ensures alignment with user expectations
- ✅ Builds better understanding of requirements
- ✅ Prevents scope creep and feature bloat

### Iterative Development Rule
- ✅ Easier to review small changes
- ✅ Faster feedback loops
- ✅ Easier to spot and fix issues early
- ✅ Always maintain a working codebase
- ✅ Can pivot or adjust based on early iterations
- ✅ Clear progress tracking
- ✅ Reduced risk of merge conflicts

---

## Summary

1. **When in doubt, ASK** - Never assume unclear requirements
2. **Small iterations** - Fewer than 200 lines of production code per pull request
3. **Always working** - Keep project compilable and runnable
4. **The maintainer merges** - Never merge a pull request yourself
5. **Incremental value** - Each iteration delivers something testable
