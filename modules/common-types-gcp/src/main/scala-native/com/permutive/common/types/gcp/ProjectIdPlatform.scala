/*
 * Copyright 2024-2026 Permutive Ltd. <https://permutive.com>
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

package com.permutive.common.types.gcp

import cats.Eval

private[gcp] trait ProjectIdPlatform {

  /** Not supported on Scala Native: there is no built-in HTTP client to query Google's metadata service, so this always
    * returns a `Left`. Use `ProjectId.fromString` with a value obtained some other way.
    */
  def unsafeFromGCP: Eval[Either[String, ProjectId]] =
    Eval.now(Left("ProjectId.unsafeFromGCP is not supported on Scala Native"))

}
