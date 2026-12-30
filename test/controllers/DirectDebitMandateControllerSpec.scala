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

import base.SpecBase
import controllers.actions.AuthActionImpl
import mocks.auth.MockMicroserviceAuthorisedFunctions
import mocks.services.MockDirectDebitMandateService
import models._
import org.mockito.Mockito.verifyNoInteractions
import play.api.http.Status
import play.api.libs.json.Json
import play.api.test.Helpers.{contentAsJson, defaultAwaitTimeout, status}
import utils.API5923.TestConstants.{mandateFound, noMandateFound, zcclReference}

class DirectDebitMandateControllerSpec extends SpecBase with MockDirectDebitMandateService with MockMicroserviceAuthorisedFunctions {

  object TestController
      extends DirectDebitMandateController(new AuthActionImpl(mockAuth, controllerComponents), mockDirectDebitMandateService, controllerComponents)

  val cclRegime: CclRegime = CclRegime(zcclReference)

  "getDirectDebitMandate" when {

    "the regime is CCL" should {

      "return 200 with the mandate" in {
        setupMockGetDirectDebitMandate(cclRegime)(Right(mandateFound("Active")))
        val result = TestController.getDirectDebitMandate("ccl", zcclReference)(fakeRequest)

        status(result) shouldBe Status.OK
        contentAsJson(result) shouldBe Json.toJson(mandateFound("Active"))
      }

      "accept the regime in upper case" in {
        setupMockGetDirectDebitMandate(cclRegime)(Right(noMandateFound))
        val result = TestController.getDirectDebitMandate("CCL", zcclReference)(fakeRequest)

        status(result) shouldBe Status.OK
        contentAsJson(result) shouldBe Json.toJson(noMandateFound)
      }

      "return HIP's status with a single error" in {
        val error = Error("CODE", "REASON")
        setupMockGetDirectDebitMandate(cclRegime)(Left(ErrorResponse(Status.NOT_FOUND, error)))
        val result = TestController.getDirectDebitMandate("ccl", zcclReference)(fakeRequest)

        status(result) shouldBe Status.NOT_FOUND
        contentAsJson(result) shouldBe Json.toJson(error)
      }

      "return HIP's status with multiple errors" in {
        val error = MultiError(Seq(Error("TYPE 1", "REASON 1"), Error("TYPE 2", "REASON 2")))
        setupMockGetDirectDebitMandate(cclRegime)(Left(ErrorResponse(Status.SERVICE_UNAVAILABLE, error)))
        val result = TestController.getDirectDebitMandate("ccl", zcclReference)(fakeRequest)

        status(result) shouldBe Status.SERVICE_UNAVAILABLE
        contentAsJson(result) shouldBe Json.toJson(error)
      }
    }

    "the regime is not supported" should {

      "return 400 INVALID_TAX_REGIME without calling the service" in {
        val result = TestController.getDirectDebitMandate("vat", zcclReference)(fakeRequest)

        status(result) shouldBe Status.BAD_REQUEST
        contentAsJson(result) shouldBe Json.toJson(InvalidTaxRegime)
        verifyNoInteractions(mockDirectDebitMandateService)
      }
    }

    "the user is not authenticated" should {

      "return 401 without calling the service" in {
        setupMockAuthorisationException()
        val result = TestController.getDirectDebitMandate("ccl", zcclReference)(fakeRequest)

        status(result) shouldBe Status.UNAUTHORIZED
        contentAsJson(result) shouldBe Json.toJson(UnauthenticatedError)
        verifyNoInteractions(mockDirectDebitMandateService)
      }
    }
  }
}
