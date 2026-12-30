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

package utils.API5923

import models.API5923.{DirectDebitMandate, DirectDebitMandateDetails}
import play.api.libs.json.{JsObject, Json}

object TestConstants {

  val zcclReference: String = "XACCL0000100001"

  def hipMandateJson(status: String): JsObject = Json.obj(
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
          "status"            -> status
        )
      )
    )
  )

  val hipNoMandateJson: JsObject = Json.obj(
    "success" -> Json.obj(
      "displayResponse" -> Json.obj(
        "ddMandateFound" -> false
      )
    )
  )

  def mandateFound(status: String): DirectDebitMandate =
    DirectDebitMandate(ddMandateFound = true, directDebitDetails = Some(DirectDebitMandateDetails("0000001014", status)))

  val noMandateFound: DirectDebitMandate = DirectDebitMandate(ddMandateFound = false, directDebitDetails = None)

  def hipFailuresJson(failures: (String, String)*): JsObject = Json.obj(
    "origin" -> "HIP",
    "response" -> Json.obj(
      "failures" -> failures.map { case (failureType, reason) => Json.obj("type" -> failureType, "reason" -> reason) }
    )
  )
}
