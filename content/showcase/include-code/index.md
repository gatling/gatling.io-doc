---
title: include-code
description: Tabs of code samples, one per language, cut out of sample files of the page bundle.
---

Tabs of code samples, one per language, cut out of sample files of the page bundle.
Every tab with the same language switches together, and the browser remembers the choice for every page.
The Markdown version of the page shows every language: a bold label, then its code block.

Real pages keep their sample files in a `code` folder, where sbt (Java, Kotlin, Scala) and `tsc` (TypeScript) compile them: `ExampleJava.java`, `ExampleKotlin.kt`, `ExampleScala.scala` and `ExampleJS.ts`.
This page keeps them in a `samples` folder, out of that build.

## Parameters

| Parameter  | Description                                                                                                                       |
|------------|-----------------------------------------------------------------------------------------------------------------------------------|
| 1st        | Name of the sample files, without the language suffix, then `#` and a tag: the code between two `//#tag` lines. Join tags with `,` |
| Following  | Languages to show: `java`, `ts`, `kt`, `scala`; defaults to all of them, in the order of `languages.labels` in `params.yaml`       |

A snippet that holds `NOT SUPPORTED` shows a warning in its tab, and one that starts with `INFO:` shows the rest as a note.

## Source

```markdown
{{</* include-code "ShowcaseSample#protocol" */>}}
```

With, in `ShowcaseSampleJava.java`:

```java
//#protocol
HttpProtocolBuilder httpProtocol = http.baseUrl("https://api-ecomm.gatling.io");
//#protocol
```

## Examples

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
