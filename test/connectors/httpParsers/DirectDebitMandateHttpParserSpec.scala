/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package connectors.httpParsers

import base.SpecBase
import connectors.httpParsers.DirectDebitMandateHttpParser.DirectDebitMandateReads
import models._
import play.api.http.Status._
import play.api.libs.json.Json
import uk.gov.hmrc.http.HttpResponse
import utils.API5923.TestConstants._

class DirectDebitMandateHttpParserSpec extends SpecBase {

  private def read(status: Int, body: String) = DirectDebitMandateReads.read("GET", "", HttpResponse(status, body))

  "DirectDebitMandateReads" when {

    "HIP returns 200 OK" should {

      "return the mandate, keeping the status exactly as HIP sent it" in {
        read(OK, hipMandateJson("Active").toString) shouldBe Right(mandateFound("Active"))
      }

      "return a mandate that was not found" in {
        read(OK, hipNoMandateJson.toString) shouldBe Right(noMandateFound)
      }

      "return UnexpectedJsonFormat when the JSON does not match the expected format" in {
        read(OK, Json.obj("foo" -> "bar").toString) shouldBe Left(UnexpectedJsonFormat)
      }

      "return InvalidJsonResponse when the body is not JSON" in {
        read(OK, "not json") shouldBe Left(InvalidJsonResponse)
      }
    }

    "HIP returns an error status with HIP failures" should {

      "return a MultiError with HIP's status and every failure" in {
        val body = hipFailuresJson("Service Unavailable" -> "The service is unavailable", "Other" -> "Second reason").toString

        read(SERVICE_UNAVAILABLE, body) shouldBe Left(ErrorResponse(SERVICE_UNAVAILABLE, MultiError(Seq(
          Error("Service Unavailable", "The service is unavailable"),
          Error("Other", "Second reason")
        ))))
      }
    }

    "HIP returns an error status without HIP failures" should {

      "return the single error with HIP's status" in {
        read(BAD_REQUEST, Json.obj("code" -> "CODE", "reason" -> "REASON").toString) shouldBe
          Left(ErrorResponse(BAD_REQUEST, Error("CODE", "REASON")))
      }

      "return an empty response error with HIP's status when the body is empty" in {
        read(NOT_FOUND, "") shouldBe Left(ErrorResponse(NOT_FOUND, Error("EMPTY_RESPONSE", "Empty response body")))
      }

      "use the general error handling when the failures list is empty" in {
        read(INTERNAL_SERVER_ERROR, hipFailuresJson().toString) shouldBe Left(UnexpectedJsonFormat)
      }
    }

    "HIP returns a status that is neither 200 nor an error" should {

      "return UnexpectedResponse" in {
        read(NO_CONTENT, "") shouldBe Left(UnexpectedResponse)
      }
    }
  }
}
