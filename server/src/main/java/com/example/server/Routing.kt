package com.example.server

import com.example.mall_navigation.RouteRequests
import com.example.mall_navigation.Users
import com.example.server.models.RouteRequest
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.transaction

fun Application.configureRouting() {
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

        // === МАГАЗИНЫ (публичные, без авторизации) ===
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

        // === МАРШРУТ (защищённый, требует X-User-Id) ===
        post("/route") {
            val userId = call.request.headers["X-User-Id"]
            if (userId == null) {
                call.respond(HttpStatusCode.Unauthorized, "Missing user id")
                return@post
            }

            // опционально: логируем запрос
            transaction {
                RouteRequests.insert {
                    it[RouteRequests.userId] = userId
                    it[RouteRequests.timestamp] = System.currentTimeMillis()
                }
            }

            val request = call.receive<RouteRequest>()
            val response = navigationService.findPath(request)
            call.respond(response)
        }
    }
}