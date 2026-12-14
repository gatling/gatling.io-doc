import io.gatling.core.Predef._
import io.gatling.http.Predef._

class ShowcaseSampleScala {
//#protocol
  val httpProtocol = http.baseUrl("https://api-ecomm.gatling.io")
//#protocol

//#scenario
  val scn = scenario("Browse products")
    .exec(http("Products").get("/products"))
//#scenario

//#body-stream
  val streamed = scenario("Stream")
    .exec(http("Products").get("/products").check(bodyStream.transform(_.available).gt(0)))
//#body-stream

//#pause
  val paused = scenario("Pause").pause(1)
//#pause
}
