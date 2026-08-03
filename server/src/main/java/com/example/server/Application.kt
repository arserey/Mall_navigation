package com.example.server

import com.example.mall_navigation.Users
import com.example.mall_navigation.initDatabase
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
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        // Инициализация базы данных
        initDatabase()

        install(ContentNegotiation) {
            json(Json {
                isLenient = true
                ignoreUnknownKeys = true
//                allowSpecialFloatingPointValues = true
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
            // === АВТОРИЗАЦИЯ ===
            post("/register") {
                val request = call.receiveText()
                val login = request.substringAfter("\"login\":\"").substringBefore("\"")
                val password = request.substringAfter("\"password\":\"").substringBefore("\"")

                if (login.isBlank() || password.isBlank()) {
                    call.respond(HttpStatusCode.BadRequest, "Login and password required")
                    return@post
                }

                val existing = transaction {
                    Users.select { Users.login eq login }.firstOrNull()
                }
                if (existing != null) {
                    call.respond(HttpStatusCode.Conflict, "Login already exists")
                    return@post
                }

                val newUserId = java.util.UUID.randomUUID().toString()
                transaction {
                    Users.insert {
                        it[Users.login] = login
                        it[Users.passwordHash] = password.hashCode()
                        it[Users.userId] = newUserId
                    }
                }
                call.respondText("{\"userId\":\"$newUserId\"}", ContentType.Application.Json)
            }

            post("/login") {
                val request = call.receiveText()
                val login = request.substringAfter("\"login\":\"").substringBefore("\"")
                val password = request.substringAfter("\"password\":\"").substringBefore("\"")
                val passwordHash = password.hashCode()

                val user = transaction {
                    Users.select { (Users.login eq login) and (Users.passwordHash eq passwordHash) }
                        .firstOrNull()
                }
                if (user == null) {
                    call.respond(HttpStatusCode.Unauthorized, "Invalid login or password")
                    return@post
                }
                call.respondText("{\"userId\":\"${user[Users.userId]}\"}", ContentType.Application.Json)
            }

            // === МАГАЗИНЫ ===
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

            // === МАРШРУТ ===
            post("/route") {
                try {
                    val request = call.receive<RouteRequest>()
                    println("Received: $request")
                    val response = navigationService.findPath(request)

                    // Проверяем, найден ли путь
                    if (response.points.size < 2) {
                        call.respond(HttpStatusCode.NotFound, "Маршрут не найден")
                        return@post
                    }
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