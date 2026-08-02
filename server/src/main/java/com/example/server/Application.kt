package com.example.server

import com.example.server.models.RouteRequest
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        install(ContentNegotiation) {
            json(Json {
                isLenient = true          // разрешает нестрогий JSON
                ignoreUnknownKeys = true  // игнорирует неизвестные поля
            })
        }
        install(CORS) {
            anyHost()
            allowMethod(HttpMethod.Options)
            allowMethod(HttpMethod.Post)
            allowMethod(HttpMethod.Get)
            allowHeader(HttpHeaders.ContentType)
            allowHeader("X-User-Id")
        }

        val navigationService = NavigationService()

        routing {
            get("/shops") {
                call.respond(navigationService.getAllShops())
            }
            get("/shops/floor/{floor}") {
                val floor = call.parameters["floor"]?.toIntOrNull() ?: 1
                call.respond(navigationService.getShopsByFloor(floor))
            }
            get("/shops/search") {
                val query = call.request.queryParameters["q"] ?: ""
                call.respond(navigationService.searchShops(query))
            }
            post("/route") {
                try {
                    val request = call.receive<RouteRequest>()
                    println("Received: $request")  // посмотрим, что пришло
                    val response = navigationService.findPath(request)
                    call.respond(response)
                } catch (e: Exception) {
                    println("Error: ${e.message}")
                    e.printStackTrace()
                    call.respond(HttpStatusCode.InternalServerError, "Server error: ${e.message}")
                }
            }
        }
    }.start(wait = true)
}