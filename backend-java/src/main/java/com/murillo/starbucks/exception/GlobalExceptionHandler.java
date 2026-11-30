package com.murillo.starbucks.exception;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.murillo.starbucks.dto.DetailResponse;
import com.murillo.starbucks.dto.ValidationErrorResponse;
import com.murillo.starbucks.dto.ValidationErrorResponse.FieldErrorDetail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tratamento de erros centralizado: transforma exceções em respostas JSON.
 *
 * Fica tudo declarado aqui, num lugar só, em vez de espalhar try/catch pelos controllers.
 * Todos os erros seguem o formato {"detail": ...} definido pelo contrato da API.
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

    /**
     * Corpo ausente, JSON quebrado ou valor inválido num campo
     * (ex.: "product_id": "abc", "quantity": 2.7 ou um número grande demais) -> 422.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ValidationErrorResponse handleUnreadableBody(HttpMessageNotReadableException ex) {
        JsonMappingException mappingError = findMappingError(ex);
        if (mappingError != null && !mappingError.getPath().isEmpty()) {
            // O caminho já vem com os nomes do JSON (snake_case).
            String field = mappingError.getPath().stream()
                    .map(JsonMappingException.Reference::getFieldName)
                    .collect(Collectors.joining("."));
            return singleError(field, "Valor inválido para este campo");
        }
        return singleError("body", "Corpo da requisição ausente ou com JSON inválido");
    }

    /**
     * Procura, na cadeia de causas, o primeiro JsonMappingException: é ele que guarda
     * o caminho do campo. A causa mais profunda nem sempre é ele (num número grande demais,
     * por exemplo, ela é um InputCoercionException, que não sabe qual campo falhou).
     */
    private static JsonMappingException findMappingError(Throwable ex) {
        Throwable cause = ex.getCause();
        while (cause != null) {
            if (cause instanceof JsonMappingException mappingError) {
                return mappingError;
            }
            cause = cause.getCause();
        }
        return null;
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

    /**
     * Todas as outras exceções.
     *
     * 1) Erros de requisição que o próprio Spring MVC já classifica (rota inexistente -> 404,
     *    método não suportado -> 405, Content-Type não suportado -> 415 etc.) implementam
     *    a interface ErrorResponse, que já traz o status e os cabeçalhos certos (ex.: "Allow" no 405).
     *    Devolvemos esse status com {"detail": "<nome do status>"}, ex.: {"detail": "Not Found"}.
     * 2) Qualquer outra coisa é um erro inesperado -> 500, com o erro completo no log
     *    (nunca engolir a exceção).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<DetailResponse> handleOtherErrors(Exception ex) {
        if (ex instanceof ErrorResponse requestError) {
            HttpStatusCode status = requestError.getStatusCode();
            if (status.is5xxServerError()) {
                log.error("Erro do servidor ao processar a requisição", ex);
            }
            return ResponseEntity.status(status)
                    .headers(requestError.getHeaders())
                    .body(new DetailResponse(reasonPhrase(status)));
        }

        log.error("Erro inesperado ao processar a requisição", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new DetailResponse("Erro interno do servidor"));
    }

    /** Nome padrão do status HTTP (ex.: 415 -> "Unsupported Media Type"). */
    private static String reasonPhrase(HttpStatusCode status) {
        HttpStatus knownStatus = HttpStatus.resolve(status.value());
        return knownStatus != null ? knownStatus.getReasonPhrase() : "Erro na requisição";
    }

    private static ValidationErrorResponse singleError(String field, String message) {
        return new ValidationErrorResponse(List.of(new FieldErrorDetail(field, message)));
    }
}
