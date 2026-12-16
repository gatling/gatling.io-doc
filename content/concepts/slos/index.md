---
title: SLOs
badge:
  type: new
  label: new
seotitle: Gatling Service Level Objectives (SLOs) scripting reference
description: Define Service Level Objectives (SLOs) in your simulation to make a run pass or fail based on response times, errors, counts, or throughput.
lead: Set objectives on the response times, errors, and throughput of your requests and groups, and fail the run when they're not met.
date: 2026-12-14T12:00:00+01:00
---

## Understand how SLOs work

A Service Level Objective (SLO) is a target that the statistics of a run must meet, for example "the 95th percentile of the response time is lower than 500 milliseconds" or "less than 1% of the requests fail".
SLOs replace [assertions]({{< ref "/concepts/assertions" >}}) since Gatling 3.17.

Register SLOs with the `slos` method of the `setUp`:

{{< include-code "setUp" >}}

This method takes as many SLOs as you like, and each call adds to the SLOs of the previous calls.

Gatling evaluates the SLOs at the end of the run, prints one line per SLO in the console, and shows them in a table of the HTML report.
If at least one SLO isn't met, the run fails.

You build an SLO in four steps:

1. pick the [scope](#choose-the-scope): the requests or the groups the SLO applies to
2. pick the [measure](#choose-the-measure), for example the response time or the error ratio
3. for a duration, pick the [statistic](#pick-the-statistic-of-a-duration), for example a percentile
4. set the [condition](#set-the-condition) that the measure must meet

## Choose the scope

The scope defines the requests or the groups the SLO applies to.
It starts from `slo`:

| Scope | Applies to |
| --- | --- |
| `requests()` | All the requests of the run, as one |
| `forEachRequest()` | Each request of the run, one by one: the SLO fails if one request doesn't meet it |
| `request(path...)` | One request, by its groups then its name |
| `group(path...)` | One group, by its path from the root group |
| `forEachGroup()` | Each group of the run, one by one: the SLO fails if one group doesn't meet it |

{{< include-code "scopes" >}}

When a `forEachRequest` or `forEachGroup` SLO fails, the console lists the requests or the groups that don't meet it, up to 10.

## Choose the measure

The measures of the request scopes are:

| Measure | Unit |
| --- | --- |
| `responseTime()` | Milliseconds, see [statistics](#pick-the-statistic-of-a-duration) |
| `count()` | Number of requests |
| `successCount()` | Number of successful requests |
| `errorCount()` | Number of failed requests |
| `successRatio()` | Percentage of successful requests, between 0 and 100 |
| `errorRatio()` | Percentage of failed requests, between 0 and 100 |
| `throughput()` | Mean number of requests per second |

The measures of the group scopes are:

| Measure | Unit |
| --- | --- |
| `duration()` {{% badge enterprise "Enterprise" /%}} | Milliseconds, from the start to the end of the group, pauses included |
| `activeTime()` | Milliseconds, the time spent in the requests of the group, pauses excluded |
| `count()` | Number of group executions |
| `successCount()` | Number of successful group executions |
| `errorCount()` | Number of failed group executions |
| `successRatio()` | Percentage of successful group executions, between 0 and 100 |
| `errorRatio()` | Percentage of failed group executions, between 0 and 100 |
| `throughput()` | Mean number of group executions per second |

For more information on the duration and the active time of a group, which is also called its cumulated response time, see [the groups timings documentation]({{< ref "/concepts/timings#groups" >}}).

## Pick the statistic of a duration

`responseTime()`, `duration()`, and `activeTime()` are distributions: pick the statistic the SLO applies to.

| Statistic | Value |
| --- | --- |
| `min()` | The minimum |
| `max()` | The maximum |
| `mean()` | The mean |
| `stdDev()` | The standard deviation |
| `percentile(value)` | The given percentile, between 0 and 100, for example `percentile(99.0)` |

## Set the condition

The condition completes the SLO:

| Condition | The measure must be |
| --- | --- |
| `lt(threshold)` | Lower than the threshold |
| `lte(threshold)` | Lower than or equal to the threshold |
| `gt(threshold)` | Greater than the threshold |
| `gte(threshold)` | Greater than or equal to the threshold |
| `is(value)` | Equal to the value |
| `between(min, max)` | Between the bounds, included |
| `between(min, max, false)` | Between the bounds, excluded |
| `in(values...)` | One of the values |

{{< include-code "conditions" >}}

{{< alert tip >}}
`is` and `in` are reserved keywords in Kotlin.
You can either protect them with backticks, `` `is` `` and `` `in` ``, or use the `shouldBe` and `within` aliases instead.
{{< /alert >}}

## Check the SLO on each minute {{% badge enterprise "Enterprise" /%}} {#minutes}

By default, an SLO applies to the statistics of the whole run.
With Gatling Enterprise Edition, you can check it on each minute of the run instead:

- `inEveryMinute()`: every minute with samples must meet the condition
- `inPercentOfMinutes(percent)`: this percentage of the minutes with samples must meet the condition, for example `inPercentOfMinutes(90.0)`

{{< include-code "minutes" >}}

{{< alert info >}}
Outside of Gatling Enterprise Edition, the SLOs that use `inEveryMinute`, `inPercentOfMinutes`, or the `duration` of a group are reported as not evaluated, and never fail the run.
{{< /alert >}}

## Put it all together

To help you understand how to use SLOs, here is a list of examples:

{{< include-code "examples" >}}

{{< alert tip >}}
Gatling Enterprise Edition includes ramp up and ramp down [time window options]({{< ref "/reference/run-tests/tests/optional-config#time-window" >}}), which allows you to exclude warmup times from the SLOs calculation.
{{< /alert >}}

## Migrate from assertions

Assertions are deprecated since Gatling 3.17 and Gatling evaluates them as the equivalent SLOs.
At the end of a run with assertions, Gatling logs a warning with the `slos(...)` code that replaces them, in the Java, Kotlin, or Scala language of your simulation, ready to paste.
See [the assertions page]({{< ref "/concepts/assertions#migrate-to-slos" >}}) for the equivalence between assertions and SLOs.
