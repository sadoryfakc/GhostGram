# GhostGram Plugin System

This document defines the planned plugin format and trust model for GhostGram. The current Android screen is a local catalogue prototype: it stores enabled module names and HTTPS repository URLs, but does not download or execute third-party code yet.

## Goals

- Familiar in-app catalogue with search, categories, plugin details, enable/disable, updates and repositories.
- One plugin identity across versions; semantic version and minimum app/SDK compatibility.
- Visible permissions before install and whenever permissions change.
- Repository index and package integrity checks before installation.
- Safe failure: invalid, incompatible, unsigned/unverified or over-privileged packages never execute.

## Repository index

A repository serves a UTF-8 JSON file named `ghostgram-plugins.json` over HTTPS:

```json
{
  "schema": 1,
  "name": "Community GhostGram Plugins",
  "description": "Community extensions",
  "plugins": [
    {
      "id": "sample_tool",
      "name": "Sample Tool",
      "version": "1.0.0",
      "description": "Example extension",
      "author": "Plugin author",
      "category": ["tools"],
      "min_app_version": "0.1.0",
      "min_sdk_version": "1",
      "package": "plugins/sample_tool.ggp",
      "sha256": "REPLACE_WITH_REAL_SHA256",
      "size": 1234,
      "permissions": ["selected_text"]
    }
  ]
}
```

The example is a schema illustration, not an installable package. A real package must have a real SHA-256 digest and matching metadata.

## Package and metadata

The first supported package target is a ZIP-based `.ggp` archive containing a manifest and resources. The manifest contains stable `id`, `name`, `version`, `author`, `description`, `category`, compatibility bounds, declared permissions and an entry point. The package ID must remain stable between updates.

## Permission model

Initial permissions are deliberately narrow:
- `selected_text`: text the user explicitly selects and passes to a plugin.
- `local_plugin_storage`: a plugin-specific private data directory.
- `theme_customization`: declared theme tokens only.
- `media_user_selected`: media the user explicitly picks.
- `network`: disabled by default; requires a separate explanation and consent.

No permission grants access to passwords, authentication codes, private account databases, arbitrary chats, contacts, hidden presence, or other users' private information. A plugin cannot silently grant itself new permissions.

## Install and update pipeline

1. Accept HTTPS repositories only.
2. Fetch and validate the index schema and metadata size.
3. Display author, version, compatibility, requested permissions and repository trust.
4. Download to a temporary file; enforce size limits.
5. Verify SHA-256 against the index and verify package metadata matches the index.
6. Ask for explicit confirmation before install and before any expanded permissions.
7. Keep the previous version until the new package passes validation.
8. On crash or validation failure, disable the plugin and retain a diagnostic record.

## Runtime architecture

Do not execute arbitrary plugin code in the main app process. The runtime must use a restricted API, per-plugin storage, lifecycle boundaries, timeouts, resource limits and a kill switch. Any future scripting runtime must be isolated and reviewed before it is enabled in release builds.

## Current implementation status

- Implemented: local plugin catalogue prototype, categories, details, enable/disable UI, HTTPS repository URL storage.
- Not implemented yet: remote repository fetching, package import, SHA-256 verification, updates, scripting runtime, sandbox execution and plugin SDK.
- UI state is not proof that a plugin's feature is active. Only advertise a module as active after its implementation is connected and tested.
