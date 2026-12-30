# Mastibaaz CloudStream Extension

Development starter for a CloudStream metadata provider targeting https://mastibaaz.com/.

## Current status
- CloudStream Gradle project skeleton
- GitHub Actions build workflow
- Provider registration
- Search and category parsing are not implemented yet; the site's current HTML must be inspected first.

This project is intended to expose catalog metadata and only authorized playback sources. It does not implement scraping or playback of unauthorized streams.

## Build
A push to `master` or `main`, or a manual workflow dispatch, runs the GitHub Actions build. The generated `.cs3` file is uploaded as a workflow artifact.
