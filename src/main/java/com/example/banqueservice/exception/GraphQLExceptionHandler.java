package com.example.banqueservice.exception;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;

@Component
public class GraphQLExceptionHandler extends DataFetcherExceptionResolverAdapter {
    @Override
    protected GraphQLError resolveToSingleError(Throwable exception, DataFetchingEnvironment environment) {
        if (exception instanceof NoSuchElementException) {
            return error(environment, ErrorType.NOT_FOUND, exception.getMessage());
        }
        if (exception instanceof DateTimeParseException) {
            return error(environment, ErrorType.BAD_REQUEST,
                    "La date doit être au format yyyy-MM-dd ou yyyy/MM/dd.");
        }
        if (exception instanceof IllegalArgumentException) {
            return error(environment, ErrorType.BAD_REQUEST, "Argument de requête invalide.");
        }
        return null;
    }

    private GraphQLError error(DataFetchingEnvironment environment, ErrorType type, String message) {
        return GraphqlErrorBuilder.newError(environment)
                .errorType(type)
                .message(message)
                .build();
    }
}
