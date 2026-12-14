---
title: table
description: A Markdown table, centered on the page.
---

A Markdown table, centered on the page. The Markdown version of the page shows the table as written.

## Parameters

| Parameter     | Description        |
|---------------|--------------------|
| Inner content | A Markdown table   |

## Source

```markdown
{{</* table */>}}
| Method | Server stream | Client stream |
|--------|---------------|---------------|
| Open   | `send`        | `start`       |
| Close  | `cancel`      | `halfClose`   |
{{</* /table */>}}
```

## Examples

{{< table >}}
| Method | Server stream | Client stream |
|--------|---------------|---------------|
| Open   | `send`        | `start`       |
| Close  | `cancel`      | `halfClose`   |
{{< /table >}}

The same table, without the shortcode:

| Method | Server stream | Client stream |
|--------|---------------|---------------|
| Open   | `send`        | `start`       |
| Close  | `cancel`      | `halfClose`   |
