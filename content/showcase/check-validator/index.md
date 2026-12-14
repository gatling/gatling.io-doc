---
title: check-validator
description: A form that evaluates a check expression against a sample payload, in the browser.
---

A form that evaluates a check expression against a sample payload, in the browser, with Gatling's own implementation compiled to WebAssembly.

It needs the checks WebAssembly module in `assets/wasm`: build it with `sbt checksWasm/buildChecksWasm` (see the README). Without it, a warning replaces the form; with the empty placeholder files CI creates, the form shows an error in place of its results.

## Parameters

| Parameter     | Description                                            |
|---------------|--------------------------------------------------------|
| `type`        | Check type: `regex`, `jsonPath` or `jmesPath`          |
| `expression`  | Initial expression                                     |
| Inner content | Initial sample payload                                 |

## Source

```markdown
{{</* check-validator type="jsonPath" expression="$.products[*].name" */>}}
{ "products": [{ "name": "Gatling" }, { "name": "Gatling Enterprise" }] }
{{</* /check-validator */>}}
```

## Examples

`regex`:

{{< check-validator type="regex" expression="<h1>(.*?)</h1>" >}}
<html><body><h1>Gatling</h1></body></html>
{{< /check-validator >}}

`jsonPath`:

{{< check-validator type="jsonPath" expression="$.products[*].name" >}}
{ "products": [{ "name": "Gatling" }, { "name": "Gatling Enterprise" }] }
{{< /check-validator >}}

`jmesPath`:

{{< check-validator type="jmesPath" expression="products[*].name" >}}
{ "products": [{ "name": "Gatling" }, { "name": "Gatling Enterprise" }] }
{{< /check-validator >}}
