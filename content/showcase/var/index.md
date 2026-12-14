---
title: var
description: The value of a variable of data/variables.toml, such as a version number.
---

The value of a variable of `data/variables.toml`, such as a version number, so a release updates every page in one place.
The build fails when the variable does not exist.
It works anywhere in a page: in text, in a link, in a code block, in another shortcode.

## Parameters

| Parameter | Description                                  |
|-----------|----------------------------------------------|
| 1st       | Name of the variable in `data/variables.toml` |

## Source

````markdown
Gatling {{</* var gatlingVersion */>}} requires Java 11 or later.

```kotlin
plugins {
  id("io.gatling.gradle") version "{{</* var gatlingGradlePluginVersion */>}}"
}
```
````

## Examples

Gatling {{< var gatlingVersion >}} requires Java 11 or later.

```kotlin
plugins {
  id("io.gatling.gradle") version "{{< var gatlingGradlePluginVersion >}}"
}
```
