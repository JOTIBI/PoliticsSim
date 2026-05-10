# Changelog

All notable changes to this project will be documented in this file.

## [0.1.0] - 2026-05-10

### Added
- Initial Paper plugin foundation for `PoliticsSim` with modular bootstrap and service registry.
- Configuration and language system with English default and German translations.
- SQLite database manager and initial schema migration for core simulation tables.
- `politics` command with `status` and `reload` subcommands.
- Embedded Javalin webserver with `GET /api/version` and `GET /api/state`.
- Static dashboard assets that only render real API data and empty states.
- Plugin metadata and baseline project build structure.
