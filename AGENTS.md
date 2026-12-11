# AGENTS.md

This file tells AI coding agents how to work in the Processing repository. Human contributors should start with [CONTRIBUTING.md](./CONTRIBUTING.md) and [BUILD.md](./BUILD.md).

## AI usage policy

Processing does not accept fully AI-generated contributions. A human contributor must understand every change, be able to explain it, and take responsibility for it.

When you help a contributor:

- Help them understand the code, the issue, and the error messages. Do not make design decisions for them.
- Before you write code for an issue, confirm that the issue is open, that a maintainer approved an approach, and that the contributor is assigned to it. If someone else is assigned, tell the contributor and stop. [CONTRIBUTING.md](./CONTRIBUTING.md) explains the reasons.
- Keep changes small and focused. Maintainers review by hand.
- Do not open pull requests, post issue comments, or push to the contributor's fork unless they ask you to.
- Remind the contributor to name the AI tools they used in the pull request description.

## Branches

- `main` is Processing 5.0. New features and 5.0 work go here.
- `4.x` is Processing 4. Bug fixes for Processing 4 go here.

## Repository layout

| Path | Contents |
|:--|:--|
| `core/` | The sketch runtime: `PApplet`, `PGraphics`, renderers in `core/src/processing/{awt,opengl,webgpu}`. Published to Maven Central as `org.processing:core`. |
| `core/examples/` | Runnable example sketches for testing `core` changes without the PDE. |
| `core/different/` | macOS native helper. CI rebuilds `libDifferent_*` from `different.m`. Do not edit the binaries. |
| `java/` | Java mode. Compiles and runs `.pde` sketches. |
| `java/preprocessor/` | ANTLR-based `.pde` to `.java` preprocessor. |
| `java/libraries/` | Bundled libraries: `dxf`, `io`, `net`, `pdf`, `serial`, `svg`. |
| `app/` | The PDE (editor). Entry point is `app/src/processing/app/Base.java`. |
| `app/ant/` | Java equivalents of Kotlin classes, used by the legacy Ant build. |
| `libprocessing/` | Git submodule from [processing/libprocessing](https://github.com/processing/libprocessing). Rust native library behind the WebGPU renderer. |
| `buildSrc/`, `gradle/plugins/` | Gradle build logic. |

`core` depends on nothing in this repo. `java` and `app` depend on `core` and on each other.

## Setup

- JDK 25 (Temurin). `gradle/gradle-daemon-jvm.properties` requests it.
- Rust from [rustup](https://rustup.rs/). The `core` build calls `cargo` to build `libprocessing`.
- Submodules. Run `git submodule update --init --recursive` if `libprocessing/` is empty. The build fails without it.

## Commands

Run these from the repository root.

```bash
./gradlew build                 # compile and test everything
./gradlew test                  # all tests (this is what CI runs)
./gradlew :core:test            # one module: :core, :java, :app
./gradlew :core:test --tests processing.core.PVectorTest
./gradlew run                   # launch the PDE
./gradlew package               # installers in app/build/compose/binaries
```

To test a `core` change without the PDE, run a sketch from `core/examples/src/` in your IDE. To test the CLI, use `app/test/processing/app/CLITest`.

Before you call a change done, run the tests for each module you touched. For `core` and renderer changes, also run an affected sketch and look at the output. For PDE changes, launch the PDE with `./gradlew run` and exercise the change.

## Conventions

- Write new code in Kotlin. Do not convert existing Java to Kotlin unless the task asks for it.
- New PDE UI uses Jetpack Compose. Swing components get replaced one at a time, not rewritten wholesale.
- Follow the [style guidelines](https://github.com/processing/processing/wiki/Style-Guidelines). Match the formatting of the file you edit.
- A new graphics function must work in every renderer Processing ships and on macOS, Windows, and Linux. Most new features start as a library. See "Adding New Features" in [CONTRIBUTING.md](./CONTRIBUTING.md).
- Code folding, refactoring tools, and symbol navigation in the editor are out of scope.
- Do not refactor code the task does not need. Unrelated cleanup makes a pull request harder to review.
- Change `libprocessing/` through a pull request to the libprocessing repository, then bump the submodule here.
