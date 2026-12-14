---
title: include-file
description: Tabs of Markdown fragments, rendered with their shortcodes, to reuse a passage on several pages.
---

Tabs of Markdown fragments, rendered with their shortcodes, to reuse a passage on several pages.
The tabs follow the order of their labels, capital letters first: a numeric prefix such as `1-` sets the order and does not show.
The Markdown version of the page shows every fragment: a bold label, then its content.

Real pages share their fragments from a headless bundle next to them, such as `includes/index.md` with `headless: true`.

## Parameters

| Parameter     | Description                                                                                   |
|---------------|-----------------------------------------------------------------------------------------------|
| Inner content | YAML map: label to the path of a Markdown file, relative to the page's folder                 |

## Source

```markdown
{{</* include-file */>}}
1-Maven: files/maven.md
2-Gradle: files/gradle.md
3-sbt: files/sbt.md
{{</* /include-file */>}}
```

## Examples

{{< include-file >}}
1-Maven: files/maven.md
2-Gradle: files/gradle.md
3-sbt: files/sbt.md
{{< /include-file >}}

Without prefixes, the labels sort with capital letters first:

{{< include-file >}}
sbt: files/sbt.md
Maven: files/maven.md
Gradle: files/gradle.md
{{< /include-file >}}
