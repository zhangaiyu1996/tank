# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
# Build the project
./gradlew build

# Run tests
./gradlew test

# Run a specific test class
./gradlew test --tests "com.example.MyTestClass"

# Run a specific test method
./gradlew test --tests "com.example.MyTestClass.testMethodName"

# Clean build artifacts
./gradlew clean

# Compile without running tests
./gradlew compileJava
```

## Project Info

- **Language**: Java 8
- **Build Tool**: Gradle 8.14.3 with Kotlin DSL
- **Test Framework**: JUnit 5 (Jupiter)
- **Group ID**: `cn.com.zhangaiyu.dagger`
- **Project Name**: `tank`

## Project Structure

```
src/
├── main/java/     # Production code
└── test/java/     # Test code
```