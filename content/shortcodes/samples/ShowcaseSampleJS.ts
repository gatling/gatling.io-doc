import { scenario } from "@gatling.io/core";
import { http } from "@gatling.io/http";

//#protocol
const httpProtocol = http.baseUrl("https://api-ecomm.gatling.io");
//#protocol

//#scenario
const scn = scenario("Browse products")
  .exec(http("Products").get("/products"));
//#scenario

//#body-stream
NOT SUPPORTED
//#body-stream

//#pause
INFO:
An `INFO:` snippet shows its text as a note, in place of the code of its language.
//#pause
