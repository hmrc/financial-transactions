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

import config.MicroserviceAppConfig
import connectors.httpParsers.DirectDebitMandateHttpParser.{DirectDebitMandateReads, HttpGetResult}
import models.API5923.DirectDebitMandate
import models.{Error, ErrorResponse, TaxRegime}
import play.api.http.Status.BAD_GATEWAY
import uk.gov.hmrc.http.client.HttpClientV2
import uk.gov.hmrc.http.{HeaderCarrier, HttpException, StringContextOps}
import utils.LoggerUtil

import java.net.URL
import java.time.{LocalDateTime, ZoneOffset}
import java.util.UUID.randomUUID
import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class DirectDebitMandateConnector @Inject() (http: HttpClientV2, appConfig: MicroserviceAppConfig) extends LoggerUtil {

  private[connectors] def directDebitMandateUrl(regime: TaxRegime): URL =
    url"${appConfig.hipUrl}/etmp/RESTAdapter/direct-debit-mandate/${regime.idType}/${regime.id}"

  def getDirectDebitMandate(regime: TaxRegime)(implicit
      headerCarrier: HeaderCarrier,
      ec: ExecutionContext): Future[HttpGetResult[DirectDebitMandate]] = {

    val correlationId = randomUUID().toString
    val receiptDate   = LocalDateTime.now(ZoneOffset.UTC).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"))
    val url           = directDebitMandateUrl(regime)

    val hipHeaders = Seq(
      "Authorization"         -> s"Basic ${appConfig.hipToken}",
      "correlationid"         -> correlationId,
      "X-Message-Type"        -> "DisplayDDMandate",
      "X-Originating-System"  -> "MDTP",
      "X-Receipt-Date"        -> receiptDate,
      "X-Regime-Type"         -> regime.regimeType,
      "X-Transmitting-System" -> "HIP"
    )

    logger.info(s"[DirectDebitMandateConnector][getDirectDebitMandate] - Calling GET $url\nCorrelation ID: $correlationId")

    val hc = headerCarrier.copy(authorization = None)
    http
      .get(url)(hc)
      .setHeader(hipHeaders: _*)
      .execute[HttpGetResult[DirectDebitMandate]](DirectDebitMandateReads, ec)
      .recover { case ex: HttpException =>
        logger.warn(s"[DirectDebitMandateConnector][getDirectDebitMandate] - HTTP exception received: ${ex.message}")
        Left(ErrorResponse(BAD_GATEWAY, Error("BAD_GATEWAY", ex.message)))
      }
  }
}
