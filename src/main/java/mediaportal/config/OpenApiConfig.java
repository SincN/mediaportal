package mediaportal.config;

import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MapSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenApiCustomizer errorResponses() {
        return api -> api.getPaths().forEach((path, item) -> {
            for (var operation : item.readOperations()) {
                var responses = operation.getResponses();
                if (path.contains("{id}") || operation.getRequestBody() != null) {
                    responses.addApiResponse("400", error("Некорректные данные", true));
                }
                if (path.contains("{id}")) {
                    responses.addApiResponse("404", error("Объект не найден", false));
                }
            }
        });
    }

    private ApiResponse error(String description, boolean validation) {
        var schema = new ObjectSchema();
        schema.addProperty("type", new StringSchema());
        schema.addProperty("title", new StringSchema());
        schema.addProperty("status", new IntegerSchema());
        schema.addProperty("detail", new StringSchema());
        schema.addProperty("instance", new StringSchema());
        if (validation) {
            schema.addProperty("errors", new MapSchema().additionalProperties(new StringSchema()));
        }
        var content = new Content().addMediaType("application/problem+json", new MediaType().schema(schema));
        return new ApiResponse().description(description).content(content);
    }
}
