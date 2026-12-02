package no.uutilsynet.testlab2testing.common

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class RestControllerAdvice {

    private val logger = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ResponseEntity<ProblemDetail> {
        val problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST)
        problem.title = "Ugyldig verdi"
        problem.detail = ex.message ?: "Ugyldig input."
        logger.error(ex.message, problem)
        return ResponseEntity.badRequest().body(problem)
    }

    @ExceptionHandler(IllegalStateException::class)
    fun handleIllegalState(ex: IllegalStateException): ResponseEntity<ProblemDetail> {
        val problem = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR)
        problem.title = "Intern serverfeil"
        problem.detail = ex.message ?: "En intern feil oppstod."
        logger.error(ex.message, problem)
        return ResponseEntity.internalServerError().body(problem)
    }

    @ExceptionHandler(NoSuchElementException::class)
    fun handleNoSuchElement(ex: NoSuchElementException): ResponseEntity<ProblemDetail> {
        val problem = ProblemDetail.forStatus(HttpStatus.NOT_FOUND)
        problem.title = "Ikke funnet"
        problem.detail = ex.message ?: "Elementet ble ikke funnet."
        logger.error(ex.message, problem)
        return ResponseEntity.notFound().build()
    }
}