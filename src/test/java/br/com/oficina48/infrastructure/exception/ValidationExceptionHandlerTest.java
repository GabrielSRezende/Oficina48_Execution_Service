package br.com.oficina48.infrastructure.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class ValidationExceptionHandlerTest {

    private final ValidationExceptionHandler handler = new ValidationExceptionHandler();

    @Test
    void deveRetornarNotFoundParaEntityNotFoundException() {
        EntityNotFoundException exception = new EntityNotFoundException(
                "Recurso com id [%s] não encontrado",
                1L
        );

        ResponseEntity<ErrorResponse> response = handler.handleEntityNotFound(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().status());
    }

    @Test
    void deveRetornarConflictParaEntityAlreadyExistsException() {
        EntityAlreadyExistsException exception = new EntityAlreadyExistsException(
                "Recurso já existe",
                "Valor"
        );

        ResponseEntity<ErrorResponse> response = handler.handleEntityAlreadyExists(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(409, response.getBody().status());
    }

    @Test
    void deveRetornarBadRequestParaInvalidFieldException() {
        InvalidFieldException exception = new InvalidFieldException(
                "Campo inválido",
                "Erro no campo"
        );

        ResponseEntity<ErrorResponse> response = handler.handleInvalidField(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().status());
    }

    @Test
    void deveRetornarBadRequestParaBusinessException() {
        BusinessException exception = new BusinessException(
                "Regra de negócio violada"
        );

        ResponseEntity<ErrorResponse> response = handler.handleBusinessException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().status());
    }
}