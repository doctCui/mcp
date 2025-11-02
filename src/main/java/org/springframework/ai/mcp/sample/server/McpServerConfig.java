package org.springframework.ai.mcp.sample.server;

import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.WebFilter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.slf4j.MDC;

@Configuration
public class McpServerConfig {

    @Value("${mcp.auth.token}")
    private String authToken;

    // 将两个服务的工具统一注册，交由 Spring AI MCP 自动配置创建服务器与传输（Streamable HTTP）
    @Bean
    public ToolCallbackProvider toolCallbacks(WeatherService weatherService, CustomerService customerService) {
        return MethodToolCallbackProvider.builder().toolObjects(weatherService, customerService).build();
    }

    // 合并 prompts，自动被服务器拾取
    @Bean
    public List<McpServerFeatures.SyncPromptSpecification> prompts() {
        List<McpServerFeatures.SyncPromptSpecification> list = new ArrayList<>();

        List<McpSchema.PromptArgument> args1 = new ArrayList<>();
        args1.add(new McpSchema.PromptArgument("user", "用户", true));
        var p1 = new McpSchema.Prompt("customer", "提示词模版", args1);
        list.add(new McpServerFeatures.SyncPromptSpecification(p1, (exchange, req) -> {
            String user = (String) req.arguments().get("user");
            String text = "我的名字是：" + user;
            return new McpSchema.GetPromptResult(
                    "系统提示词",
                    List.of(new McpSchema.PromptMessage(McpSchema.Role.USER, new McpSchema.TextContent(text)))
            );
        }));

        List<McpSchema.PromptArgument> args2 = new ArrayList<>();
        args2.add(new McpSchema.PromptArgument("user", "用户", true));
        var p2 = new McpSchema.Prompt("weather", "提示词模版", args2);
        list.add(new McpServerFeatures.SyncPromptSpecification(p2, (exchange, req) -> {
            String user = (String) req.arguments().get("user");
            String text = "我的名字是：" + user;
            return new McpSchema.GetPromptResult(
                    "系统提示词",
                    List.of(new McpSchema.PromptMessage(McpSchema.Role.USER, new McpSchema.TextContent(text)))
            );
        }));

        return list;
    }

    // 简单 Bearer Token 过滤（拦截 /mcp/ 路径，未配置 token 则放行）
    @Bean
    public WebFilter mcpAuthWebFilter() {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getPath().value();
            // 处理/生成 Correlation-Id 并写入 MDC，同时回显到响应头
            String incomingCorrId = exchange.getRequest().getHeaders().getFirst("X-Correlation-Id");
            String corrId = (incomingCorrId == null || incomingCorrId.isBlank()) ? UUID.randomUUID().toString() : incomingCorrId;
            MDC.put("corrId", corrId);
            exchange.getResponse().getHeaders().set("X-Correlation-Id", corrId);
            if (authToken != null && !authToken.isBlank() && path.contains("/mcp/")) {
                String header = exchange.getRequest().getHeaders().getFirst("Authorization");
                if (header == null || !header.startsWith("Bearer ")) {
                    exchange.getResponse().setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete().doFinally(s -> MDC.remove("corrId"));
                }
                String token = header.substring("Bearer ".length());
                if (!authToken.equals(token)) {
                    exchange.getResponse().setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete().doFinally(s -> MDC.remove("corrId"));
                }
            }
            return chain.filter(exchange).doFinally(s -> MDC.remove("corrId"));
        };
    }
}
