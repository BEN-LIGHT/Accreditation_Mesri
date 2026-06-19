package univ.gov.campusfaso.accreditations_service.config.errors;/*
package univ.gov.campusfaso.prix_excellence_service.config.errors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Set;
import java.util.StringJoiner;

import static org.springframework.http.HttpStatus.BAD_REQUEST;


*/
/**
 * Cette classe permet de traiter les exceptions qui surviennent lors de l'appel
 * des API.
 *
 * @author : <A HREF="mailto:lankoande.yabo.dev@gmail.com">Yienouyaba LANKOANDE (YaboLANK)</A>
 * @version : 1.0
 * Copyright (c) 2021 All rights reserved.
 * @since : 14/05/2021 à 12:18
 *//*

@RestControllerAdvice
@RestController
@Slf4j
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

    */
/**
     * Constructeur par défaut.
     *//*

    public RestExceptionHandler() {
        super();
    }

    */
/**
     * Cette exception survient lorsque l'API ne peut pas lire une message HTTP
     * (Exple : lorsque l'URI est malformée).
     *
     * @param ex      HttpMessageNotReadableException
     * @param headers Contenu de l'entête
     * @param status  Status
     * @param request WebRequest
     * @return un objet de type ResponseEntity
     *//*

    @Override
    public ResponseEntity<Object> handleHttpMessageNotReadable(
            final HttpMessageNotReadableException ex,
            final HttpHeaders headers,
            final HttpStatus status,
            final WebRequest request) {

        log.warn("--Requete JSON mal formattée--");

        ApiError detailErreur = new ApiError(BAD_REQUEST, "Requete JSON mal formattée", ex);
        return handleExceptionInternal(ex,
                detailErreur,
                headers,
                detailErreur.getStatus(),
                request);
    }

    */
/**
     * Gérer l'exception, des requêtes contenant des données invalides.
     *
     * @param ex
     * @param headers
     * @param status
     * @param request
     * @return
     *//*

    @Override
    public ResponseEntity<Object> handleMethodArgumentNotValid(
            final MethodArgumentNotValidException ex,
            final HttpHeaders headers,
            final HttpStatus status,
            final WebRequest request) {
        StringJoiner errors = new StringJoiner("|");
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.add(error.getDefaultMessage());
        }
        for (ObjectError error : ex.getBindingResult().getGlobalErrors()) {
            errors.add(error.getDefaultMessage());
        }
        ApiError detailErreur = new ApiError(BAD_REQUEST,
                errors.toString(), ex);

        return handleExceptionInternal(ex,
                detailErreur,
                headers,
                detailErreur.getStatus(),
                request);
    }

    */
/**
     * Cette exception se produit dans le cas des erreurs de type 404.
     *
     * @param ex      NoHandlerFoundException
     * @param headers Contenu de l'entête
     * @param status  Status
     * @param request WebRequest
     * @return un objet de type ResponseEntity
     *//*

    @Override
    public ResponseEntity<Object> handleNoHandlerFoundException(
            final NoHandlerFoundException ex,
            final HttpHeaders headers,
            final HttpStatus status,
            final WebRequest request) {
        String message = "No handler found for " + ex.getHttpMethod()
                + " " + ex.getRequestURL();

        log.warn("--{}--", message);

        ApiError detailErreur = new ApiError(HttpStatus.NOT_FOUND,
                message, ex);
        return new ResponseEntity<>(detailErreur, new HttpHeaders(),
                detailErreur.getStatus());
    }

    */
/**
     * Cette exception ce produit lorsque l'utilisateur envoie une demande avec
     * une méthode HTTP non prise en compte.
     *
     * @param ex      HttpRequestMethodNotSupportedException
     * @param headers contenu de l'entête du message
     * @param status  Etat
     * @param request WebRequest
     * @return un objet de type ResponseEntity
     *//*

    @Override
    public ResponseEntity<Object> handleHttpRequestMethodNotSupported(
            final HttpRequestMethodNotSupportedException ex,
            final HttpHeaders headers,
            final HttpStatus status,
            final WebRequest request) {

        StringBuilder builder = new StringBuilder();
        builder.append(ex.getMethod());
        Set<HttpMethod> supportedHttpMethods = ex.getSupportedHttpMethods();
        if (supportedHttpMethods != null) {
            builder.append(
                    " method is not supported for this request. Supported methods are : ");
            supportedHttpMethods.forEach(t -> builder.append(t).append(" | "));
        }

        log.warn("--{}--", builder.toString());

        ApiError detailErreur = new ApiError(HttpStatus.METHOD_NOT_ALLOWED,
                builder.toString(), ex);
        return new ResponseEntity<>(detailErreur, new HttpHeaders(), detailErreur.getStatus());
    }

    */
/**
     * Cette exception se produit lorsque le client envoie une demande avec un
     * type non supporté.
     *
     * @param ex      HttpMediaTypeNotSupportedException
     * @param headers Contenu de l'entête
     * @param status  Etat
     * @param request WebRequest
     * @return un objet de type ResponseEntity
     *//*

    @Override
    public ResponseEntity<Object> handleHttpMediaTypeNotSupported(
            final HttpMediaTypeNotSupportedException ex,
            final HttpHeaders headers,
            final HttpStatus status,
            final WebRequest request) {
        StringBuilder builder = new StringBuilder();
        builder.append(ex.getContentType());
        builder.append(" media type is not supported. Supported media types are ");
        ex.getSupportedMediaTypes().forEach(t -> builder.append(t).append(" | "));

        log.warn("--{}--", builder.toString());

        ApiError detailErreur = new ApiError(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                builder.substring(0, builder.length() - 2), ex);
        return new ResponseEntity<>(detailErreur, new HttpHeaders(),
                detailErreur.getStatus());
    }

    */
/**
     * Handle MissingServletRequestParameterException. Triggered when a 'required' request parameter is missing.
     *
     * @param ex      MissingServletRequestParameterException
     * @param headers HttpHeaders
     * @param status  HttpStatus
     * @param request WebRequest
     * @return the ApiError object
     *//*

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
            final MissingServletRequestParameterException ex, final HttpHeaders headers,
            final HttpStatus status, final WebRequest request) {
        String error = ex.getParameterName() + " parameter is missing";
        ApiError detailErreur = new ApiError(BAD_REQUEST, error, ex);
        return new ResponseEntity<>(detailErreur, detailErreur.getStatus());
    }

}
*/
