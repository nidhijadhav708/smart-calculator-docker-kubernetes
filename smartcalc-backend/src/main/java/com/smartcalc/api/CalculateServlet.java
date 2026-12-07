package com.smartcalc.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "CalculateServlet", urlPatterns = "/api/calculate")
public class CalculateServlet extends HttpServlet {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        JsonNode body;
        try {
            body = MAPPER.readTree(request.getInputStream());
        } catch (IOException ex) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Request body must be valid JSON.");
            return;
        }

        if (body == null || !body.has("firstNumber") || !body.has("secondNumber")
                || !body.hasNonNull("operation")) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Provide firstNumber, secondNumber, and operation.");
            return;
        }

        JsonNode firstNode = body.get("firstNumber");
        JsonNode secondNode = body.get("secondNumber");
        if (!firstNode.isNumber() || !secondNode.isNumber()) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "firstNumber and secondNumber must be numeric values.");
            return;
        }

        double first = firstNode.asDouble();
        double second = secondNode.asDouble();
        if (!Double.isFinite(first) || !Double.isFinite(second)) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Numbers must be finite values.");
            return;
        }

        String operation = body.get("operation").asText("").trim().toUpperCase();
        double result;

        switch (operation) {
            case "ADD":
                result = first + second;
                break;
            case "SUBTRACT":
                result = first - second;
                break;
            case "MULTIPLY":
                result = first * second;
                break;
            case "DIVIDE":
                if (second == 0.0d) {
                    writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                            "Cannot divide by zero.");
                    return;
                }
                result = first / second;
                break;
            case "PERCENTAGE":
                if (second == 0.0d) {
                    writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                            "Cannot calculate a percentage of zero.");
                    return;
                }
                result = (first / second) * 100.0d;
                break;
            default:
                writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                        "Unsupported operation. Use ADD, SUBTRACT, MULTIPLY, DIVIDE, or PERCENTAGE.");
                return;
        }

        if (!Double.isFinite(result)) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "The calculation produced a result outside the supported numeric range.");
            return;
        }

        ObjectNode output = MAPPER.createObjectNode();
        output.put("result", result);
        output.put("operation", operation);
        response.setStatus(HttpServletResponse.SC_OK);
        MAPPER.writeValue(response.getOutputStream(), output);
    }

    private void writeError(HttpServletResponse response, int status, String message)
            throws IOException {
        response.setStatus(status);
        ObjectNode output = MAPPER.createObjectNode();
        output.put("message", message);
        MAPPER.writeValue(response.getOutputStream(), output);
    }
}
