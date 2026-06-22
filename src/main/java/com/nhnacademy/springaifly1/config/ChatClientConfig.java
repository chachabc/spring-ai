package com.nhnacademy.springaifly1.config;

import com.nhnacademy.springaifly1.mcp.AirlineInfoTool;
import com.nhnacademy.springaifly1.mcp.AirportInfoTool;
import com.nhnacademy.springaifly1.mcp.FlightSearchTool;
import com.nhnacademy.springaifly1.tool.CalculatorTool;
import com.nhnacademy.springaifly1.tool.DataTImeTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ChatClientConfig {

    @Bean
    @Primary
    public ChatClient.Builder ollamaChatClientBuilder(
            @Qualifier("ollamaChatModel") ChatModel ollamaChatModel,

            //Tool
            CalculatorTool calculatorTool,
            DataTImeTool dataTImeTool,
            FlightSearchTool flightSearchTool,
            AirportInfoTool airportInfoTool,
            AirlineInfoTool airlineInfoTool,


            //Advisor
            CustomLoggingAdvisor customLoggingAdvisor,
            PerformanceMonitoringAdvisor performanceMonitoringAdvisor,
            CachingAdvisor cachingAdvisor,
            RetryAdvisor retryAdvisor,
            ErrorHandlingAdvisor errorHandlingAdvisor
    ) {
        return ChatClient.builder(ollamaChatModel)
                .defaultTools(calculatorTool, dataTImeTool, flightSearchTool, airportInfoTool, airlineInfoTool)
                .defaultAdvisors(
                        cachingAdvisor,
                        retryAdvisor,
                        errorHandlingAdvisor,
                        customLoggingAdvisor,
                        performanceMonitoringAdvisor
                );
    }

    @Bean
    public ChatClient.Builder geminiChatClientBuilder(
            @Qualifier("googleGenAiChatModel") ChatModel geminiChatModel,

            // Tool
            CalculatorTool calculatorTool,
            DataTImeTool dataTImeTool,
            FlightSearchTool flightSearchTool,
            AirportInfoTool airportInfoTool,
            AirlineInfoTool airlineInfoTool,

            // Advisor
            CustomLoggingAdvisor customLoggingAdvisor,
            PerformanceMonitoringAdvisor performanceMonitoringAdvisor,
            CachingAdvisor cachingAdvisor,
            RetryAdvisor retryAdvisor,
            ErrorHandlingAdvisor errorHandlingAdvisor
    ) {
        return ChatClient.builder(geminiChatModel)
                .defaultTools(calculatorTool, dataTImeTool, flightSearchTool, airportInfoTool, airlineInfoTool)
                .defaultAdvisors(
                        cachingAdvisor,
                        retryAdvisor,
                        errorHandlingAdvisor,
                        customLoggingAdvisor,
                        performanceMonitoringAdvisor
                );
    }
}
