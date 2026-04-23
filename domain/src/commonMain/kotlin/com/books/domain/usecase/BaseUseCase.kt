package com.books.domain.usecase

interface BaseUseCase<in Input, out Output> {
    fun call(input: Input): Output
}

interface SuspendBaseUseCase<in Input, out Output> {
    suspend fun call(input: Input): Output
}

interface NoInputUseCase<out Output> {
    fun call(): Output
}

interface SuspendNoInputUseCase<out Output> {
    suspend fun call(): Output
}
