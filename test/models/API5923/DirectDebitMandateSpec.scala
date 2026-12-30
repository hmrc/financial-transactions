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

import base.SpecBase
import play.api.libs.json.Json
import utils.API5923.TestConstants._

class DirectDebitMandateSpec extends SpecBase {

  "DirectDebitMandate.hipReads" should {

    "read a found mandate, keeping only the DDI number and status" in {
      hipMandateJson("Active").asOpt(DirectDebitMandate.hipReads) shouldBe Some(mandateFound("Active"))
    }

    "read a response where no mandate was found" in {
      hipNoMandateJson.asOpt(DirectDebitMandate.hipReads) shouldBe Some(noMandateFound)
    }

    "fail when the mandate details have no DDI number" in {
      val json = Json.obj(
        "success" -> Json.obj(
          "displayResponse" -> Json.obj(
            "ddMandateFound"     -> true,
            "directDebitDetails" -> Json.obj("status" -> "Active")
          )
        )
      )

      json.validate(DirectDebitMandate.hipReads).isError shouldBe true
    }

    "fail when there is no displayResponse" in {
      Json.obj("success" -> Json.obj()).validate(DirectDebitMandate.hipReads).isError shouldBe true
    }
  }

  "DirectDebitMandate writes" should {

    "write the mandate without any bank account details" in {
      Json.toJson(mandateFound("Active")) shouldBe Json.obj(
        "ddMandateFound"     -> true,
        "directDebitDetails" -> Json.obj("ddiNumber" -> "0000001014", "status" -> "Active")
      )
    }

    "write a mandate that was not found without directDebitDetails" in {
      Json.toJson(noMandateFound) shouldBe Json.obj("ddMandateFound" -> false)
    }
  }
}
