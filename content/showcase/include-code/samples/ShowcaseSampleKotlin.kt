import io.gatling.javaapi.core.*
import io.gatling.javaapi.http.*
import io.gatling.javaapi.core.CoreDsl.*
import io.gatling.javaapi.http.HttpDsl.*

class ShowcaseSampleKotlin {
//#protocol
  val httpProtocol = http.baseUrl("https://api-ecomm.gatling.io")
//#protocol

//#scenario
  val scn = scenario("Browse products")
    .exec(http("Products").get("/products"))
//#scenario

//#body-stream
  val streamed = scenario("Stream")
    .exec(http("Products").get("/products").check(bodyStream().transform { it.available() }.gt(0)))
//#body-stream

//#pause
  val paused = scenario("Pause").pause(1)
//#pause
}
