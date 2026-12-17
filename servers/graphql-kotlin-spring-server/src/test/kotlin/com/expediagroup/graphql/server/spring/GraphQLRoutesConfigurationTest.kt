/*
 * Copyright 2026 Expedia, Inc
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.expediagroup.graphql.server.spring

import com.expediagroup.graphql.server.spring.execution.SpringGraphQLServer
import com.expediagroup.graphql.server.types.GraphQLRequest
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient

class GraphQLRoutesConfigurationTest {

    @Test
    fun `reject a malformed Accept header before executing a mutation`() {
        val server = mockk<SpringGraphQLServer>()
        val config = GraphQLConfigurationProperties(packages = emptyList())
        val routes = GraphQLRoutesConfiguration(config, server).graphQLRoutes()

        WebTestClient.bindToRouterFunction(routes).build()
            .post()
            .uri("/graphql")
            .header(HttpHeaders.ACCEPT, "not-a-type")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(GraphQLRequest("mutation { createOrder }"))
            .exchange()
            .expectStatus().isBadRequest

        coVerify(exactly = 0) { server.execute(any()) }
    }
}
