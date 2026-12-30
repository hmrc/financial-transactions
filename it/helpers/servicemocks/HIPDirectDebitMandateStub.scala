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

package helpers.servicemocks

import com.github.tomakehurst.wiremock.client.WireMock._
import com.github.tomakehurst.wiremock.stubbing.StubMapping
import models.TaxRegime

import java.nio.charset.StandardCharsets.UTF_8
import java.util.Base64

object HIPDirectDebitMandateStub {

  private def url(regime: TaxRegime): String = s"/etmp/RESTAdapter/direct-debit-mandate/${regime.idType}/${regime.id}"

  private val localHipToken: String = Base64.getEncoder.encodeToString("clientId:clientSecret".getBytes(UTF_8))

  def stubGetDirectDebitMandate(regime: TaxRegime)(status: Int, body: String): StubMapping =
    stubFor(get(urlEqualTo(url(regime)))
      .withHeader("Authorization", equalTo(s"Basic $localHipToken"))
      .withHeader("correlationid", matching("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"))
      .withHeader("X-Message-Type", equalTo("DisplayDDMandate"))
      .withHeader("X-Originating-System", equalTo("MDTP"))
      .withHeader("X-Receipt-Date", matching("^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z$"))
      .withHeader("X-Regime-Type", equalTo(regime.regimeType))
      .withHeader("X-Transmitting-System", equalTo("HIP"))
      .willReturn(aResponse()
        .withStatus(status)
        .withHeader("Content-Type", "application/json")
        .withBody(body)))
}
