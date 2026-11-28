package com.murillo.starbucks.exception;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.murillo.starbucks.dto.DetailResponse;
import com.murillo.starbucks.dto.ValidationErrorResponse;
import com.murillo.starbucks.dto.ValidationErrorResponse.FieldErrorDetail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tratamento de erros centralizado: transforma exceções em respostas JSON.
 *
 * No FastAPI isso já vem pronto (HTTPException vira {"detail": ...} e erro do Pydantic vira 422).
 * No Spring a gente declara aqui, num lugar só, em vez de espalhar try/catch pelos controllers.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Converte nomes Java (customerName) para os nomes do JSON (customer_name). */
    private static final PropertyNamingStrategies.SnakeCaseStrategy SNAKE_CASE =
            new PropertyNamingStrategies.SnakeCaseStrategy();

    /** Produto ou pedido inexistente -> 404 {"detail": "Pedido não encontrado"}. */
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public DetailResponse handleNotFound(ResourceNotFoundException ex) {
        return new DetailResponse(ex.getMessage());
    }

    /** Alguma regra do @Valid falhou (nome vazio, quantidade 0, tamanho inválido...) -> 422. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ValidationErrorResponse handleValidation(MethodArgumentNotValidException ex) {
        List<FieldErrorDetail> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldErrorDetail(SNAKE_CASE.translate(error.getField()), error.getDefaultMessage()))
                // ordena para a resposta sair sempre na mesma ordem
                .sorted(Comparator.comparing(FieldErrorDetail::field).thenComparing(FieldErrorDetail::message))
                .toList();
        return new ValidationErrorResponse(errors);
    }

    /** Corpo ausente, JSON quebrado ou tipo errado (ex.: "product_id": "abc") -> 422. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ValidationErrorResponse handleUnreadableBody(HttpMessageNotReadableException ex) {
        if (ex.getMostSpecificCause() instanceof JsonMappingException mappingError
                && !mappingError.getPath().isEmpty()) {
            // O caminho já vem com os nomes do JSON (snake_case).
            String field = mappingError.getPath().stream()
                    .map(JsonMappingException.Reference::getFieldName)
                    .collect(Collectors.joining("."));
            return singleError(field, "Valor com tipo inválido");
        }
        return singleError("body", "Corpo da requisição ausente ou com JSON inválido");
    }

    /** Parâmetro da URL com tipo errado (ex.: DELETE /orders/abc) -> 422. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ValidationErrorResponse handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = Integer.class.equals(ex.getRequiredType())
                ? "Deve ser um número inteiro"
                : "Valor com tipo inválido";
        return singleError(ex.getName(), message);
    }

    /** Rota inexistente -> 404 com o mesmo corpo do FastAPI. */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public DetailResponse handleUnknownRoute(NoResourceFoundException ex) {
        return new DetailResponse("Not Found");
    }

    /** Método HTTP não suportado na rota (ex.: PUT /orders) -> 405 com o mesmo corpo do FastAPI. */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public DetailResponse handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        return new DetailResponse("Method Not Allowed");
    }

    /** Qualquer erro inesperado -> 500, registrando o erro completo no log (nunca engolir a exceção). */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public DetailResponse handleUnexpected(Exception ex) {
        log.error("Erro inesperado ao processar a requisição", ex);
        return new DetailResponse("Erro interno do servidor");
    }

    private static ValidationErrorResponse singleError(String field, String message) {
        return new ValidationErrorResponse(List.of(new FieldErrorDetail(field, message)));
    }
}
