---
title: button
description: A centered call-to-action button, for a download or a sign-up link.
---

A centered call-to-action button, for a download or a sign-up link. The Markdown version of the page shows a link.

## Parameters

| Parameter     | Description                                               |
|---------------|-----------------------------------------------------------|
| `title`       | Label of the button, HTML allowed                         |
| Inner content | URL; other shortcodes, such as [`var`]({{< relref "/showcase/var" >}}), can build it |

## Source

```markdown
{{</* button title="Download shell script" */>}}
https://github.com/gatling/gatling-enterprise-ci-plugins/releases/download/v{{</* var gatlingCiPluginsVersion */>}}/gatling-enterprise-ci-script-{{</* var gatlingCiPluginsVersion */>}}.zip
{{</* /button */>}}
```

## Examples

{{< button title="Download shell script" >}}
https://github.com/gatling/gatling-enterprise-ci-plugins/releases/download/v{{< var gatlingCiPluginsVersion >}}/gatling-enterprise-ci-script-{{< var gatlingCiPluginsVersion >}}.zip
{{< /button >}}
