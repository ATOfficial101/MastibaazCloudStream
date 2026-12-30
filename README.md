# Mastibaaz CloudStream Extension

CloudStream metadata/catalog provider for Mastibaaz.

## Features
- Latest catalog listing
- Category listings: Hollywood, Movies, Tollywood, Bollywood, Punjabi, WWE, and Web Series
- Search by title
- Poster metadata where available
- Category pagination where the site exposes a next-page link

## Scope
This extension is metadata-only. It reads catalog titles and poster metadata for display. It does not extract or expose video streams, iframe sources, download URLs, or third-party playback servers.

## Build
A push to `master` or `main`, or a manual workflow dispatch, runs the GitHub Actions build. The generated `.cs3` plugin is uploaded as a workflow artifact.
