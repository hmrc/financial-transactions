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

import base.SpecBase
import connectors.httpParsers.DirectDebitMandateHttpParser.HttpGetResult
import mocks.MockHttp
import models.API5923.DirectDebitMandate
import models.{CclRegime, Error, ErrorResponse}
import play.api.http.Status.{BAD_GATEWAY, SERVICE_UNAVAILABLE}
import play.api.test.Helpers.{await, defaultAwaitTimeout}
import uk.gov.hmrc.http.{GatewayTimeoutException, StringContextOps}
import utils.API5923.TestConstants.{mandateFound, zcclReference}

import scala.concurrent.Future

class DirectDebitMandateConnectorSpec extends SpecBase with MockHttp {

  val connector = new DirectDebitMandateConnector(mockHttpClientV2, mockAppConfig)

  val cclRegime: CclRegime = CclRegime(zcclReference)

  "directDebitMandateUrl" should {

    "build the HIP URL from the regime's id type and id" in {
      connector.directDebitMandateUrl(cclRegime) shouldBe
        url"${mockAppConfig.hipUrl}/etmp/RESTAdapter/direct-debit-mandate/ZCCL/XACCL0000100001"
    }

    "encode the id so it cannot change the path" in {
      connector.directDebitMandateUrl(CclRegime("../X")).toString shouldBe
        s"${mockAppConfig.hipUrl}/etmp/RESTAdapter/direct-debit-mandate/ZCCL/..%2FX"
    }
  }

  "getDirectDebitMandate" should {

    "return the parsed result" in {
      val success: HttpGetResult[DirectDebitMandate] = Right(mandateFound("Active"))
      setupMockHttpGetV2(connector.directDebitMandateUrl(cclRegime))(Future.successful(success))

      await(connector.getDirectDebitMandate(cclRegime)) shouldBe success
    }

    "return an error from HIP unchanged" in {
      val failure: HttpGetResult[DirectDebitMandate] = Left(ErrorResponse(SERVICE_UNAVAILABLE, Error("CODE", "REASON")))
      setupMockHttpGetV2(connector.directDebitMandateUrl(cclRegime))(Future.successful(failure))

      await(connector.getDirectDebitMandate(cclRegime)) shouldBe failure
    }

    "return a 502 when the call fails with an HTTP exception" in {
      val exception = new GatewayTimeoutException("Request timed out")
      setupMockHttpGetV2(connector.directDebitMandateUrl(cclRegime))(Future.failed(exception))

      await(connector.getDirectDebitMandate(cclRegime)) shouldBe
        Left(ErrorResponse(BAD_GATEWAY, Error("BAD_GATEWAY", "Request timed out")))
    }

    "not absorb a failure that is not an HTTP exception" in {
      val exception = new IllegalStateException("not an HTTP failure")
      setupMockHttpGetV2(connector.directDebitMandateUrl(cclRegime))(Future.failed(exception))

      intercept[IllegalStateException](await(connector.getDirectDebitMandate(cclRegime))) shouldBe exception
    }
  }
}
