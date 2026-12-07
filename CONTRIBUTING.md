# Contributing

* Anything that must behave the same on every version goes in `common/` (plain Java 8, **no Minecraft imports**) with a unit test.
* Platform adapters stay thin: look up entities, render, spawn particles/sounds by calling into `common/`.
* Don't commit machine-specific paths, IDE files, `run/` or `build/`. JDK locations go in your user-level Gradle properties or `JAVA_HOME`.
* Before sending a change: `cd common && ./gradlew test` and build any platform you touched.
