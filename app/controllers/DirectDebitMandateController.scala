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

import config.RegimeKeys
import controllers.actions.AuthAction
import models.{CclRegime, Error, ErrorResponse, InvalidTaxRegime, MultiError}
import play.api.libs.json.Json
import play.api.mvc.{Action, AnyContent, ControllerComponents}
import services.API5923.DirectDebitMandateService
import uk.gov.hmrc.play.bootstrap.backend.controller.BackendController
import utils.LoggerUtil

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class DirectDebitMandateController @Inject() (authenticate: AuthAction,
                                              directDebitMandateService: DirectDebitMandateService,
                                              cc: ControllerComponents)(implicit ec: ExecutionContext)
    extends BackendController(cc)
    with LoggerUtil {

  def getDirectDebitMandate(regime: String, idValue: String): Action[AnyContent] =
    authenticate.async { implicit authorisedUser =>
      regime.toUpperCase match {
        case RegimeKeys.CCL =>
          directDebitMandateService.getDirectDebitMandate(CclRegime(idValue)).map {
            case Right(directDebitMandate)                      => Ok(Json.toJson(directDebitMandate))
            case Left(ErrorResponse(status, error: Error))      => Status(status)(Json.toJson(error))
            case Left(ErrorResponse(status, error: MultiError)) => Status(status)(Json.toJson(error))
          }
        case invalidRegime =>
          logger.warn(
            s"[DirectDebitMandateController][getDirectDebitMandate] Invalid Tax Regime '$invalidRegime' received in request.")
          Future.successful(BadRequest(Json.toJson(InvalidTaxRegime)))
      }
    }
}
