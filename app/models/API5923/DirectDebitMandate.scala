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

package models.API5923

import play.api.libs.json._

case class DirectDebitMandateDetails(ddiNumber: String, status: String)

object DirectDebitMandateDetails {
  implicit val format: OFormat[DirectDebitMandateDetails] = Json.format[DirectDebitMandateDetails]
}

case class DirectDebitMandate(ddMandateFound: Boolean, directDebitDetails: Option[DirectDebitMandateDetails])

object DirectDebitMandate {

  implicit val format: OFormat[DirectDebitMandate] = Json.format[DirectDebitMandate]

  val hipReads: Reads[DirectDebitMandate] = (__ \ "success" \ "displayResponse").read[DirectDebitMandate]
}
