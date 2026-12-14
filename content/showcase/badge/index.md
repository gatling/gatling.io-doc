---
title: badge
description: A small colored label, inline in text or in a heading.
---

A small colored label, inline in text or in a heading. The Markdown version of the page shows its text in bold.

## Parameters

| Parameter     | Description                                                                                                               |
|---------------|---------------------------------------------------------------------------------------------------------------------------|
| 1st           | Type: `danger`, `info`, `light`, `secondary`, `success`, `warning`, or a product: `oss`, `self-hosted`, `cloud`, `enterprise` |
| 2nd           | Text, when the shortcode has no inner content                                                                             |
| Inner content | Text                                                                                                                      |

## Source

```markdown
- `api_token` {{</* badge danger */>}}required{{</* /badge */>}}: the API token used to authenticate.
```

## Examples

- `api_token` {{< badge danger >}}required{{< /badge >}}: the API token used to authenticate.
- `api_url` {{< badge info >}}optional{{< /badge >}}: the URL of the API, defaults to the cloud one.

Every type:

{{< badge danger >}}danger{{< /badge >}}
{{< badge info >}}info{{< /badge >}}
{{< badge light >}}light{{< /badge >}}
{{< badge secondary >}}secondary{{< /badge >}}
{{< badge success >}}success{{< /badge >}}
{{< badge warning >}}warning{{< /badge >}}
{{< badge oss >}}oss{{< /badge >}}
{{< badge self-hosted >}}self-hosted{{< /badge >}}
{{< badge cloud >}}cloud{{< /badge >}}
{{< badge enterprise >}}enterprise{{< /badge >}}

With the text as 2nd parameter, the shortcode closes itself: {{< badge info "new" />}}

### In a heading {{% badge success %}}up{{% /badge %}} {#in-a-heading}

A badge in a heading is smaller, and centered on the heading's line.
Write it with `{{%/* badge */%}}` and give the heading an explicit ID, as this one does:

```markdown
### In a heading {{%/* badge success */%}}up{{%/* /badge */%}} {#in-a-heading}
```

With `{{</* badge */>}}`, the heading's ID and its entry in "On this page" show a Hugo placeholder instead of the badge.
