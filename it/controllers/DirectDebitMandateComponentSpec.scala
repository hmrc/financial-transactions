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

package controllers

import com.github.tomakehurst.wiremock.client.WireMock._
import helpers.ComponentSpecBase
import helpers.servicemocks.{AuthStub, HIPDirectDebitMandateStub}
import models.CclRegime
import play.api.http.Status._
import play.api.libs.json.Json

class DirectDebitMandateComponentSpec extends ComponentSpecBase {

  val cclRegime: CclRegime = CclRegime("XACCL0000100001")

  override def beforeEach(): Unit = {
    super.beforeEach()
    resetWiremock()
  }

  "GET /financial-transactions/direct-debit-mandate/ccl/:idValue" should {

    "return 200 with the DDI number and status only" in {
      isAuthorised()

      And("I wiremock stub a successful HIP Direct Debit mandate response")
      HIPDirectDebitMandateStub.stubGetDirectDebitMandate(cclRegime)(OK, Json.obj(
        "success" -> Json.obj("displayResponse" -> Json.obj(
          "ddMandateFound" -> true,
          "directDebitDetails" -> Json.obj(
            "accountHolderName" -> "Account Holder",
            "accountNumber"     -> "12345678",
            "sortCode"          -> "123456",
            "ddiNumber"         -> "0000001014",
            "status"            -> "Active"
          )
        ))
      ).toString)

      When(s"I call GET /financial-transactions/direct-debit-mandate/ccl/${cclRegime.id}")
      val res = DirectDebitMandate.getDirectDebitMandate("ccl", cclRegime.id)

      Then("a successful response is returned without bank details")
      res should have(
        httpStatus(OK),
        jsonBodyAs(Json.obj(
          "ddMandateFound"     -> true,
          "directDebitDetails" -> Json.obj("ddiNumber" -> "0000001014", "status" -> "Active")
        ))
      )
    }

    "return HIP's error status" in {
      isAuthorised()

      And("I wiremock stub an error response from HIP")
      HIPDirectDebitMandateStub.stubGetDirectDebitMandate(cclRegime)(INTERNAL_SERVER_ERROR,
        Json.obj("code" -> "SERVER_ERROR", "reason" -> "HIP failed").toString)

      When(s"I call GET /financial-transactions/direct-debit-mandate/ccl/${cclRegime.id}")
      val res = DirectDebitMandate.getDirectDebitMandate("ccl", cclRegime.id)

      Then("HIP's error status is returned")
      res should have(
        httpStatus(INTERNAL_SERVER_ERROR),
        jsonBodyAs(Json.obj("code" -> "SERVER_ERROR", "reason" -> "HIP failed"))
      )
    }

    "return 400 for an unsupported regime" in {
      isAuthorised()

      When(s"I call GET /financial-transactions/direct-debit-mandate/vat/${cclRegime.id}")
      val res = DirectDebitMandate.getDirectDebitMandate("vat", cclRegime.id)

      Then("a bad request is returned and HIP is not called")
      res should have(httpStatus(BAD_REQUEST))
      verify(0, getRequestedFor(urlMatching("/etmp/.*")))
    }

    "return 401 without calling HIP when the user has no session" in {
      Given("I wiremock stub a no-session response from auth")
      AuthStub.stubNoActiveSession()

      When(s"I call GET /financial-transactions/direct-debit-mandate/ccl/${cclRegime.id}")
      val res = DirectDebitMandate.getDirectDebitMandate("ccl", cclRegime.id)

      Then("an unauthorised response is returned and HIP is not called")
      res should have(httpStatus(UNAUTHORIZED))
      verify(0, getRequestedFor(urlMatching("/etmp/.*")))
    }
  }
}
