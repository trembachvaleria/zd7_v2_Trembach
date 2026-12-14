package com.example.zd7_v2_trembach.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface CinemaDao {

    @Insert
    fun insertClient(client: Client)

    // Вход по логину и паролю
    @Query("SELECT * FROM Client WHERE login = :login AND password = :password")
    fun getClient(login: String, password: String): Client?

    // Вход по логину, паролю и почте
    @Query("SELECT * FROM Client WHERE login = :login AND password = :password AND email = :email")
    fun getClientByEmail(login: String, password: String, email: String): Client?

    // Получить клиента по логину
    @Query("SELECT * FROM Client WHERE login = :login")
    fun getClientByLogin(login: String): Client?

    // Получить клиента по логину, исключая текущего
    @Query("SELECT * FROM Client WHERE login = :login AND id != :currentId")
    fun getClientByLoginExceptId(login: String, currentId: Int): Client?

    // Получить клиента по Email
    @Query("SELECT * FROM Client WHERE email = :email")
    fun getClientByEmailOnly(email: String): Client?

    // Получить клиента по Email, исключая текущего
    @Query("SELECT * FROM Client WHERE email = :email AND id != :currentId")
    fun getClientByEmailExceptId(email: String, currentId: Int): Client?

    // Получить всех клиентов
    @Query("SELECT * FROM Client")
    fun getAllClients(): List<Client>

    // Получить клиента по ID
    @Query("SELECT * FROM Client WHERE id = :id")
    fun getClientById(id: Int): Client?

    // Обновить данные клиента
    @Update
    fun updateClient(client: Client)

    // Удалить клиента по ID
    @Query("DELETE FROM Client WHERE id = :id")
    fun deleteClient(id: Int)


    @Insert
    fun insertMovie(movie: Movie)

    @Update
    fun updateMovie(movie: Movie)

    @Query("SELECT * FROM Movie")
    fun getAllMovies(): List<Movie>

    // Поиск по названию
    @Query("SELECT * FROM Movie WHERE title LIKE '%' || :query || '%'")
    fun searchMovies(query: String): List<Movie>

    // Фильтрация по жанру
    @Query("SELECT * FROM Movie WHERE genre LIKE '%' || :genre || '%'")
    fun getMoviesByGenre(genre: String): List<Movie>

    @Query("SELECT * FROM Movie WHERE id = :id")
    fun getMovieById(id: Int): Movie?

    @Query("DELETE FROM Movie WHERE id = :id")
    fun deleteMovie(id: Int)


    @Insert
    fun insertTicket(ticket: Ticket)

    // Получить билеты конкретного клиента
    @Query("SELECT * FROM Ticket WHERE clientId = :clientId")
    fun getTicketsByClient(clientId: Int): List<Ticket>

    // Проверка купил ли уже этот клиент билет на этот фильм и это время
    @Query("SELECT * FROM Ticket WHERE clientId = :clientId AND movieId = :movieId AND time = :time")
    fun getTicketForClient(clientId: Int, movieId: Int, time: String): Ticket?

    // Получить все билеты
    @Query("SELECT * FROM Ticket")
    fun getAllTickets(): List<Ticket>
}