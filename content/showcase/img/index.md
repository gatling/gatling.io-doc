---
title: img
description: An image of the page bundle, loaded lazily, that opens full size on click.
---

An image of the page bundle, loaded lazily behind a blurred preview, that opens full size on click.
The Markdown version of the page shows the full-size image, then its caption.

## Parameters

| Parameter | Description                                                                  |
|-----------|------------------------------------------------------------------------------|
| `src`     | File name of the image, in the page bundle or any of its folders             |
| `alt`     | Alternative text                                                             |
| `caption` | Caption under the image, HTML allowed                                        |
| `class`   | CSS classes of the figure                                                    |

## Source

```markdown
{{</* img src="og-gatling.png" alt="The Gatling logo" caption="The image <em>Gatling</em> pages show when shared" */>}}
```

## Examples

{{< img src="og-gatling.png" alt="The Gatling logo" caption="The image <em>Gatling</em> pages show when shared" >}}

Without a caption:

{{< img src="og-gatling.png" alt="The Gatling logo" >}}
