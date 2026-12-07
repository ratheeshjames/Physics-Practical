# Changelog

All notable changes to **Physics Practical** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.0.0] - 2026-12-06

### Added
- Offline-first Kerala State DHSE Plus Two Physics Practical (40 Marks) grading engine backed by Room SQLite.
- Braun / Swiss Laboratory Instrument UI built purely on Jetpack Compose Foundation (zero Material 3) with Dark Mode enabled by default and Light Mode toggle.
- 11-slot integer-only rubric grading (`Exp 1: 18`, `Exp 2: 18`, `Record: 4`) with color-coded min-to-max tactile integer keypad popups and haptic feedback.
- Exam Dashboard with inline quick-grading popups on rubric icon blocks, pulsing next-to-evaluate frontier cue, floor-triage filter chips, live name/roll search, compact at-a-glance ledger mode, and `FLAG_KEEP_SCREEN_ON`.
- Non-Linear Student Grader with `PREV`/`NEXT` switcher, student jump dropdown, absentee locking (`ABS`), and pinned bottom return-to-dashboard dock.
- Post-creation editing for exam details (batch name, institution, date) and student details (full name, attendance status).
- Flexible batch cloning supporting both metadata-only clones and cloning with the full student roster (blank `0/11` evaluations with no marks copied).
- Single-page A4 vector PDF export engine with 5 selectable templates and `FileProvider` open/share integration.
- Automated GitHub Actions CI & Release workflows for JVM/Robolectric tests, signed Release APKs, Debug APKs, and SHA-256 checksums.
