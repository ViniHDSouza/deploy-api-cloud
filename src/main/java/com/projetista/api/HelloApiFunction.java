package com.projetista.api;

import com.microsoft.azure.functions.ExecutionContext;
import com.microsoft.azure.functions.HttpMethod;
import com.microsoft.azure.functions.HttpRequestMessage;
import com.microsoft.azure.functions.HttpResponseMessage;
import com.microsoft.azure.functions.HttpStatus;
import com.microsoft.azure.functions.annotation.AuthorizationLevel;
import com.microsoft.azure.functions.annotation.FunctionName;
import com.microsoft.azure.functions.annotation.HttpTrigger;

import java.util.Optional;

/**
 * API simples para demonstrar o processo de deploy na nuvem.
 */
public class HelloApiFunction {

    /**
     * Endpoint de saudação para verificar se o deploy foi bem-sucedido.
     *
     * @param request O objeto da requisição HTTP.
     * @param context O contexto de execução.
     * @return Resposta HTTP com mensagem de sucesso.
     */
    @FunctionName("hello")
    public HttpResponseMessage run(
            @HttpTrigger(
                name = "req",
                methods = {HttpMethod.GET},
                authLevel = AuthorizationLevel.ANONYMOUS)
            HttpRequestMessage<Optional<String>> request,
            final ExecutionContext context) {

        context.getLogger().info("API de demonstração acessada com sucesso.");

        String name = request.getQueryParameters().getOrDefault("name", "Mundo Cloud");

        return request.createResponseBuilder(HttpStatus.OK)
                .body("{\"message\": \"Olá, " + name + "! Seu deploy na nuvem funcionou perfeitamente.\"}")
                .header("Content-Type", "application/json")
                .build();
    }
}
