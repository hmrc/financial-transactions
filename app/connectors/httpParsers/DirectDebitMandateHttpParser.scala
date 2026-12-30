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

import models.API1811.HipWrappedError
import models.API5923.DirectDebitMandate
import models.{Error, ErrorResponse, InvalidJsonResponse, MultiError, UnexpectedJsonFormat, UnexpectedResponse}
import play.api.http.Status.OK
import play.api.libs.json.{JsValue, Json}
import uk.gov.hmrc.http.{HttpReads, HttpResponse}
import utils.LoggerUtil

import scala.util.Try

object DirectDebitMandateHttpParser extends ResponseHttpParsers with LoggerUtil {

  implicit object DirectDebitMandateReads extends HttpReads[HttpGetResult[DirectDebitMandate]] {
    override def read(method: String, url: String, response: HttpResponse): HttpGetResult[DirectDebitMandate] =
      response.status match {
        case OK =>
          parseJson(response.body) match {
            case Some(json) => handleSuccess(json)
            case None =>
              logger.warn("[DirectDebitMandateReads][read] Invalid JSON in successful HIP response")
              Left(InvalidJsonResponse)
          }
        case status if status >= 400 && status < 600 =>
          logger.warn(s"[DirectDebitMandateReads][read] $status returned from HIP")
          hipFailures(response).getOrElse(handleErrorResponse(response))
        case status =>
          logger.warn(s"[DirectDebitMandateReads][read] Unexpected status $status returned from HIP")
          Left(UnexpectedResponse)
      }
  }

  private def handleSuccess(json: JsValue): HttpGetResult[DirectDebitMandate] =
    json.validate[DirectDebitMandate](DirectDebitMandate.hipReads).asEither.left.map { errors =>
      logger.warn(s"[DirectDebitMandateReads][read] Successful HIP response did not match the expected format: $errors")
      UnexpectedJsonFormat
    }

  private def hipFailures(response: HttpResponse): Option[HttpGetResult[DirectDebitMandate]] =
    parseJson(response.body)
      .flatMap(json => (json \ "response" \ "failures").asOpt[Seq[HipWrappedError]])
      .filter(_.nonEmpty)
      .map(failures => Left(ErrorResponse(response.status, MultiError(failures.map(f => Error(f.`type`, f.reason))))))

  private def parseJson(body: String): Option[JsValue] =
    Try(Json.parse(body)).toOption
}
