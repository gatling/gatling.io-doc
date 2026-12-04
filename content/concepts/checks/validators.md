---
title: Check validators
seotitle: Test your Gatling regex, JsonPath and JMESPath check expressions online
description: Interactive validators to test regular expressions, JsonPath and JMESPath expressions against sample payloads, with the same implementations as Gatling checks.
lead: Test your check expressions against sample payloads before using them in your simulations
date: 2026-12-03T00:00:00+01:00
draft: true
---

The forms below let you test the expressions you use in [checks]({{< ref "/concepts/checks" >}}) against sample payloads.
Results update as you type.

Expressions are evaluated in your browser with the same engines as in Gatling, compiled to WebAssembly,
so an expression that works here is parsed and evaluated the same way in your simulations. Your data never leaves your browser.

The matched data shows everything the expression matches.
In a simulation, what the check captures then depends on the [extracting]({{< ref "/concepts/checks#extracting" >}}) step (e.g. `find`, `findAll`)
and on the [expected type]({{< ref "/concepts/checks#transforming" >}}).

{{< alert info >}}
The validation engine is downloaded the first time you open this page (about 11 MB), so the results might take a few seconds to show up.
{{< /alert >}}

## Regex {#regex}

Test a [Java regular expression pattern](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/regex/Pattern.html) as used by the [`regex` check]({{< ref "/concepts/checks#regex" >}}).

Each line of the matched data is one match, displayed as an array: the whole match, followed by each capture group
(`null` when a group doesn't participate in the match).

{{< check-validator type="regex" expression="<h3>(.*?)</h3>" >}}
<h1>News</h1>
<h3>First title</h3>
<p>Some text</p>
<h3>Second title</h3>
{{< /check-validator >}}

## JsonPath {#jsonpath}

Test a [JsonPath](https://goessner.net/articles/JsonPath) expression as used by the [`jsonPath` check]({{< ref "/concepts/checks#jsonpath" >}}).

Each line of the matched data is one match, serialized as JSON.

{{< check-validator type="jsonPath" expression="$.flavors[*].links[*].href" >}}
{
  "flavors": [
    { "id": "2", "name": "512MB", "links": [{ "rel": "self", "href": "https://example.com/flavors/2" }] },
    { "id": "3", "name": "1GB", "links": [{ "rel": "self", "href": "https://example.com/flavors/3" }] }
  ]
}
{{< /check-validator >}}

## JMESPath {#jmespath}

Test a [JMESPath](https://jmespath.org/) expression as used by the [`jmesPath` check]({{< ref "/concepts/checks#jmespath" >}}).

The matched data is the result of the expression, serialized as JSON.

{{< check-validator type="jmesPath" expression="flavors[].links[].href" >}}
{
  "flavors": [
    { "id": "2", "name": "512MB", "links": [{ "rel": "self", "href": "https://example.com/flavors/2" }] },
    { "id": "3", "name": "1GB", "links": [{ "rel": "self", "href": "https://example.com/flavors/3" }] }
  ]
}
{{< /check-validator >}}
