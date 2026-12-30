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

package mocks.services

import connectors.httpParsers.DirectDebitMandateHttpParser.HttpGetResult
import models.API5923.DirectDebitMandate
import models.TaxRegime
import org.mockito.ArgumentMatchers
import org.mockito.Mockito.{reset, when}
import org.mockito.stubbing.OngoingStubbing
import org.scalatest.{BeforeAndAfterEach, Suite}
import org.scalatestplus.mockito.MockitoSugar.mock
import services.API5923.DirectDebitMandateService

import scala.concurrent.Future

trait MockDirectDebitMandateService extends BeforeAndAfterEach {
  self: Suite =>

  val mockDirectDebitMandateService: DirectDebitMandateService = mock[DirectDebitMandateService]

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockDirectDebitMandateService)
  }

  def setupMockGetDirectDebitMandate(regime: TaxRegime)(
      response: HttpGetResult[DirectDebitMandate]): OngoingStubbing[Future[HttpGetResult[DirectDebitMandate]]] =
    when(
      mockDirectDebitMandateService.getDirectDebitMandate(ArgumentMatchers.eq(regime))(ArgumentMatchers.any(), ArgumentMatchers.any())
    ).thenReturn(Future.successful(response))
}
