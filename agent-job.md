# Agent Job: Build an Audiobook Assembly App

Build a Kotlin application that assembles multiple audio files into either:

- a single `.m4b` audiobook file, optionally with a `.cue` file for Rockbox-style chapter navigation
- an `.m3u` playlist with relative paths for devices that do not handle `.m4b` well

The app should support ripped audiobook sources where each input file represents one logical chapter segment. Input files may be in one directory or split across disc subdirectories.

This document is written for a future implementation agent. Treat it as the execution contract unless an item is explicitly marked as an open question.

## Primary Goal

The user points the app at a source directory containing audio files. The app discovers, orders, inspects, and transforms the files into a usable audiobook output with sensible chapter names and visible progress.

## Required Stack

- Kotlin
- Spring Boot
- Thymeleaf
- Tailwind CSS

## Runtime Environment

- Must run on macOS and Linux
- `ffmpeg` and `ffprobe` can be assumed to be installed and available on `PATH`

## Delivery Modes

The application must support two entry modes:

- interactive CLI mode
- local web server mode

### Interactive CLI Mode

The CLI should feel modern, readable, and task-oriented. At minimum it must provide:

- colored status output where supported
- a progress indicator for long-running work
- clear step-by-step feedback for discovery, analysis, and output generation
- the ability to run fully from command-line arguments without requiring the web UI

### Web Server Mode

When the user starts the app with a web flag, it should launch a local web server on `http://localhost:4200`.

The web UI should:

- require no authentication
- guide the user through wizard-like setup steps for creating a job
- show current job state
- show progress such as `23/66 files processed`
- support multiple jobs, not just a single in-memory active job

Minimum job states:

- `idle`
- `running`
- `finished`
- `error`

Job state persistence:

- persist job definitions and job states in either SQLite or JSON files
- the implementation may choose either storage approach
- the chosen persistence mechanism should survive application restarts
- if SQLite is used, do not use Hibernate or any ORM layer
- if SQLite is used, prefer raw SQL via Spring `JdbcTemplate`
- do not use Spring Data JPA for SQLite persistence in this project

## Supported Outputs

### Output Type: `m4b`

Generate:

- one `.m4b` file
- one `.cue` file when the selected target requires it

Codec strategy:

- try to preserve original codecs when the input set and container constraints make that feasible
- if stream copy or codec preservation is not feasible, fall back to a standard, compatible output encoding
- the implementation must make this decision explicitly and report which path was taken

Primary target example:

- `rockbox`: generate `.m4b` plus `.cue`

Rockbox rule:

- when the selected target is `rockbox`, generate the `.cue` file alongside the `.m4b`
- chapter titles should be included in the `.cue` output when supported by the implementation format

### Output Type: `m3u`

Generate:

- one `.m3u` playlist
- playlist paths must be relative, not absolute

Primary target example:

- `generic`: generate `.m3u`

## Cover Art

Cover handling is a core requirement.

The app must support an optional user-specified cover image for audiobook generation.

Default cover discovery:

- if the user does not specify a cover explicitly, look for `cover.jpg` or `cover.png`
- search for these files in the source directory first
- if both exist, prefer `cover.jpg` unless the implementation has a strong reason to prefer the other file

Cover usage rules:

- if a usable cover file is found, use it by default for `.m4b` generation
- if no explicit cover file exists, the implementation may fall back to embedded artwork discovered in the input files
- if no cover is available at all, generation should still succeed unless the selected output path strictly requires artwork
- the app should report which cover source was selected

## Supported Input Formats

The source directory may contain common audio formats, including:

- `.mp3`
- `.m4a`
- `.mp4`
- `.ogg`
- `.flac`
- `.wav`

The agent may support more formats if that comes naturally from the implementation, but these formats are the required baseline.

## Source Discovery

The user provides a source directory.

The app must:

- recursively discover supported audio files below that directory
- ignore non-audio files such as `.DS_Store`
- support both flat layouts and disc-per-folder layouts
- produce a deterministic processing order

Examples of valid source layouts:

- a flat directory of files like `01 - Kapitel 1 (Part 1).ogg`
- nested directories like `CD1/...`, `CD2/...`, etc.

## Ordering Rules

Correct ordering is critical.

The app must establish a stable file order using the following priority:

1. parse structured disc and track information from metadata if available
2. otherwise parse disc and track information from the filename if available
3. otherwise fall back to natural-sort ordering of the relative file path

Implementation guidance:

- natural sorting must handle values such as `2` before `10`
- when disc numbers are present, they should sort before track numbers
- when no disc number exists, treat all files as belonging to a single disc
- the resulting order must be deterministic even when metadata is incomplete

## Chapter Naming Rules

Each input file contributes one chapter marker in the final result.

The chapter title should be derived as follows:

1. prefer metadata extracted via `ffprobe`
2. if metadata is missing or unusable, derive a readable title from the filename

### Naming Heuristics

The implementation should extract the shortest useful listener-facing title while preserving disambiguation when needed.

Examples:

- metadata title `Buchstabensuppe` should become `Buchstabensuppe`
- metadata title `Kapitel 5 - Gebunden (Part 3 - Rotkäpchen kommt mit an Board)` should become `5.3 - Rotkäpchen kommt mit an Board`

Rules:

- if a title is already clean and human-readable, use it directly
- if a title contains chapter and part structure, preserve a short prefix like `<chapter>.<part> - <title>`
- if only filename structure is available, infer a readable title from the filename
- strip file extensions and obvious transport text like `Disc 4 - 05 -`
- avoid overly verbose chapter names in the final output

The goal is easy navigation while listening, not preservation of raw source strings.

## Configuration Inputs

The app must allow job definition via:

- CLI parameters
- a `job.yml` file

Required CLI parameters:

- `target` with values `rockbox` or `generic`
- `sourceDir`
- `targetDir`

Required CLI capabilities:

- `cover`
- `jobFile`
- `web`
- `dryRun`
- `overwrite`

CLI guidance:

- these may be implemented as long-form flags, positional arguments, or a conventional Spring Boot CLI style
- the exact syntax may be chosen by the implementation agent, but all of these capabilities must exist
- `cover` must allow the user to specify an explicit cover image path
- `jobFile` must allow the user to load a `job.yml`
- `web` must start the local web server mode
- `dryRun` must execute planning without writing final outputs
- `overwrite` must allow replacing existing generated files

Minimum configuration fields:

- source directory
- output type
- output target profile if applicable
- output location or output base name
- mode selection where necessary

Defaults:

- default output filename for audiobook output is `output.m4b`
- when generating playlist output, use a matching sensible default such as `output.m3u`
- if `overwrite` is not explicitly enabled, existing target files should cause a safe failure with a clear error message

Define and document precedence clearly in the implementation. Unless the user specifies otherwise, use:

- CLI arguments override `job.yml`

## Processing Pipeline

The app should be structured around a clear pipeline:

1. validate configuration
2. discover input files
3. discover cover art and inspect files with `ffprobe`
4. derive ordering and chapter metadata
5. build a job plan
6. present or log a dry-run preview when requested
7. execute output generation
8. report progress and final results

The plan should be representable as domain objects so both CLI and web flows can use the same backend logic.

Dry-run and preview behavior:

- the app should support a dry-run mode that performs discovery, inspection, ordering, naming, and output planning without writing final outputs
- dry-run output should include discovered files, final order, derived chapter names, selected cover, codec strategy, and planned output paths
- the web flow should expose a review step before execution so the user can inspect the planned result

## Architecture Requirements

Use SOLID principles and keep the design modular.

Preferred architectural boundaries:

- discovery layer for file enumeration
- metadata layer for `ffprobe` integration and parsing
- cover discovery and selection layer
- chapter/title normalization layer
- output generation layer for `.m4b`, `.cue`, and `.m3u`
- shared job orchestration layer
- CLI adapter
- web adapter

Avoid coupling UI behavior to media-processing internals.

## Spring Requirements

Use standard Spring Boot mechanisms and conventions.

Guidance:

- keep framework usage conventional
- do not introduce unnecessary libraries
- prefer simple Spring configuration over custom infrastructure
- keep the media-processing core testable outside the web layer
- do not use Hibernate for persistence in this project
- do not use Spring Data JPA for persistence in this project
- if relational persistence is chosen, keep data access explicit and query-driven rather than ORM-driven

Operational requirements:

- external process execution for `ffmpeg` and `ffprobe` should have explicit error handling and sensible timeouts
- keep structured logs for job lifecycle events and external command failures
- handle paths with spaces and non-ASCII characters correctly on macOS and Linux
- define a temp-file strategy and clean up temporary artifacts after success or failure where practical

## Test Expectations

Write tests for the important classes and logic.

At minimum, cover:

- file discovery behavior
- ordering rules
- title extraction and normalization
- cover discovery and cover selection precedence
- configuration precedence
- output planning logic
- job state transitions where applicable
- overwrite protection behavior
- dry-run planning behavior

Prefer unit tests for parsing and orchestration logic. Use focused integration tests only where they add clear value.

## Non-Goals

Unless required to make the core app work, do not spend time on:

- authentication or user accounts
- remote deployment
- distributed job execution
- deep media-library features beyond the stated output types
- large-scale media library management features unrelated to single-job audiobook assembly

## Acceptance Criteria

The implementation is acceptable when all of the following are true:

- a user can point the app at a directory tree of ripped audiobook audio files
- the app discovers files recursively and ignores irrelevant files
- the app derives a deterministic chapter order
- the app extracts chapter names from metadata when possible
- the app falls back to readable filename-derived names when metadata is missing
- the app can generate a valid `.m3u` playlist with relative paths
- the app can generate a single `.m4b` output
- the app can generate a `.cue` file for the Rockbox-oriented target
- the app uses a user-provided cover when specified
- the app automatically uses `cover.jpg` or `cover.png` from the source directory when present and no explicit cover was provided
- the app reports which cover source was selected
- the app supports dry-run planning without writing final output files
- the app fails safely when target files already exist and overwrite was not requested
- the CLI shows useful progress during long-running work
- the web UI is available on `http://localhost:4200` in web mode
- the web UI supports wizard-style setup, a review step, and job status and progress
- the web mode supports multiple persisted jobs
- the implementation includes meaningful automated tests

## Required Execution Strategy For The Future Agent

Do not implement this in one undifferentiated pass. Split the work into phases and delegate parallelizable work to multiple sub-agents.

### Phase Plan

Implement in this order:

1. discovery and planning
2. domain and pipeline implementation
3. output generators
4. CLI experience
5. web workflow and job status UI
6. verification, hardening, and documentation

Each phase must end with:

- working code for that slice
- tests for that slice
- a quick validation pass before moving on

### Mandatory Multi-Agent Delegation

The future implementation agent should explicitly spawn multiple sub-agents after it has enough local context to assign clear ownership.

At minimum, split work across these tracks when practical:

- Agent A: media discovery, metadata extraction, ordering, title normalization
- Agent B: output generation for `.m4b`, `.cue`, `.m3u`, and cover integration
- Agent C: delivery surfaces, meaning CLI UX plus web controller/UI flow
- Agent D: tests for parser and orchestration logic, if parallel work capacity is available

Rules for delegation:

- each sub-agent must own a clear, mostly disjoint file set
- the main agent must keep orchestration and final integration local
- do not delegate the immediate blocking architecture decision if the next step depends on it
- do not have multiple agents edit the same file unless coordination is unavoidable
- after delegated work returns, review and integrate rather than blindly accepting it

### Suggested Implementation Sequence

Start locally by defining:

- package structure
- domain model
- job configuration model
- pipeline interfaces

Then delegate bounded work in parallel:

- one agent can implement metadata parsing and chapter-name normalization
- one agent can implement output writers and ffmpeg command construction
- one agent can implement web flow and CLI presentation on top of shared services

The main agent should then:

- integrate the returned changes
- resolve interface mismatches
- add missing tests
- run verification

## Remaining Agent Guidance

At this point the main behavioral decisions are defined. If small implementation details remain unclear during coding, prefer the simplest approach that is consistent with this document and record the assumption in code comments or README notes.
