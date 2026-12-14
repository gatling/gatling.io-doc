---
title: platform-toggle
description: Tabs of shell commands, one per operating system.
---

Tabs of shell commands, one per operating system. The tabs follow the order of their labels, capital letters first.
Every platform toggle of the site switches together, and the browser remembers the choice for every page.
The Markdown version of the page shows every platform: a bold label, then its code block.

## Parameters

| Parameter     | Description                                      |
|---------------|--------------------------------------------------|
| Inner content | YAML map: platform to command                    |

## Source

```markdown
{{</* platform-toggle */>}}
Linux/MacOS: ./mvnw gatling:test
Windows: mvnw.cmd gatling:test
{{</* /platform-toggle */>}}
```

## Examples

Two toggles: switch one, the other follows.

{{< platform-toggle >}}
Linux/MacOS: ./mvnw gatling:test
Windows: mvnw.cmd gatling:test
{{< /platform-toggle >}}

{{< platform-toggle >}}
Linux/MacOS: ./gradlew gatlingRun
Windows: gradlew.bat gatlingRun
{{< /platform-toggle >}}
