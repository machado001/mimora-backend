@file:OptIn(ExperimentalUuidApi::class)

package dev.machado001.mimora.data.repository

import dev.machado001.mimora.data.model.User
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Repository
interface UserRepository : CrudRepository<User, Uuid>