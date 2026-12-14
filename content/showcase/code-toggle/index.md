---
title: code-toggle
description: Tabs of code blocks, one per variant, such as a cloud provider or a tool.
---

Tabs of code blocks, one per variant, such as a cloud provider or a tool. The tabs follow the order of their labels, capital letters first: `Yarn` comes before `npm`.

Toggles with the same key switch together, and the browser remembers the choice for every page.
The Markdown version of the page shows every variant: a bold label, then its code block.

## Parameters

| Parameter     | Description                                                                         |
|---------------|-------------------------------------------------------------------------------------|
| `key`         | Toggles that share it switch together; each toggle gets its own key otherwise       |
| `lang`        | Language of the code, for highlighting; defaults to `console`                       |
| Inner content | YAML map: label to code                                                             |

## Source

```markdown
{{</* code-toggle key="showcase-cloud" lang="hcl" */>}}
AWS: |
  module "control_plane" {
    source = "gatling/control-plane/aws"
  }
Azure: |
  module "control_plane" {
    source = "gatling/control-plane/azure"
  }
{{</* /code-toggle */>}}
```

## Examples

Two toggles with the same key: switch one, the other follows.

{{< code-toggle key="showcase-cloud" lang="hcl" >}}
AWS: |
  module "control_plane" {
    source = "gatling/control-plane/aws"
  }
Azure: |
  module "control_plane" {
    source = "gatling/control-plane/azure"
  }
GCP: |
  module "control_plane" {
    source = "gatling/control-plane/gcp"
  }
{{< /code-toggle >}}

{{< code-toggle key="showcase-cloud" >}}
AWS: terraform apply -var-file=aws.tfvars
Azure: terraform apply -var-file=azure.tfvars
GCP: terraform apply -var-file=gcp.tfvars
{{< /code-toggle >}}

Without a key, a toggle switches alone:

{{< code-toggle >}}
npm: npm install
Yarn: yarn install
{{< /code-toggle >}}
