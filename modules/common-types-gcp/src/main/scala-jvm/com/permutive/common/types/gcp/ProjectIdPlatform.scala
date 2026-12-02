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

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse.BodyHandlers
import java.time.Duration

import cats.Eval
import cats.syntax.all._

private[gcp] trait ProjectIdPlatform {

  /** Tries to retrieve the current ProjectId from Google's metadata service.
    *
    * This method will only return a valid project ID if run inside a workload.
    */
  def unsafeFromGCP: Eval[Either[String, ProjectId]] = Eval.defer {
    val uri = sys.props
      .get("google.metadata")
      .getOrElse("http://metadata.google.internal")

    val request = HttpRequest
      .newBuilder()
      .GET()
      .uri(URI.create(s"$uri/computeMetadata/v1/project/project-id"))
      .header("Metadata-Flavor", "Google")
      .timeout(Duration.ofSeconds(3))
      .build()

    val client = HttpClient.newHttpClient()

    Eval.later {
      Either
        .catchNonFatal(client.send(request, BodyHandlers.ofString()))
        .leftMap(t => uri + " " + Option(t.getMessage()).getOrElse(s"$t"))
        .filterOrElse(_.statusCode() === 200, "Unable to retrieve project-id from GCP")
        .map(_.body())
        .flatMap(ProjectId.fromString)
    }
  }

}
