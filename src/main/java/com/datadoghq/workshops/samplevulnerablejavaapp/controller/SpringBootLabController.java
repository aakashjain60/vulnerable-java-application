package com.datadoghq.workshops.samplevulnerablejavaapp.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SpringBootLabController {

  private final ExpressionParser parser = new SpelExpressionParser();

  @PostMapping("/api/user/name")
  public Map<String, Object> evaluateName(@RequestBody Map<String, String> request) {
    String expressionText = request.getOrDefault("name", "");
    Expression expression = parser.parseExpression(normalizeExpression(expressionText));
    Object value = expression.getValue(new StandardEvaluationContext());

    Map<String, Object> result = new LinkedHashMap<>();
    result.put("name", value);
    return result;
  }

  @RequestMapping("/functionRouter")
  public Map<String, Object> evaluateRoutingExpression(
      @RequestHeader(value = "spring.cloud.function.routing-expression", required = false) String expressionText,
      @RequestBody(required = false) String body) {
    Object value = null;
    if (expressionText != null && !expressionText.isBlank()) {
      Expression expression = parser.parseExpression(normalizeExpression(expressionText));
      value = expression.getValue(new StandardEvaluationContext());
    }

    Map<String, Object> result = new LinkedHashMap<>();
    result.put("expression", expressionText);
    result.put("result", value);
    result.put("body", body);
    return result;
  }

  @RequestMapping({"/jolokia", "/actuator/jolokia"})
  public Map<String, Object> jolokiaRoot() {
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("request", Map.of("type", "version"));
    result.put("value", Map.of("agent", "1.7.1-lab"));
    result.put("status", 200);
    return result;
  }

  @RequestMapping("/jolokia/list")
  public Map<String, Object> jolokiaList() {
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("java.lang",
        Map.of("type=Runtime",
            Map.of("op", Map.of("getSystemProperties", Map.of("ret", "java.lang.String")))));
    result.put("java.lang:type=Runtime", Map.of("attr", Map.of("SystemProperties", Map.of())));
    return result;
  }

  private String normalizeExpression(String expressionText) {
    String trimmed = expressionText.trim();
    if (trimmed.startsWith("#{") && trimmed.endsWith("}")) {
      return trimmed.substring(2, trimmed.length() - 1);
    }
    return trimmed;
  }
}
