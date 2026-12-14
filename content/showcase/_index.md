---
title: Shortcodes
description: Every shortcode of the site, with its parameters, its source and how it renders.
ordering:
  - alert
  - anchor
  - arcade
  - badge
  - button
  - check-validator
  - code-toggle
  - icon
  - img
  - include-code
  - include-file
  - platform-toggle
  - ref-relref
  - swagger-ui
  - table
  - var
  - youtube
---

Every shortcode of the site, with its parameters, its source and how it renders: one page per shortcode, named after it.

This section only exists outside production builds. `hugo server` and `./bin/entrypoint.sh server` show it, `./bin/entrypoint.sh generate` and the published site do not (see the `cascade` in `hugo.yaml`).
The `home-*` shortcodes are left out: only the home page uses them.
