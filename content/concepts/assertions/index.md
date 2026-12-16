---
title: Assertions (deprecated)
menutitle: Assertions
badge:
  type: secondary
  label: deprecated
seotitle: Gatling assertions scripting reference, deprecated in favor of SLOs
description: How to use the deprecated assertions to make your test pass or fail based on response time or request status statistics, and how to migrate them to SLOs.
lead: Assertions are deprecated since Gatling 3.17 in favor of SLOs. Learn how they work and how to migrate them.
date: 2021-04-20T18:30:56+02:00
aliases:
  - /reference/script/core/assertions/
---

{{< alert warning >}}
Assertions are deprecated since Gatling 3.17: use [SLOs]({{< ref "/concepts/slos" >}}) instead, see [Migrate to SLOs](#migrate-to-slos).
{{< /alert >}}

## Concepts

The Assertions API is used to verify that global statistics, like response time or number of failed requests, match expectations for a whole simulation.

Assertions are registered for a simulation using the method `assertions` on the `setUp`. For example:

{{< include-code "setUp" >}}

This method takes as many assertions as you like.

Gatling provides the following methods for chaining the following steps:

1. defining the scope of the assertion
2. selecting the statistic
3. selecting the metric
4. defining the condition

All the assertions are evaluated after running the simulation. If at least one assertion fails, the simulation fails.

## Scope

An assertion can test a statistic calculated from all requests or only part of them.

* `global`: use statistics calculated from all requests.
* `forAll`: use statistics calculated for each individual request.
* `details(path)`: use statistics calculated from a group or a request. The path is defined like a Unix filesystem path.

For example, to perform an assertion on the request `MyRequest`, use:

{{< include-code "details" >}}

and to perform an assertion on the request `MyRequest` in the group `MyGroup`, use:

{{< include-code "details-group" >}}

For WebSockets it takes the name of the check and not the name of the request. `ws.checkTextMessage("use this name")`

{{< alert tip >}}
When `path` is a group, assertions are matched against the cumulated response time, not the group total duration.
For more information on the distinction between groups cumulated response time and duration, see [the Groups timings documentation]({{< ref "/concepts/timings#groups" >}}).
{{< /alert >}}

## Statistics

* `responseTime`: target the response time in milliseconds.
* `allRequests`: target the number of requests.
* `failedRequests`: target the number of failed requests.
* `successfulRequests`: target the number of successful requests.
* `requestsPerSec`: target the rate of requests per second.

## Selecting the metric

### Applicable to response time

* `min`: perform the assertion on the minimum of the metric.
* `max`: perform the assertion on the maximum of the metric.
* `mean`: perform the assertion on the mean of the metric.
* `stdDev`: perform the assertion on the standard deviation of the metric.
* `percentile1`: perform the assertion on the 1st percentile of the metric, as configured in `gatling.conf` (default is 50th).
* `percentile2`: perform the assertion on the 2nd percentile of the metric, as configured in `gatling.conf` (default is 75th).
* `percentile3`: perform the assertion on the 3rd percentile of the metric, as configured in `gatling.conf` (default is 95th).
* `percentile4`: perform the assertion on the 4th percentile of the metric, as configured in `gatling.conf` (default is 99th).
* `percentile(value: Double)`: perform the assertion on the given percentile of the metric. Parameter is a percentage, between 0 and 100.

### Applicable to number of requests (all, failed or successful)

* `percent`: use the value as a percentage between 0 and 100.
* `count`: perform the assertion directly on the count of requests.

## Condition

Conditions can be chained to apply several conditions on the same metric.

* `lt(threshold)`: check that the value of the metric is less than the threshold.
* `lte(threshold)`: check that the value of the metric is less than or equal to the threshold.
* `gt(threshold)`: check that the value of the metric is greater than the threshold.
* `gte(threshold)`: check that the value of the metric is greater than or equal to the threshold.
* `between(thresholdMin, thresholdMax)`: check that the value of the metric is between two thresholds.
* `between(thresholdMin, thresholdMax, inclusive = false)`: same as above but doesn't include bounds
* `around(value, plusOrMinus)`: check that the value of the metric is around a target value plus or minus a given margin.
* `around(value, plusOrMinus, inclusive = false)`: same as above but doesn't include bounds
* `deviatesAround(target, percentDeviationThreshold)`: check that metric is around a target value plus or minus a given relative margin
* `deviatesAround(target, percentDeviationThreshold, inclusive = false)`: same as above but doesn't include bounds
* `is(value)`: check that the value of the metric is equal to the given value.
* `in(sequence)`: check that the value of metric is in a sequence.

{{< alert tip >}}
`is` is a reserved keyword in Kotlin.
You can either protect it with backticks `` `is` `` or use the `shouldBe` alias instead.

`in` is a reserved keyword in Kotlin.
You can either protect it with backticks `` `in` `` or use the `within` alias instead.
{{< /alert >}}

## Putting it all together

To help you understand how to use assertions, here is a list of examples:

{{< include-code "examples" >}}

{{< alert tip >}}
Gatling Enterprise Edition includes ramp up and ramp down [time window options]({{< ref "/reference/run-tests/tests/optional-config#time-window" >}}), which allows you to exclude warmup times from the assertions calculation.
{{< /alert >}}

{{< alert warning >}}
In Gatling Enterprise Edition, [Service Level Objectives (SLOs)]({{< ref "/reference/run-tests/tests/optional-config#slos" >}}) take precedence over assertions. When SLOs are configured on a test, assertions defined in the simulation code are not evaluated.
{{< /alert >}}

## Migrate to SLOs

Gatling evaluates each assertion as the equivalent [SLO]({{< ref "/concepts/slos" >}}), so migrating doesn't change the result of your runs.
At the end of a run with assertions, Gatling logs a warning with the `slos(...)` code that replaces them, in the Java, Kotlin, or Scala language of your simulation, ready to paste.

Replace `assertions` with `slos` on the `setUp`, then translate each assertion:

| Assertion | SLO |
| --- | --- |
| `global()` | `slo.requests()` |
| `forAll()` | `slo.forEachRequest()` |
| `details("MyGroup", "MyRequest")` | `slo.request("MyGroup", "MyRequest")` |
| `details("MyGroup")` | `slo.group("MyGroup")` |
| `responseTime()` on requests | `responseTime()` |
| `responseTime()` on a group | `activeTime()` |
| `percentile1()` to `percentile4()` | `percentile(value)`, with the percentiles of `gatling.conf`, 50, 75, 95, and 99 by default |
| `allRequests().count()` | `count()` |
| `successfulRequests().count()` | `successCount()` |
| `failedRequests().count()` | `errorCount()` |
| `successfulRequests().percent()` | `successRatio()` |
| `failedRequests().percent()` | `errorRatio()` |
| `requestsPerSec()` | `throughput()` |
| `around(value, plusOrMinus)` | `between(value - plusOrMinus, value + plusOrMinus)` |

For example:

{{< include-code "migrate" >}}
