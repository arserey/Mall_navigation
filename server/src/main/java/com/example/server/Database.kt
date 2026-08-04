package com.example.mall_navigation

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.transactions.transaction
import java.io.File


object Users : Table() {
    val id = integer("id").autoIncrement()
    val login = varchar("login", 128).uniqueIndex()
    val passwordHash = integer("password_hash") // упрощённо: hashCode()
    val userId = varchar("user_id", 64).uniqueIndex()
    override val primaryKey = PrimaryKey(id)
}


object RouteRequests : Table() {
    val id = integer("id").autoIncrement()
    val userId = varchar("user_id", 64).references(Users.userId)
    val timestamp = long("timestamp")
    override val primaryKey = PrimaryKey(id)
}

fun initDatabase() {
    val dbFile = File("mall.db")
    Database.connect("jdbc:sqlite:${dbFile.absolutePath}", driver = "org.sqlite.JDBC")
    transaction {
        SchemaUtils.create(Users, RouteRequests)
    }
}



