package com.nhnacademy.springaifly1.mcp;

import com.nhnacademy.springaifly1.dto.response.AirportInfoResponse;
import com.nhnacademy.springaifly1.service.agent.AirportListAgent;
import com.nhnacademy.springaifly1.tool.ToolResultCapture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AirportInfoTool {

    private final AirportListAgent airportListAgent;

    @Tool(description = "전체 공항 목록을 조회합니다. " +
            "사용자가 어떤 공항이 있는지 물어볼 때 사용합니다. " +
            "공항명과 공항ID 목록을 반환합니다.")
    public List<AirportInfoResponse> getAirportList() {
        log.info("MCP Tool 호출: getAirportList()");

        List<AirportInfoResponse> result = airportListAgent.getAirportList();
        ToolResultCapture.capture("getAirportList", result);
        return result;
    }

    @Tool(description = "공항 이름으로 공항 코드(ID)를 조회합니다. " +
            "예: '광주' → 'NAARKJJ', '제주' → 'NAARKPC'. " +
            "항공편 검색 전에 공항 코드를 확인할 때 사용합니다.")
    public String getAirportCode(
            @ToolParam(description = "공항 이름 (예: 광주, 김포, 제주)") String airportName
    ) {
        log.info("MCP Tool 호출: getAirportCode(airportName={})", airportName);

        String result = airportListAgent.getAirportCode(airportName);
        ToolResultCapture.capture("getAirportCode", result);
        return result;
    }
}
