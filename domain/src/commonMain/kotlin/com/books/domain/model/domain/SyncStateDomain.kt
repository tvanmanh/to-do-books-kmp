package com.books.domain.model.domain

enum class SyncStateDomain {
    IDLE,
    RUNNING,
    SUCCESS,
    ERROR,
    CONFLICT,
}
