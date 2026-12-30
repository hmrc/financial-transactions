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

package connectors.API5923

import helpers.ComponentSpecBase
import helpers.servicemocks.HIPDirectDebitMandateStub
import models.{CclRegime, Error, ErrorResponse, MultiError}
import play.api.http.Status._
import play.api.libs.json.Json
import play.api.test.Helpers.{await, defaultAwaitTimeout}

class DirectDebitMandateConnectorISpec extends ComponentSpecBase {

  val connector: DirectDebitMandateConnector = new DirectDebitMandateConnector(httpClient, appConfig)

  val cclRegime: CclRegime = CclRegime("XACCL0000100001")

  val activeMandateJson: String = Json.obj(
    "success" -> Json.obj(
      "displayResponse" -> Json.obj(
        "ddMandateFound" -> true,
        "directDebitDetails" -> Json.obj(
          "accountHolderName" -> "Account Holder",
          "accountNumber"     -> "12345678",
          "dateCreated"       -> "2026-05-10",
          "ddPlanType"        -> "VPP",
          "ddiNumber"         -> "0000001014",
          "sortCode"          -> "123456",
          "status"            -> "Active"
        )
      )
    )
  ).toString

  "getDirectDebitMandate" should {

    "send the HIP headers and return the mandate" in {
      HIPDirectDebitMandateStub.stubGetDirectDebitMandate(cclRegime)(OK, activeMandateJson)

      val result = await(connector.getDirectDebitMandate(cclRegime))

      result.map(_.ddMandateFound) shouldBe Right(true)
      result.map(_.directDebitDetails.map(details => (details.ddiNumber, details.status))) shouldBe Right(Some(("0000001014", "Active")))
    }

    "return HIP's failures with HIP's status" in {
      val failures = Json.obj(
        "origin"   -> "HIP",
        "response" -> Json.obj("failures" -> Json.arr(Json.obj("type" -> "Service Unavailable", "reason" -> "Downstream down")))
      ).toString
      HIPDirectDebitMandateStub.stubGetDirectDebitMandate(cclRegime)(SERVICE_UNAVAILABLE, failures)

      await(connector.getDirectDebitMandate(cclRegime)) shouldBe
        Left(ErrorResponse(SERVICE_UNAVAILABLE, MultiError(Seq(Error("Service Unavailable", "Downstream down")))))
    }

    "return HIP's status when the error body is empty" in {
      HIPDirectDebitMandateStub.stubGetDirectDebitMandate(cclRegime)(NOT_FOUND, "")

      await(connector.getDirectDebitMandate(cclRegime)) shouldBe
        Left(ErrorResponse(NOT_FOUND, Error("EMPTY_RESPONSE", "Empty response body")))
    }
  }
}
