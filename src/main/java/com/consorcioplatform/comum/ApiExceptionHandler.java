package com.consorcioplatform.comum;

import jakarta.persistence.OptimisticLockException;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

    @ExceptionHandler(ErroApiException.class)
    public ProblemDetail handleErroApi(ErroApiException ex) {
        return problem(ex.getStatus(), ex.getCode(), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidacao(MethodArgumentNotValidException ex) {
        String detalhes = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return problem(HttpStatus.BAD_REQUEST, "VALIDACAO",
                detalhes.isBlank() ? "Dados de entrada inválidos" : detalhes);
    }

    @ExceptionHandler({
            ConstraintViolationException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ProblemDetail handleRequisicaoInvalida(Exception ex) {
        return problem(HttpStatus.BAD_REQUEST, "VALIDACAO", "Requisição inválida: " + ex.getMessage());
    }

    @ExceptionHandler({
            ObjectOptimisticLockingFailureException.class,
            OptimisticLockException.class
    })
    public ProblemDetail handleConflitoOtimista(Exception ex) {
        return problem(HttpStatus.CONFLICT, "CONFLITO_CONCORRENCIA",
                "Conflito de concorrência ao atualizar o grupo; tente novamente");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleViolacaoIntegridade(DataIntegrityViolationException ex) {
        String mensagem = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : "";
        if (mensagem != null && mensagem.toUpperCase().contains("UK_COTA_GRUPO_NUMERO")) {
            return problem(HttpStatus.CONFLICT, "COTA_DUPLICADA", "Cota duplicada no grupo");
        }
        return problem(HttpStatus.CONFLICT, "ASSEMBLEIA_DUPLICADA",
                "Já existe apuração registrada para esta assembleia no grupo");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ProblemDetail handleMetodoNaoPermitido(HttpRequestMethodNotSupportedException ex) {
        return problem(HttpStatus.METHOD_NOT_ALLOWED, "METODO_NAO_PERMITIDO", ex.getMessage());
    }

    private ProblemDetail problem(HttpStatus status, String code, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setProperty("code", code);
        return pd;
    }
}
