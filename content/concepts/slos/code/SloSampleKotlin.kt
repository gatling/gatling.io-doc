/*
 * Copyright 2011-2026 GatlingCorp (https://gatling.io)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import io.gatling.javaapi.core.*
import io.gatling.javaapi.core.CoreDsl.*

class SloSampleKotlin: Simulation() {
  val scn = scenario("foo")
  val injectionProfile = atOnceUsers(1)

init {
//#setUp
setUp(scn.injectOpen(injectionProfile))
  .slos(
    slo.requests().responseTime().percentile(95.0).lt(500.0),
    slo.requests().errorRatio().lt(1.0)
  )
//#setUp
}

init {
//#scopes
// all the requests of the run, as one
slo.requests()
// each request of the run, one by one
slo.forEachRequest()
// the request named "Login"
slo.request("Login")
// the request named "Login" in the group "Checkout"
slo.request("Checkout", "Login")
// the group "Checkout"
slo.group("Checkout")
// the group "Payment" nested in the group "Checkout"
slo.group("Checkout", "Payment")
// each group of the run, one by one
slo.forEachGroup()
//#scopes
}

init {
//#conditions
slo.requests().errorCount().lt(10.0)
slo.requests().errorCount().lte(10.0)
slo.requests().count().gt(1000.0)
slo.requests().count().gte(1000.0)
// is is a reserved keyword in Kotlin
slo.requests().errorCount().shouldBe(0.0)
// bounds included
slo.requests().throughput().between(100.0, 200.0)
// bounds excluded
slo.requests().throughput().between(100.0, 200.0, false)
// in is a reserved keyword in Kotlin
slo.requests().errorCount().within(0.0, 1.0, 2.0)
//#conditions
}

init {
//#minutes
// every minute of the run must meet the condition
slo.requests().responseTime().percentile(95.0).lt(500.0).inEveryMinute()
// 90% of the minutes of the run must meet the condition
slo.requests().errorRatio().lt(1.0).inPercentOfMinutes(90.0)
//#minutes
}

init {
//#examples
setUp(scn.injectOpen(injectionProfile))
  .slos(
    // the 99th percentile of the response time of all the requests is lower than 1 second
    slo.requests().responseTime().percentile(99.0).lt(1000.0),
    // every request has less than 5% of errors
    slo.forEachRequest().errorRatio().lte(5.0),
    // the request "MyRequest" in the group "MyGroup" never fails
    slo.request("MyGroup", "MyRequest").errorCount().shouldBe(0.0),
    // the mean time spent in the requests of the group "MyGroup" is lower than 2 seconds
    slo.group("MyGroup").activeTime().mean().lt(2000.0),
    // the group "MyGroup" runs between 100 and 1000 times per second
    slo.group("MyGroup").throughput().between(100.0, 1000.0)
  )
//#examples
}
}
