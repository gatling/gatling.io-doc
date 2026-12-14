---
title: alert
description: A colored callout, with an icon, that sets a note apart from the text around it.
---

A colored callout, with an icon, that sets a note apart from the text around it.

## Parameters

| Parameter     | Description                                                   |
|---------------|---------------------------------------------------------------|
| 1st           | Type: `tip`, `info`, `warning`, `danger` or `enterprise`      |
| Inner content | Markdown                                                      |

## Source

```markdown
{{</* alert tip */>}}
Run a simulation from your IDE with the `main` method of the `Engine` class.
{{</* /alert */>}}
```

## Examples

{{< alert tip >}}
`tip`: a shortcut or a good practice.
{{< /alert >}}

{{< alert info >}}
`info`: context worth knowing before going on.
{{< /alert >}}

{{< alert warning >}}
`warning`: something that can go wrong, and how to avoid it.
{{< /alert >}}

{{< alert danger >}}
`danger`: something that loses data or breaks a setup.
{{< /alert >}}

{{< alert enterprise >}}
`enterprise`: a feature of Gatling Enterprise Edition.
{{< /alert >}}

The content is Markdown:

{{< alert info >}}
Before you start:

- install a [Java LTS version](https://adoptium.net/), 11 or later,
- run `java -version` to check it.
{{< /alert >}}
