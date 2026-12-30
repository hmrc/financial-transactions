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

package services.API5923

import base.SpecBase
import mocks.connectors.MockDirectDebitMandateConnector
import models.{CclRegime, Error, ErrorResponse}
import play.api.http.Status.SERVICE_UNAVAILABLE
import play.api.test.Helpers.{await, defaultAwaitTimeout}
import utils.API5923.TestConstants.{mandateFound, zcclReference}

class DirectDebitMandateServiceSpec extends SpecBase with MockDirectDebitMandateConnector {

  val service = new DirectDebitMandateService(mockDirectDebitMandateConnector)

  val cclRegime: CclRegime = CclRegime(zcclReference)

  "The .getDirectDebitMandate method" should {

    "return the mandate from the connector" in {
      val successResponse = Right(mandateFound("Active"))
      setupMockGetDirectDebitMandateCall(cclRegime)(successResponse)

      await(service.getDirectDebitMandate(cclRegime)) shouldBe successResponse
    }

    "return an error from the connector" in {
      val errorResponse = Left(ErrorResponse(SERVICE_UNAVAILABLE, Error("CODE", "REASON")))
      setupMockGetDirectDebitMandateCall(cclRegime)(errorResponse)

      await(service.getDirectDebitMandate(cclRegime)) shouldBe errorResponse
    }
  }
}
