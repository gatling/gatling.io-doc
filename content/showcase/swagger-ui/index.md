---
title: swagger-ui
description: An interactive reference of an HTTP API, rendered by Swagger UI from an OpenAPI document.
swagger-ui: true
---

An interactive reference of an HTTP API, rendered by [Swagger UI](https://swagger.io/tools/swagger-ui/) from an OpenAPI document.
The page needs `swagger-ui: true` in its front matter, which loads the Swagger UI script and styles: without it, the build fails.
The Markdown version of the page links to the OpenAPI document.

## Parameters

| Parameter | Description                      |
|-----------|----------------------------------|
| `src`     | URL of the OpenAPI document      |

## Source

```markdown
---
title: Gatling Enterprise API
swagger-ui: true
---

{{</* swagger-ui src="https://gatling.github.io/gatling-enterprise-api/openapi/openapi.json" */>}}
```

## Examples

{{< swagger-ui src="https://gatling.github.io/gatling-enterprise-api/openapi/openapi.json" >}}
