---
title: ref and relref
description: The URL of another page, or of a heading in a page, checked at build time.
---

The URL of another page, or of a heading in a page, to write a Markdown link.
The build fails when the page or the heading does not exist, so links do not break silently.
`ref` gives the absolute URL, `relref` the path from the site root.

## Parameters

| Parameter | Description                                                                                             |
|-----------|---------------------------------------------------------------------------------------------------------|
| 1st       | Path of the page, from the `content` folder or relative to the current page, optionally then `#heading` |

## Source

```markdown
See the [alert shortcode]({{</* ref "/showcase/alert" */>}}),
and [its parameters]({{</* relref "/showcase/alert#parameters" */>}}).
```

## Examples

See the [alert shortcode]({{< ref "/showcase/alert" >}}), and [its parameters]({{< relref "/showcase/alert#parameters" >}}).

A heading of the same page: [Parameters]({{< relref "#parameters" >}}).

The URLs themselves:

```text
ref:    {{< ref "/showcase/alert#parameters" >}}
relref: {{< relref "/showcase/alert#parameters" >}}
```
