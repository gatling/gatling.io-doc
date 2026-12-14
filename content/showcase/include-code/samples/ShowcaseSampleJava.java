import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

class ShowcaseSampleJava {
//#protocol
  HttpProtocolBuilder httpProtocol = http.baseUrl("https://api-ecomm.gatling.io");
//#protocol

//#scenario
  ScenarioBuilder scn = scenario("Browse products")
    .exec(http("Products").get("/products"));
//#scenario

//#body-stream
  ScenarioBuilder streamed = scenario("Stream")
    .exec(http("Products").get("/products").check(bodyStream().transform(is -> is.available()).gt(0)));
//#body-stream

//#pause
  ScenarioBuilder paused = scenario("Pause").pause(1);
//#pause
}
