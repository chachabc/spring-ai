package com.nhnacademy.springaifly1.mcp;

import com.nhnacademy.springaifly1.dto.response.AirlineInfoResponse;
import com.nhnacademy.springaifly1.service.agent.AirlineListAgent;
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
public class AirlineInfoTool {

    private final AirlineListAgent airlineListAgent;

    @Tool(description = "전체 항공사 목록을 조회합니다. " +
            "사용자가 어떤 항공사가 있는지 물어볼 때 사용합니다. " +
            "항공사명과 항공사ID 목록을 반환합니다.")
    public List<AirlineInfoResponse> getAirlineList() {
        log.info("MCP Tool 호출: getAirlineList()");

        List<AirlineInfoResponse> result = airlineListAgent.getAirlineList();
        ToolResultCapture.capture("getAirlineList", result);
        return result;
    }

    @Tool(description = "항공사 이름으로 항공사 ID를 조회합니다. " +
            "예: '대한항공', '아시아나항공', '제주항공'. " +
            "항공사 ID가 필요한 검색 전에 사용합니다.")
    public String getAirlineId(
            @ToolParam(description = "항공사 이름 (예: 대한항공, 아시아나항공, 제주항공)") String airlineName
    ) {
        log.info("MCP Tool 호출: getAirlineId(airlineName={})", airlineName);

        String result = airlineListAgent.getAirlineId(airlineName);
        ToolResultCapture.capture("getAirlineId", result);
        return result;
    }
}
