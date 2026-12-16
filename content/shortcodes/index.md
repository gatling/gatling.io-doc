---
title: Shortcodes
# At the content root, its type would be `page`, whose padding (`.page .content`) pushes the left menu down
type: shortcodes
description: Every shortcode of the site, with its parameters, its source and how it renders.
# The swagger-ui shortcode needs it, which drops the table of contents unless asked for
swagger-ui: true
toc: true
# The header's menu holds the local tools: production builds leave this page, so its entry, out
menus:
  main:
    identifier: shortcodes
    name: Shortcodes
    weight: 20
---

Every shortcode of the site, with its parameters, its source and how it renders: one section per shortcode, named after it.

This page only exists outside production builds: `hugo server` and `./bin/entrypoint.sh server` link to it from the header, `./bin/entrypoint.sh generate` and the published site leave it out (see the `cascade` in `hugo.yaml`).
The `home-*` shortcodes are left out: only the home page uses them.

## alert

A colored callout, with an icon, that sets a note apart from the text around it.

**Parameters**

| Parameter     | Description                                                   |
|---------------|---------------------------------------------------------------|
| 1st           | Type: `tip`, `info`, `warning`, `danger` or `enterprise`      |
| Inner content | Markdown                                                      |

**Source**

```markdown
{{</* alert tip */>}}
Run a simulation from your IDE with the `main` method of the `Engine` class.
{{</* /alert */>}}
```

**Examples**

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

## anchor

An empty element with an ID, to link to a spot of the page that has no heading.

**Parameters**

| Parameter | Description            |
|-----------|------------------------|
| 1st       | ID of the element      |

**Source**

```markdown
{{</* anchor showcase-target */>}}

A paragraph with no heading, that a link can still point to.

[Back to the paragraph](#showcase-target)
```

**Examples**

{{< anchor showcase-target >}}

A paragraph with no heading, that a link can still point to.

[Back to the paragraph](#showcase-target)

## arcade

An embedded [Arcade](https://www.arcade.software/) interactive demo. The Markdown version of the page links to the demo.

**Parameters**

| Parameter | Description                                                                        |
|-----------|------------------------------------------------------------------------------------|
| `id`      | Required. ID of the demo: the last part of its share link                        |
| `title`   | Required. Title of the frame, and text of the link in the Markdown version         |

**Source**

```markdown
{{</* arcade id="vw2t8jZLKjw8BX6W1vUg" title="Introducing AI run comparison" */>}}
```

**Examples**

{{< arcade id="vw2t8jZLKjw8BX6W1vUg" title="Introducing AI run comparison" >}}

## badge

A small colored label, inline in text or in a heading. The Markdown version of the page shows its text in bold.

**Parameters**

| Parameter     | Description                                                                                                               |
|---------------|---------------------------------------------------------------------------------------------------------------------------|
| 1st           | Type: `danger`, `info`, `light`, `secondary`, `success`, `warning`, `new`, or a product: `oss`, `self-hosted`, `cloud`, `enterprise` |
| 2nd           | Text, when the shortcode has no inner content                                                                             |
| Inner content | Text                                                                                                                      |

**Source**

```markdown
- `api_token` {{</* badge danger */>}}required{{</* /badge */>}}: the API token used to authenticate.
```

**Examples**

- `api_token` {{< badge danger >}}required{{< /badge >}}: the API token used to authenticate.
- `api_url` {{< badge info >}}optional{{< /badge >}}: the URL of the API, defaults to the cloud one.

Every type:

{{< badge danger >}}danger{{< /badge >}}
{{< badge info >}}info{{< /badge >}}
{{< badge light >}}light{{< /badge >}}
{{< badge secondary >}}secondary{{< /badge >}}
{{< badge success >}}success{{< /badge >}}
{{< badge warning >}}warning{{< /badge >}}
{{< badge new >}}new{{< /badge >}}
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

## button

A centered call-to-action button, for a download or a sign-up link. The Markdown version of the page shows a link.

**Parameters**

| Parameter     | Description                                               |
|---------------|-----------------------------------------------------------|
| `title`       | Label of the button, HTML allowed                         |
| Inner content | URL; other shortcodes, such as [`var`]({{< relref "#var" >}}), can build it |

**Source**

```markdown
{{</* button title="Download shell script" */>}}
https://github.com/gatling/gatling-enterprise-ci-plugins/releases/download/v{{</* var gatlingCiPluginsVersion */>}}/gatling-enterprise-ci-script-{{</* var gatlingCiPluginsVersion */>}}.zip
{{</* /button */>}}
```

**Examples**

{{< button title="Download shell script" >}}
https://github.com/gatling/gatling-enterprise-ci-plugins/releases/download/v{{< var gatlingCiPluginsVersion >}}/gatling-enterprise-ci-script-{{< var gatlingCiPluginsVersion >}}.zip
{{< /button >}}

## check-validator

A form that evaluates a check expression against a sample payload, in the browser, with Gatling's own implementation compiled to WebAssembly.

It needs the checks WebAssembly module in `assets/wasm`: build it with `sbt checksWasm/buildChecksWasm` (see the README). Without it, a warning replaces the form; with the empty placeholder files CI creates, the form shows an error in place of its results.

**Parameters**

| Parameter     | Description                                            |
|---------------|--------------------------------------------------------|
| `type`        | Check type: `regex`, `jsonPath` or `jmesPath`          |
| `expression`  | Initial expression                                     |
| Inner content | Initial sample payload                                 |

**Source**

```markdown
{{</* check-validator type="jsonPath" expression="$.products[*].name" */>}}
{ "products": [{ "name": "Gatling" }, { "name": "Gatling Enterprise" }] }
{{</* /check-validator */>}}
```

**Examples**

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

## code-toggle

Tabs of code blocks, one per variant, such as a cloud provider or a tool. The tabs follow the order of their labels, capital letters first: `Yarn` comes before `npm`.

Toggles with the same key switch together, and the browser remembers the choice for every page.
The Markdown version of the page shows every variant: a bold label, then its code block.

**Parameters**

| Parameter     | Description                                                                         |
|---------------|-------------------------------------------------------------------------------------|
| `key`         | Toggles that share it switch together; each toggle gets its own key otherwise       |
| `lang`        | Language of the code, for highlighting; defaults to `console`                       |
| Inner content | YAML map: label to code                                                             |

**Source**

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

**Examples**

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

## icon

A [Font Awesome](https://fontawesome.com/v6/search?ic=free&s=solid) solid icon, inline in text, to point at a button of a user interface. The Markdown version of the page shows the icon's name, so write the sentence to read well either way: "the … icon".

**Parameters**

| Parameter | Description                                          |
|-----------|------------------------------------------------------|
| 1st       | Name of the icon, without its `fa-` prefix           |

**Source**

```markdown
Copy the command with the {{</* icon clipboard */>}} icon.
```

**Examples**

Copy the command with the {{< icon clipboard >}} icon.

{{< icon check >}} check, {{< icon pencil >}} pencil, {{< icon undo >}} undo, {{< icon chart-area >}} chart-area, {{< icon user >}} user, {{< icon location-dot >}} location-dot

## img

An image of the page bundle, loaded lazily behind a blurred preview, that opens full size on click.
The Markdown version of the page shows the full-size image, then its caption.

**Parameters**

| Parameter | Description                                                                  |
|-----------|------------------------------------------------------------------------------|
| `src`     | File name of the image, in the page bundle or any of its folders             |
| `alt`     | Alternative text                                                             |
| `caption` | Caption under the image, HTML allowed                                        |
| `class`   | CSS classes of the figure                                                    |

**Source**

```markdown
{{</* img src="og-gatling.png" alt="The Gatling logo" caption="The image <em>Gatling</em> pages show when shared" */>}}
```

**Examples**

{{< img src="og-gatling.png" alt="The Gatling logo" caption="The image <em>Gatling</em> pages show when shared" >}}

Without a caption:

{{< img src="og-gatling.png" alt="The Gatling logo" >}}

## include-code

Tabs of code samples, one per language, cut out of sample files of the page bundle.
Every tab with the same language switches together, and the browser remembers the choice for every page.
The Markdown version of the page shows every language: a bold label, then its code block.

Real pages keep their sample files in a `code` folder, where sbt (Java, Kotlin, Scala) and `tsc` (TypeScript) compile them: `ExampleJava.java`, `ExampleKotlin.kt`, `ExampleScala.scala` and `ExampleJS.ts`.
This page keeps them in a `samples` folder, out of that build.

**Parameters**

| Parameter  | Description                                                                                                                       |
|------------|-----------------------------------------------------------------------------------------------------------------------------------|
| 1st        | Name of the sample files, without the language suffix, then `#` and a tag: the code between two `//#tag` lines. Join tags with `,` |
| Following  | Languages to show: `java`, `ts`, `kt`, `scala`; defaults to all of them, in the order of `languages.labels` in `params.yaml`       |

A snippet that holds `NOT SUPPORTED` shows a warning in its tab, and one that starts with `INFO:` shows the rest as a note.

**Source**

```markdown
{{</* include-code "ShowcaseSample#protocol" */>}}
```

With, in `ShowcaseSampleJava.java`:

```java
//#protocol
HttpProtocolBuilder httpProtocol = http.baseUrl("https://api-ecomm.gatling.io");
//#protocol
```

**Examples**

Every language:

{{< include-code "ShowcaseSample#protocol" >}}

Two tags, joined by an empty line:

{{< include-code "ShowcaseSample#protocol,scenario" >}}

Some languages only:

{{< include-code "ShowcaseSample#scenario" java kt >}}

A single language, as a plain code block:

{{< include-code "ShowcaseSample#scenario" java >}}

A snippet that holds `NOT SUPPORTED`, in the JavaScript tab:

{{< include-code "ShowcaseSample#body-stream" >}}

A snippet that starts with `INFO:`, in the JavaScript tab:

{{< include-code "ShowcaseSample#pause" >}}

## include-file

Tabs of Markdown fragments, rendered with their shortcodes, to reuse a passage on several pages.
The tabs follow the order of their labels, capital letters first: a numeric prefix such as `1-` sets the order and does not show.
The Markdown version of the page shows every fragment: a bold label, then its content.

Real pages share their fragments from a headless bundle next to them, such as `includes/index.md` with `headless: true`.

**Parameters**

| Parameter     | Description                                                                                   |
|---------------|-----------------------------------------------------------------------------------------------|
| Inner content | YAML map: label to the path of a Markdown file, relative to the page's folder                 |

**Source**

```markdown
{{</* include-file */>}}
1-Maven: files/maven.md
2-Gradle: files/gradle.md
3-sbt: files/sbt.md
{{</* /include-file */>}}
```

**Examples**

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

## platform-toggle

Tabs of shell commands, one per operating system. The tabs follow the order of their labels, capital letters first.
Every platform toggle of the site switches together, and the browser remembers the choice for every page.
The Markdown version of the page shows every platform: a bold label, then its code block.

**Parameters**

| Parameter     | Description                                      |
|---------------|--------------------------------------------------|
| Inner content | YAML map: platform to command                    |

**Source**

```markdown
{{</* platform-toggle */>}}
Linux/MacOS: ./mvnw gatling:test
Windows: mvnw.cmd gatling:test
{{</* /platform-toggle */>}}
```

**Examples**

Two toggles: switch one, the other follows.

{{< platform-toggle >}}
Linux/MacOS: ./mvnw gatling:test
Windows: mvnw.cmd gatling:test
{{< /platform-toggle >}}

{{< platform-toggle >}}
Linux/MacOS: ./gradlew gatlingRun
Windows: gradlew.bat gatlingRun
{{< /platform-toggle >}}

## ref and relref

The URL of another page, or of a heading in a page, to write a Markdown link.
The build fails when the page or the heading does not exist, so links do not break silently.
`ref` gives the absolute URL, `relref` the path from the site root.

**Parameters**

| Parameter | Description                                                                                             |
|-----------|---------------------------------------------------------------------------------------------------------|
| 1st       | Path of the page, from the `content` folder or relative to the current page, optionally then `#heading` |

**Source**

```markdown
See the [alert shortcode]({{</* relref "/shortcodes#alert" */>}}).
```

**Examples**

By the path of the page: the [alert shortcode]({{< relref "/shortcodes#alert" >}}).

On the same page, by the heading alone: the [alert shortcode]({{< relref "#alert" >}}).

The URLs themselves:

```text
ref:    {{< ref "/shortcodes#alert" >}}
relref: {{< relref "/shortcodes#alert" >}}
```

## swagger-ui

An interactive reference of an HTTP API, rendered by [Swagger UI](https://swagger.io/tools/swagger-ui/) from an OpenAPI document.
The page needs `swagger-ui: true` in its front matter, which loads the Swagger UI script and styles: without it, the build fails.
The page then takes the full width, without its table of contents, unless it also sets `toc: true`, as this one does.
The Markdown version of the page links to the OpenAPI document.

**Parameters**

| Parameter | Description                      |
|-----------|----------------------------------|
| `src`     | URL of the OpenAPI document      |

**Source**

```markdown
---
title: Gatling Enterprise API
swagger-ui: true
---

{{</* swagger-ui src="https://gatling.github.io/gatling-enterprise-api/openapi/openapi.json" */>}}
```

**Examples**

{{< swagger-ui src="https://gatling.github.io/gatling-enterprise-api/openapi/openapi.json" >}}

## table

A Markdown table, centered on the page. The Markdown version of the page shows the table as written.

**Parameters**

| Parameter     | Description        |
|---------------|--------------------|
| Inner content | A Markdown table   |

**Source**

```markdown
{{</* table */>}}
| Method | Server stream | Client stream |
|--------|---------------|---------------|
| Open   | `send`        | `start`       |
| Close  | `cancel`      | `halfClose`   |
{{</* /table */>}}
```

**Examples**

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

## var

The value of a variable of `data/variables.toml`, such as a version number, so a release updates every page in one place.
The build fails when the variable does not exist.
It works anywhere in a page: in text, in a link, in a code block, in another shortcode.

**Parameters**

| Parameter | Description                                  |
|-----------|----------------------------------------------|
| 1st       | Name of the variable in `data/variables.toml` |

**Source**

````markdown
Gatling {{</* var gatlingVersion */>}} requires Java 11 or later.

```kotlin
plugins {
  id("io.gatling.gradle") version "{{</* var gatlingGradlePluginVersion */>}}"
}
```
````

**Examples**

Gatling {{< var gatlingVersion >}} requires Java 11 or later.

```kotlin
plugins {
  id("io.gatling.gradle") version "{{< var gatlingGradlePluginVersion >}}"
}
```

## youtube

An embedded YouTube video, from `youtube-nocookie.com` when the site configuration sets `privacy.youTube.privacyEnhanced`.
The Markdown version of the page links to the video.

**Parameters**

| Parameter          | Description                                                          |
|--------------------|----------------------------------------------------------------------|
| `id`, or 1st       | ID of the video: the `v` parameter of its URL                        |
| `title`            | Title of the frame, and text of the link in the Markdown version     |
| `autoplay`         | `true` to start the video when the page opens                        |

**Source**

```markdown
{{</* youtube id="jYPc6lwBAAQ" title="Deploy a simulation to Gatling Enterprise Edition" */>}}
```

**Examples**

{{< youtube id="jYPc6lwBAAQ" title="Deploy a simulation to Gatling Enterprise Edition" >}}
